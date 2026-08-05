# API Reference

Base URL: `/api`

All protected endpoints require a `Authorization: Bearer <token>` header obtained from `POST /api/auth/login`.

## Authentication

### POST /api/auth/register
Register a new user account.

**Request:**
```json
{
  "username": "trader",
  "email": "trader@example.com",
  "password": "securepassword",
  "displayName": "Day Trader"
}
```

**Response (200):**
```json
{
  "accessToken": "eyJhbGci...",
  "refreshToken": "eyJhbGci...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "user": { "id": 1, "username": "trader", "email": "...", "displayName": "...", "role": "USER" }
}
```

### POST /api/auth/login
Authenticate and obtain JWT tokens.

### POST /api/auth/refresh
Refresh an expired access token using a refresh token.

### POST /api/auth/logout
Revoke a refresh token.

## Projects

### GET /api/projects
List all projects for the authenticated user.

### GET /api/projects/{id}
Get a project by ID.

### POST /api/projects
Create a new project.

### PUT /api/projects/{id}
Update a project.

### PATCH /api/projects/{id}/autosave
Autosave project settings and notes.

### DELETE /api/projects/{id}
Delete a project.

## Strategies (Versioned)

### GET /api/projects/{projectId}/strategies
List all strategy versions in a project.

### POST /api/projects/{projectId}/strategies
Create a new strategy version (deactivates the previous active version).

### PUT /api/projects/{projectId}/strategies/{strategyId}
Update a strategy.

### POST /api/projects/{projectId}/strategies/{strategyId}/duplicate
Duplicate a strategy.

### POST /api/projects/{projectId}/strategies/{strategyId}/restore
Restore a previous version as the active version.

### DELETE /api/projects/{projectId}/strategies/{strategyId}
Delete a strategy.

## Indicators

### GET /api/projects/{projectId}/indicators
List all indicators in a project.

### POST /api/projects/{projectId}/indicators
Add an indicator.

### PUT /api/projects/{projectId}/indicators/{indicatorId}
Update an indicator (enable/disable, parameters).

### DELETE /api/projects/{projectId}/indicators/{indicatorId}
Delete an indicator.

### GET /api/projects/indicators/registry
List all available built-in indicator types with their parameter specs.

## Backtesting

### POST /api/projects/{projectId}/backtests
Start an async backtest run. Returns 202 Accepted with initial run state.

### POST /api/projects/{projectId}/backtests/sync
Run a backtest synchronously and return full results.

### GET /api/projects/{projectId}/backtests
List all backtest runs for a project.

### GET /api/projects/{projectId}/backtests/{runId}
Get full backtest results including trades, equity curve, and metrics.

### GET /api/projects/{projectId}/backtests/{runId}/export/csv
Export backtest report as CSV.

### GET /api/projects/{projectId}/backtests/{runId}/export/excel
Export backtest report as Excel (.xlsx).

### GET /api/projects/{projectId}/backtests/{runId}/export/json
Export backtest report as JSON.

## Optimization

### POST /api/projects/{projectId}/optimizations
Start an async optimization run. Returns 202 Accepted.

**Request body:**
```json
{
  "strategyId": 1,
  "method": "GRID_SEARCH",
  "parameters": [
    { "name": "fastPeriod", "start": 5, "end": 30, "step": 1, "enabled": true },
    { "name": "slowPeriod", "start": 20, "end": 60, "step": 5, "enabled": true }
  ],
  "setupTimeframes": ["M15", "M30"],
  "entryTimeframes": ["M5", "M10"],
  "sortBy": "netProfit",
  "maxResults": 7
}
```

Methods: `GRID_SEARCH`, `RANDOM_SEARCH`, `GENETIC_ALGORITHM`, `BAYESIAN_OPTIMIZATION`, `WALK_FORWARD`

### GET /api/projects/{projectId}/optimizations
List all optimization runs.

### GET /api/projects/{projectId}/optimizations/{runId}
Get optimization results (Top N by default).

### GET /api/projects/{projectId}/optimizations/{runId}/progress
Get live optimization progress (completed/total combinations, percentage, ETA).

### POST /api/projects/{projectId}/optimizations/{runId}/pause
Pause a running optimization.

### POST /api/projects/{projectId}/optimizations/{runId}/resume
Resume a paused optimization.

### POST /api/projects/{projectId}/optimizations/{runId}/cancel
Cancel a running optimization.

### GET /api/projects/{projectId}/optimizations/{runId}/export/csv
Export optimization results as CSV.

### GET /api/projects/{projectId}/optimizations/{runId}/export/excel
Export optimization results as Excel.

## Markets

### GET /api/markets/regions
List all supported market regions.

### GET /api/markets/providers
List all available data providers and their configuration status.

## WebSocket

Connect to `/ws` via SockJS/STOMP. Subscribe to:
- `/topic/backtest/{runId}` — Live backtest progress
- `/topic/optimization/{runId}` — Live optimization progress

## Health

### GET /actuator/health
Health check endpoint (no auth required).

### GET /actuator/info
Application info.

### GET /actuator/metrics
Application metrics.

### GET /actuator/prometheus
Prometheus metrics.
