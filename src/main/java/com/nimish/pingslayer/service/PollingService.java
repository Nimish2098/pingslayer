package com.nimish.pingslayer.service;

import com.nimish.pingslayer.model.CheckResult;
import com.nimish.pingslayer.model.EndpointStatus;
import com.nimish.pingslayer.model.MonitoredEndpoint;
import com.nimish.pingslayer.repository.CheckResultRepository;
import com.nimish.pingslayer.repository.EndpointRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.Executors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PollingService {

  private static final int MAX_CONCURRENCY = 200;

  private final IncidentService incidentService;
  private final EndpointRepository endpoints;
  private final CheckResultRepository checkResultRepository;
  private final HealthCheckService checker;

  private final Scheduler virtualScheduler =
      Schedulers.fromExecutorService(
          Executors.newVirtualThreadPerTaskExecutor()
      );

  /**
   * Polls every active endpoint whose interval has elapsed.
   * Returns how many endpoints were due for polling.
   */
  public int pollDueEndpoints() {

    Instant now = Instant.now();

    List<MonitoredEndpoint> due = endpoints.findByActiveTrue()
                                           .stream()
                                           .filter(e -> e.getLastCheckedAt() == null
                                                        || !e.getLastCheckedAt()
                                                             .plusSeconds(e.getIntervalSeconds())
                                                             .isAfter(now))
                                           .toList();

    Flux.fromIterable(due)
        .flatMap(this::pollOne, MAX_CONCURRENCY)
        .blockLast();

    return due.size();
  }

  Mono<CheckResult> pollOne(MonitoredEndpoint ep) {

    return checker.check(ep)
                  .publishOn(virtualScheduler)
                  .doOnNext(h -> {

                    // 1. Persist health check
                    checkResultRepository.save(h);

                    // 2. Update endpoint status
                    EndpointStatus status = h.isSuccess()
                                            ? EndpointStatus.UP
                                            : EndpointStatus.DOWN;

                    endpoints.updateStatus(
                        ep.getId(),
                        status,
                        h.getCheckedAt()
                    );

                    // 3. Process incident lifecycle
                    incidentService.processCheck(
                        ep.getId(),
                        h.isSuccess(),
                        h.getError()
                    );

                    // 4. Log failures
                    if (!h.isSuccess()) {
                      log.warn(
                          "DOWN {} ({}): {}",
                          ep.getName(),
                          h.getStatusCode(),
                          h.getError()
                      );
                    }
                  })
                  .onErrorResume(e -> {
                    log.error(
                        "Failed to process check for endpoint {}",
                        ep.getId(),
                        e
                    );

                    return Mono.empty();
                  });
  }
}