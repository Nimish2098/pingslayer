package com.nimish.pingslayer.repository;

import com.nimish.pingslayer.model.Incident;
import com.nimish.pingslayer.model.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

  Optional<Incident> findByEndpointIdAndStatus(
      Long endpointId,
      IncidentStatus status
  );

  List<Incident> findByStatusOrderByStartedAtDesc(
      IncidentStatus status
  );

  List<Incident> findAllByOrderByStartedAtDesc();

  List<Incident> findByEndpointIdOrderByStartedAtDesc(
      Long endpointId
  );

  List<Incident> findByEndpointIdAndStatusOrderByStartedAtDesc(
      Long endpointId,
      IncidentStatus status
  );
}