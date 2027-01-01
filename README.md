# Hostel Management System

The backend is organized as independently deployable Spring Boot services behind a Spring Cloud API gateway:

- **Identity service** owns registration, login, and user accounts.
- **Reservation service** owns rooms, bookings, and payments.
- **Guest service** owns guest registration and check-in records.
- **Operations service** owns complaints, housekeeping, daily meal menus, and SMS notifications.
- **Common security library** shares JWT validation, API errors, and security configuration; each service still owns its application and database.

The frontend continues to call one API origin at `http://localhost:8080/api`.

## Run locally with Docker Compose

Use Java 17+ and Docker Compose:

```powershell
docker compose -f services/docker-compose.yml up --build
```

The gateway listens on `http://localhost:8080`. Compose starts four service-specific PostgreSQL databases; Flyway initializes each schema. To create an administrator, set `APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD` in the shell before starting Compose. The password must be at least eight characters.

Set `JWT_SECRET` to a unique secret of at least 32 characters and `DB_PASSWORD` before exposing the services beyond local development. The Compose defaults are development-only.

Start the UI separately:

```powershell
cd frontend
npm ci
npm run dev
```

`frontend/.env.example` points the UI at the local gateway. Set `VITE_API_BASE_URL` in `frontend/.env.local` to override it.
Production frontend builds require `VITE_API_BASE_URL` to be an absolute HTTPS URL ending in `/api`; this prevents silently shipping a bundle that calls `localhost` or a non-TLS API.

## Run locally without Docker

After packaging the services, run each command in its own PowerShell terminal from the repository root. Start the four domain services and then the gateway. Set the admin credentials before starting the identity service:

```powershell
$env:APP_ADMIN_EMAIL = "admin@example.com"
$env:APP_ADMIN_PASSWORD = "Choose-a-password-123"
java -jar services\identity-service\target\identity-service-1.0.0.jar
```

In the other terminals:

```powershell
java -jar services\reservation-service\target\reservation-service-1.0.0.jar
java -jar services\guest-service\target\guest-service-1.0.0.jar
java -jar services\operations-service\target\operations-service-1.0.0.jar
java -jar services\gateway\target\gateway-service-1.0.0.jar
```

The Java gateway routes the UI’s existing API URL (`http://localhost:8080/api`) to services on ports 8081–8084. Each service uses its own H2 development database by default. If you override `JWT_SECRET`, set the same value in every service terminal; otherwise they cannot validate each other’s tokens.

## Build and test services

From the repository root, package the services or run the backend tests with:

```powershell
mvn -f services/pom.xml package
mvn -f services/pom.xml test
```

## Build and publish service images

Each backend service has its own GitHub Actions workflow: gateway, identity, reservation, guest, and operations. The frontend has a separate Node.js image workflow. A workflow runs when its service or related files change. Pull requests verify the affected component; pushes to `dev_311226` also publish that component's image to Amazon ECR. Each image is tagged with the commit SHA and workflow run attempt. These workflows do not deploy to EKS.

Configure these Actions repository variables before publishing:

- `AWS_REGION`: region containing the ECR repositories.
- `AWS_ROLE_ARN`: IAM role trusted for this repository's GitHub OIDC identity and the `dev_311226` branch, with ECR image push permissions.
- `ECR_REPOSITORY_PREFIX`: the ECR repository prefix; each service repository is named `<prefix>/<service>`.
- `VITE_API_BASE_URL`: the public HTTPS API base URL ending in `/api`, used when building the frontend image.

The ECR repositories must exist before publishing, including `<prefix>/frontend`. Pull requests do not request AWS credentials or publish images. The frontend image runs a Node.js static server and falls back to `index.html` for client-side routes.

For EKS, set `FRONTEND_ORIGIN` to the exact HTTPS frontend origin (scheme and host, without a path) and `VITE_API_BASE_URL` to the HTTPS API URL ending in `/api`. The API ingress must have its DNS name and TLS certificate configured; otherwise an HTTPS frontend cannot call the API securely.

The backend images activate the `eks` Spring profile. Supply `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, and `CORS_ALLOWED_ORIGINS` to each backend pod. Use the same `JWT_SECRET` in all services. The gateway also requires `IDENTITY_SERVICE_URL`, `RESERVATION_SERVICE_URL`, `GUEST_SERVICE_URL`, and `OPERATIONS_SERVICE_URL` pointing to the Kubernetes Services. Missing EKS settings fail startup instead of falling back to H2 or development secrets. Set `APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD` on identity-service if using its optional startup admin seeding.

## API routes

The gateway preserves the existing `/api` route structure:

- `/api/auth/**` → identity service
- `/api/rooms/**` and `/api/bookings/**` → reservation service
- `/api/guests/**` → guest service
- `/api/complaints/**`, `/api/housekeeping/**`, `/api/meal-menus/**`, and `/api/notifications/**` → operations service
- `/api/health` → reservation service

Registration and login are public. Other endpoints require a bearer token. User accounts can access their own guest, booking, and complaint records; administrative changes require an `ADMIN` account.

## Database ownership

Each service has its own database and Flyway migration history. The initial service schemas are initialized when their databases are first created. Existing data in the former single backend database is not copied automatically; migrate/export that data before switching an existing deployment.

The service dependencies and migrations currently target PostgreSQL for deployment (and H2 for local development/tests). They are not compatible with Amazon RDS for Oracle without Oracle JDBC/Flyway support, Oracle-specific migrations, and a matching schema bootstrap.

Guest approval and rejection send an SMS to the phone number on the guest registration. Configure `TWILIO_ACCOUNT_SID`, `TWILIO_AUTH_TOKEN`, and `TWILIO_PHONE_NUMBER` in the operations service environment for delivery. Without these values, the registration status still changes and the admin sees that SMS delivery failed. The frontend uses the gateway URL, configurable with `VITE_API_BASE_URL`.

## Admin assistant

The admin-only assistant is available from the floating button in the UI. It uses local query matching with the authenticated APIs to answer questions about rooms, bookings, guest records (including contact and stay details), pending registrations, complaints, today's arrivals/departures, and the food menu. It does not use a generative AI model or send hostel data to an external provider.
