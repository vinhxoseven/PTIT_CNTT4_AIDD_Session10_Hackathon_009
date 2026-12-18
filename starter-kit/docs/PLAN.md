# StockRoom Supply – Implementation Plan

## Step 1: Feature 4.1 (Pack-size fix, Month filter, Approve)
- **Backend**:
  - Add `YearMonth` parsing helper (`parseStrictMonth`) and `YearMonth`-based filtering in `IssueRequestService.listRequests(status, month)`.
  - Add `quantity % material.getPackSize() != 0` validation in `createRequest`.
  - Implement `approveRequest(id)` in `IssueRequestService` and `POST /api/requests/{id}/approve` in `IssueRequestController`.
- **Frontend**:
  - Add `<input type="month">` filter in `App.jsx` and pass `month` in `fetchRequests`.
  - Add `Approve` button for `PENDING` rows calling `POST /api/requests/{id}/approve`.
- **Verification**:
  - `POST /api/requests` with non-multiple `quantity` → `400`; valid multiple → `201`.
  - `GET /api/requests?month=2026-12&status=APPROVED` → returns `#4, #5, #8` (excludes 2025-12).
  - `POST /api/requests/1/approve` → `200` (`APPROVED`); `#3` (past date) → `409`; `#999` → `404`.

## Step 2: Feature 4.2 (Quantity Increase & History)
- **Backend**:
  - Create `QuantityIncreaseLog` entity, `QuantityIncreaseLogRepository`, and `IncreaseQuantityRequest` DTO.
  - Implement `calculateIncreaseFee`, `increaseQuantity(id, newQuantity)`, and `getRequestDetail(id)` in `IssueRequestService` + endpoints in `IssueRequestController`.
- **Frontend**:
  - Add `Increase` action & `History` modal/panel per request in `App.jsx` and `requestsApi.js`.
- **Verification**:
  - Test 1–20 units fee, 21+ units fee, `newQuantity == stockQuantity` allowed, `newQuantity > stockQuantity` → `409` (unchanged), 4th increase on `#7` → `409`, past date `#3` → `409`, `#999` → `404`, history persists across page reload.

## Step 3: Feature 4.3 (Stock Issue, Custom Rule, Monthly Report)
- **Backend**:
  - Create `IssueRequestPayload` DTO (for `deliveryType`), `MonthlyCategoryReport` / `MonthlyReportResponse` DTOs.
  - Implement `issueRequest(id, deliveryType)` and `getMonthlyReport(month)` in `IssueRequestService` + `IssueRequestController` / `ReportController`.
- **Frontend**:
  - Add `Issue` action (`PICKUP` / `DOOR` selector) for `APPROVED` rows, display fees & total amount, and add Monthly Report card (`<input type="month">` + category table + totals).
- **Verification**:
  - Test handling fee floor & minimum `10,000`, `DOOR` fee `30,000` vs free `>= 1,500,000`, stock deduction, invalid `deliveryType` → `400`, non-approved → `409`, insufficient stock `#8` → `409`, monthly report `2026-12` and invalid/missing month → `400`.

## Step 4: Code Review (`sample-agent.diff`), Real Test Evidence & Final Build
- Analyze `sample-agent.diff` and fill Section 5 of `submission.md`.
- Reload `database/init.sql`, run real API/UI tests, record exact inputs & outputs in `submission.md`.
- Run `.\gradlew.bat test` and `npm.cmd run build`, verify `git status` and `git diff --stat`.
