package com.nimish.pingslayer.repository;


public interface ResponseTimeAnalyticsProjection {
  Long getTotalChecks();
  Long getSuccessfulChecks();
  Long getFailedChecks();
  Double getAverageResponseTime();
  Long getMinResponseTime();
  Long getMaxResponseTime();
  Double getP95ResponseTime();
}
