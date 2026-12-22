# VehicleRentalAPI
RESTful API for a vehicle rental service.

Technologies used: Java 25, Spring Boot 4, Spring Security, Spring Data JPA / Hibernate, PostgreSQL, Flyway, JUnit, Mockito.

[Documentation](https://documenter.getpostman.com/view/12552588/TVCdzTxK)

## Running locally

```bash
cp .env.example .env            # adjust passwords / token
docker compose up -d            # PostgreSQL 17 on localhost:5432
set -a; . ./.env; set +a        # export the variables for the app
./gradlew bootRun
```

Requests need the API key header, e.g. `curl -H "X-API-Key: <token>" localhost:8080/vehicles`.
The header name and token come from `VEHICLE_RENTAL_AUTH_HEADER` (default `X-API-Key`) and `VEHICLE_RENTAL_AUTH_TOKEN`.
Database settings default to the values in `docker-compose.yml`.

## Database schema
The schema is managed by Flyway (`src/main/resources/db/migration`) and applied on startup;
Hibernate only validates it (`ddl-auto=validate`).

- `V1` - baseline schema (one table per concrete vehicle class, `customer`, `rental`).
- `V2` - exclusion constraint so a vehicle cannot have overlapping rentals, even under concurrent requests.

An existing non-empty database is adopted as version 1 (`baseline-on-migrate`); `V2` then fails if it already holds
overlapping rentals - fix that data first. Add schema changes as new `V<n>__description.sql` files; never edit applied ones.

## Tests
GitHub Actions (`.github/workflows/ci.yml`) runs them on every push and pull request against a Postgres service container.
`./gradlew test` - `VehicleRentalApplicationTests` starts the full context and needs the database from `docker compose`.
