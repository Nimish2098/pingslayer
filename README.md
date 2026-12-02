# Pingslayer

Pingslayer is a lightweight uptime monitoring and health-check service built with
**Spring Boot 3.3**, **Java 21**, and **Spring WebClient**. It schedules endpoint
checks, records HTTP results, and exposes REST APIs for endpoint management,
availability reporting, analytics, time-series history, incident tracking, and
email notification delivery.

## Tech Stack

- Java 21
- Spring Boot 3.3
  - Spring Web (REST controllers)
  - Spring WebFlux `WebClient` (health checks)
  - Spring Data JPA
  - Spring Scheduling
  - Spring Validation
  - Spring Boot Actuator
  - Springdoc OpenAPI / Swagger UI
  - Spring Mail (SMTP)
- TimescaleDB (PostgreSQL 16)
- Flyway
- JUnit 5, MockMvc, MockWebServer, and Reactor Test

## Key Features

- Register, list, and delete monitored endpoints.
- Configure HTTP method, polling interval, timeout, and active state.
- Run checks for due endpoints asynchronously with a virtual-thread scheduler.
- Store status codes, response times, success state, errors, and timestamps.
- Calculate uptime, downtime, response-time analytics, and P95 latency.
- Return time-bucketed history for dashboards and charts.
- Automatically open incidents when checks fail and resolve them when checks
  recover; only one open incident is allowed per endpoint.
- Queue incident-opened and incident-resolved email alerts in a durable
  notification outbox.
- Process notifications asynchronously with retry scheduling, exponential
  backoff, and manual retry support.
- Browse and try API operations through generated OpenAPI / Swagger UI docs.

## API Endpoints

The application serves REST endpoints under `/api/endpoints`. It also provides
Spring Boot Actuator endpoints under `/actuator`.

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/endpoints` | Create a monitored endpoint |
| `GET` | `/api/endpoints` | List all monitored endpoints |
| `DELETE` | `/api/endpoints/{id}` | Delete an endpoint |
| `GET` | `/api/endpoints/{id}/results` | Return the latest 50 check results |
| `GET` | `/api/endpoints/{id}/availability` | Get availability statistics for a period |
| `GET` | `/api/endpoints/{id}/analytics` | Get response-time and success/failure analytics |
| `GET` | `/api/endpoints/{id}/history` | Get bucketed time-series history |
| `GET` | `/api/endpoints/{id}/incidents` | List incidents for an endpoint |
| `GET` | `/api/incidents` | List all incidents |
| `GET` | `/api/incidents/open` | List currently open incidents |
| `GET` | `/api/incidents/{id}` | Get an incident by ID |
| `GET` | `/api/incidents/{incidentId}/notifications` | List notifications for an incident |
| `GET` | `/api/notifications` | List notifications; optionally filter by status |
| `GET` | `/api/notifications/{id}` | Get a notification by ID |
| `POST` | `/api/notifications/{id}/retry` | Manually retry a notification |
| `GET` | `/v3/api-docs` | Get the generated OpenAPI JSON specification |
| `GET` | `/swagger-ui/index.html` | Open the interactive Swagger UI |
| `GET` | `/actuator/health` | Check application health |

### Create Endpoint

Example request:

```json
{
  "name": "Public API",
  "url": "https://example.com/health",
  "method": "GET",
  "intervalSeconds": 60,
  "timeoutSeconds": 5,
  "active": true
}
```

Validation rules:

- `name`, `url`, and `method` are required.
- `intervalSeconds` must be at least `5`.
- `timeoutSeconds` must be between `1` and `60`.

### Reporting Parameters

The availability and analytics endpoints accept:

- `period=24h`
- `period=7d`
- `period=30d`

The default period is `24h`.

Example:

```text
GET /api/endpoints/1/availability?period=7d
GET /api/endpoints/1/analytics?period=30d
```

The history endpoint also requires a compatible `bucket`:

| Period | Supported buckets |
| --- | --- |
| `24h` | `1m`, `5m`, `15m` |
| `7d` | `15m`, `1h`, `6h` |
| `30d` | `1h`, `6h`, `1d` |

Example:

```text
GET /api/endpoints/1/history?period=24h&bucket=5m
```

An unsupported period or bucket combination returns HTTP `400`. A missing endpoint
returns HTTP `404`.

### Incidents and Notifications

An incident is opened when an endpoint check fails and resolved after a successful
check. Repeated failures update the existing open incident rather than creating
duplicates. Incident responses include the endpoint ID, status, start and
resolution timestamps, duration, and cause. An open incident's duration is
calculated when returned.

Notification list responses include the incident and endpoint IDs, event type,
recipient, subject, delivery status, attempt count, timestamps, and last error.
The optional `status` filter accepts `PENDING`, `PROCESSING`, `SENT`, or `FAILED`:

```text
GET /api/notifications?status=FAILED
```

Email notifications are queued for incident-opened and incident-resolved events.
The notification scheduler claims and processes pending items in batches; failed
deliveries are retried with exponential backoff, up to six automatic attempts.
The manual retry endpoint requeues a notification and resets its attempt count.

## Common Architecture

```text
 Monitoring flow
 ===============
 PollingScheduler (every 5 seconds)
        |
        v
 PollingService -> HealthCheckService -> monitored endpoint
        |              WebClient
        v
 CheckResult + endpoint status
        |
        v
 IncidentService -> incident lifecycle -> notification outbox
        |                                      |
        |                                      v
        |                             NotificationScheduler
        |                                      |
        |                                      v
        |                                  SMTP email
        v
 TimescaleDB / PostgreSQL
   - monitored_endpoint
   - check_result (TimescaleDB hypertable)
   - incident
   - notification
        ^
        |
 REST controllers -> services -> Spring Data JPA repositories
        ^
        |
 Frontend / API client / dashboard
```

### Runtime Flow

1. `PollingScheduler` executes every five seconds.
2. `PollingService` loads active endpoints and filters them by their individual
   polling interval.
3. Each due endpoint is checked through a non-blocking `WebClient` request.
4. The result is persisted as a `check_result`, the endpoint status is updated,
   and incident lifecycle logic opens or resolves an incident as appropriate.
5. Incident events create durable notification records. A separate scheduler
   sends queued emails and retries failures.
6. REST controllers read endpoint, incident, notification, and history data and
   expose analytics as DTOs.
7. Flyway creates the schema, including the TimescaleDB hypertable, incident table,
   and notification outbox.

### Data Model

- `monitored_endpoint` stores the endpoint configuration and current status.
- `check_result` is a TimescaleDB hypertable storing check outcomes and metrics.
- `incident` tracks endpoint outages and their resolution.
- `notification` stores durable email delivery state and retry history.
- `health_log` is defined by the schema for additional health-event storage.

The scheduler, service, repository, and controller layers keep polling, business
rules, persistence, and HTTP concerns separate. The virtual-thread scheduler
allows many independent HTTP checks to run concurrently without a separate
thread pool for each target. Notification records are persisted before delivery
so pending work and failures remain inspectable across application restarts.

## Recommended Frontend

A **React + TypeScript single-page application built with Vite** is the best fit
for Pingslayer.

Why:

- The monitoring dashboard is primarily a data-heavy SPA, not a public,
  search-indexed content site.
- React has mature table, chart, polling, and design-system libraries.
- TypeScript provides type-safe models for endpoints and analytics DTOs.
- Vite gives fast local development and a small, focused build setup.
- A SPA can consume the existing REST API directly and can later be deployed
  separately behind a reverse proxy.

Recommended UI structure:

- Overview dashboard: endpoint count, current up/down state, and recent failures.
- Endpoint detail: latency, availability, status history, and last 50 results.
- Endpoint form: create and remove endpoint monitors.
- Charts: uptime percentage and bucketed response times.
- Polling or WebSocket/SSE refresh: polling is sufficient until real-time updates
  become a requirement.

For charting, use Recharts or Chart.js. Use TanStack Query for API caching and
refresh behavior, TanStack Table for sortable endpoint/result tables, and a
component library such as shadcn/ui or Material UI for consistent controls.

Next.js would be preferable only if server-side rendering, a public marketing
surface, or server-side API composition becomes necessary. A Vite React SPA is
more direct for this API-first monitoring application.

## Getting Started

### Prerequisites

- Java 21 or higher
- Docker with Docker Compose

### Start the Database

```powershell
docker compose up -d db
```

The database is exposed on host port `5433`.

### Start the Application

```powershell
.\mvnw.cmd spring-boot:run
```

Flyway applies the database migrations on startup.

### Email Alert Configuration

Email alerts use Gmail SMTP by default. Set these environment variables to enable
delivery:

| Variable | Purpose |
| --- | --- |
| `MAIL_USERNAME` | SMTP account username |
| `MAIL_PASSWORD` | SMTP account password or app password |
| `ALERT_RECIPIENT` | Destination email address for incident alerts |

If `ALERT_RECIPIENT` is not set, incident notification records are not queued.
Keep SMTP credentials in environment variables; do not commit them to the
repository.

### Local Database Defaults

| Setting | Default |
| --- | --- |
| Database | `pingslayer` |
| Username | `ping` |
| Password | `ping` |
| JDBC URL | `jdbc:postgresql://127.0.0.1:5433/pingslayer` |

Override the database settings with `SPRING_DATASOURCE_URL`,
`SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD`.