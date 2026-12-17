# PawCare Clinic Management

PawCare is a Spring Boot and React application for managing kennel stays.

## Technology
- Java 17
- Spring Boot 3.3
- Gradle
- Spring Data JPA
- MySQL
- React 18 and Vite

## Database
Create or prepare `pawcare_db` using `pawcare-clinic/database/init.sql`. For an existing database, run `pawcare-clinic/database/migration.sql` instead. Do not run destructive initialization against production or grading data without authorization.

Configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `PAWCARE_TODAY` through environment variables as described in `.env.example`. Never add credentials to source or documentation.

## Run
```powershell
cd pawcare-clinic/backend
.\gradlew.bat bootRun
```
```powershell
cd pawcare-clinic/frontend
npm ci
npm run dev
```

Backend: `http://localhost:8080`; frontend: `http://localhost:5173`.

## Test
```powershell
cd pawcare-clinic/backend
.\gradlew.bat clean test
.\gradlew.bat build
cd ../frontend
npm ci
npm run build
```

See `docs/API_SPECIFICATION.md`, `docs/BUSINESS_RULES.md`, and `docs/TEST_PLAN.md`.
