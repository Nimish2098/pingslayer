
package com.nimish.pingslayer.repository;

import com.nimish.pingslayer.model.CheckResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface CheckResultRepository extends JpaRepository<CheckResult, Long> {

  List<CheckResult> findTop50ByEndpointIdOrderByCheckedAtDesc(Long endpointId);

  @Query(value = """
        SELECT
            COUNT(*) AS total_checks,
            COUNT(*) FILTER (WHERE success = true) AS successful_checks,
            COUNT(*) FILTER (WHERE success = false) AS failed_checks,
            AVG(response_time_ms) AS average_response_time,
            MIN(response_time_ms) AS min_response_time,
            MAX(response_time_ms) AS max_response_time,
            percentile_cont(0.95) WITHIN GROUP (ORDER BY response_time_ms)
                AS p95_response_time
        FROM check_result
        WHERE endpoint_id = :endpointId
          AND checked_at >= :startTime
        """, nativeQuery = true)
  Object[] getResponseTimeAnalytics(
      @Param("endpointId") Long endpointId,
      @Param("startTime") Instant startTime
  );


  public interface AvailabilityProjection {
    Long getTotalChecks();
    Long getSuccessfulChecks();
    Long getFailedChecks();
  }

  @Query(value = """
    SELECT
        COUNT(*) AS totalChecks,
        COUNT(*) FILTER (WHERE success = true) AS successfulChecks,
        COUNT(*) FILTER (WHERE success = false) AS failedChecks
    FROM check_result
    WHERE endpoint_id = :endpointId
      AND checked_at >= :startTime
    """, nativeQuery = true)
  AvailabilityProjection getAvailabilityAnalytics(
      @Param("endpointId") Long endpointId,
      @Param("startTime") Instant startTime
  );

  @Query(value = """
    SELECT
        time_bucket(CAST(:bucket AS interval), checked_at) AS bucket_time,
        COUNT(*) AS total_checks,
        COUNT(*) FILTER (WHERE success = true) AS successful_checks,
        COUNT(*) FILTER (WHERE success = false) AS failed_checks,
        AVG(response_time_ms) AS average_response_time,
        MIN(response_time_ms) AS min_response_time,
        MAX(response_time_ms) AS max_response_time
    FROM check_result
    WHERE endpoint_id = :endpointId
      AND checked_at >= :startTime
    GROUP BY bucket_time
    ORDER BY bucket_time ASC
    """, nativeQuery = true)
  List<Object[]> getTimeSeriesHistory(
      @Param("endpointId") Long endpointId,
      @Param("startTime") Instant startTime,
      @Param("bucket") String bucket
  );
}
