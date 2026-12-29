# Hostel Management System

The application keeps its React/Vite user interface and uses a Java 17+ Spring Boot API. The API is a modular monolith with controller, DTO, service, repository, and JPA entity layers for authentication, rooms, bookings/payments, guest registrations, complaints, and housekeeping.

## Run locally

1. Start the API from `services/springboot-backend` with Maven:

   ```powershell
   mvn spring-boot:run
   ```

   It listens on `http://localhost:8080`. By default it uses a persistent H2 database at `services/springboot-backend/data/hostel-management`.

2. Register a user from the UI. To create an administrator, set `APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD` before starting the API. The password must be at least eight characters; an account is seeded only when that email is not already registered.

3. Use Node.js 20.19+ and start the UI:

   ```powershell
   cd frontend
   npm ci
   npm run dev
   ```

   The UI calls `http://localhost:8080/api` by default. Override it with `VITE_API_BASE_URL` in `frontend/.env.local`.

## PostgreSQL

For PostgreSQL, start the included database container:

```powershell
docker compose -f services/springboot-backend/docker-compose.yml up -d
$env:DB_URL = "jdbc:postgresql://localhost:5432/hostel_management"
$env:DB_USERNAME = "hostel"
$env:DB_PASSWORD = "hostel-local-password"
$env:APP_ADMIN_EMAIL = "admin@example.com"
$env:APP_ADMIN_PASSWORD = "replace-this-password"
cd services/springboot-backend
mvn spring-boot:run
```

Flyway applies versioned schema migrations at startup. Set `JWT_SECRET` to a long, unique secret and configure `CORS_ALLOWED_ORIGINS` for the deployed UI before exposing the API publicly. The default JWT key and PostgreSQL credentials are development-only.

## API

All API paths are under `/api`. `/api/health`, registration, and login are public. Other endpoints require a bearer token from login. User accounts can access their own guest, booking, and complaint records; administrative changes require an `ADMIN` account.

- `POST /api/auth/register`, `POST /api/auth/login`
- `/api/rooms`
- `/api/bookings` (including checkout and payments)
- `/api/guests` (including registration, approval, check-in, and check-out)
- `/api/complaints`
- `/api/housekeeping` (administrator only)
- `/api/notifications` (administrator only; SMS requires `TWILIO_ACCOUNT_SID`, `TWILIO_AUTH_TOKEN`, and `TWILIO_PHONE_NUMBER`)

Run backend tests with `mvn test` from `services/springboot-backend`. For a production-profile API, set `SPRING_PROFILES_ACTIVE=prod` and provide `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (at least 32 characters), and `CORS_ALLOWED_ORIGINS`.
