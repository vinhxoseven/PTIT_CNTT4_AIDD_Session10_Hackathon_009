# StockRoom Supply – Project Conventions (AGENTS.md)

## 1. Tech Stack & Runtime
- **Backend**: Java 17, Spring Boot 3.3.5, Spring Data JPA, MySQL 8 (`stockroom-supply/backend`, port `8080`). Run via `.\gradlew.bat bootRun` (Windows) or `./gradlew bootRun` (macOS).
- **Frontend**: React 18 + Vite (`stockroom-supply/frontend`, port `5173`, proxies `/api` to `http://localhost:8080`). Build via `npm run build` (or `npm.cmd run build` in PowerShell).
- **Database**: MySQL 8 (`stockroom_db`), initialized by `stockroom-supply/database/init.sql`.
- **System Date (`TODAY`)**: Always read from `IssueRequestService.getToday()` (configured via `STOCKROOM_TODAY=2026-12-18` in `.env`). Never hardcode `LocalDate.now()` or literal dates.

## 2. Coding & Naming Conventions
- All new file names, classes, methods, variables, database tables, and columns must use meaningful **English** identifiers (`snake_case` for SQL, `camelCase` for Java/JS, `PascalCase` for classes/components).
- **Money**: Always integer VND (`int` in Java, `INT` in MySQL). Never use `float`/`double` for final monetary amounts; apply integer arithmetic or explicit `Math.round` / floor-to-1000 as specified.
- **Error Responses**: Throw `ApiException(HttpStatus, message)` so `GlobalExceptionHandler` returns `{ "error": "..." }`:
  - `400 Bad Request`: Missing/invalid input, invalid `YYYY-MM` month, `quantity` not a multiple of `packSize`, `newQuantity <= quantity`, `addedUnits > 60`, invalid `deliveryType`.
  - `404 Not Found`: Material or request ID does not exist.
  - `409 Conflict`: Invalid status transition, `neededDate < TODAY`, `modifyCount >= 3`, insufficient `stockQuantity`.
- **No Hardcoding**: Business logic must work for any dataset matching the schema (never hardcode material IDs, request IDs, dates, or amounts).

## 3. Repository & Verification Rules
- Never commit `.env`, `backend/build/`, `backend/.gradle/`, or `frontend/node_modules/`.
- After each step:
  1. Compile/test backend (`.\gradlew.bat compileJava` and `.\gradlew.bat test`).
  2. Build frontend (`npm.cmd run build` in `frontend/`).
  3. Verify API endpoints against a freshly loaded `database/init.sql` and verify UI in browser.
  4. Commit cleanly per milestone.
