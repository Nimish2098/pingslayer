package com.nimish.pingslayer.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "incident")
@Getter
@Setter
public class Incident {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Long endpointId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private IncidentStatus status;

  @Column(nullable = false)
  private Instant startedAt;

  private Instant resolvedAt;

  private Long durationSeconds;

  @Column(length = 1000)
  private String cause;
}