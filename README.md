# Workshop Backend Setup

This backend is a Spring Boot + MySQL API for the workshop platform.

## Stack

- Java 17
- Spring Boot 3.2.3
- Maven
- MySQL 8+

## Prerequisites

- Install JDK 17 and ensure `java -version` shows 17.
- Install Maven and ensure `mvn -version` works in terminal.
- Start MySQL server.

## Environment Variables

Set these before starting the backend.

### PowerShell (current terminal session)

```powershell
$env:SERVER_PORT="8081"
$env:DB_URL="jdbc:mysql://localhost:3306/workshop_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
```

### Optional defaults

If not set, the app uses:

- SERVER_PORT: 8081
- DB_URL: jdbc:mysql://localhost:3306/workshop_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
- DB_USERNAME: root
- DB_PASSWORD: empty

## Run Backend

From the `backend2` folder:

```powershell
mvn spring-boot:run
```

If successful, API will be available on:

- http://localhost:8081/api
- Health check: http://localhost:8081/api/health

## Frontend Integration

Frontend is already configured to call `/api` and proxy to backend.

In project root `.env`:

- VITE_API_BASE_URL=/api
- VITE_BACKEND_TARGET=http://localhost:8081

Start frontend from project root:

```powershell
npm run dev
```

## Common Issues

### `mvn : CommandNotFoundException`

Maven is not installed or not in PATH.

Fix:

1. Install Maven.
2. Add Maven `bin` directory to PATH.
3. Reopen terminal.
4. Run `mvn -version` to verify.

### `ERR_CONNECTION_REFUSED` in browser

Backend is not running on target port.

Check:

1. Backend terminal is running without startup errors.
2. Open http://localhost:8081/api/health in browser.
3. Ensure VITE_BACKEND_TARGET matches backend port.

### MySQL authentication errors

Check DB credentials and MySQL server status.

Use the same values for `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` as your MySQL instance.
