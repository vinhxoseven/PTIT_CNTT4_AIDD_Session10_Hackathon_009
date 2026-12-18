# StockRoom Supply – Functional Specification

## 1. Scope & Out of Scope
### In Scope
- **4.1**: Fix `packSize` validation on request creation; add `YYYY-MM` month filter (combinable with `status`) on `GET /api/requests`; add `POST /api/requests/{id}/approve`; add month filter and Approve button in React UI.
- **4.2**: Add `POST /api/requests/{id}/increase` with tiered fee calculation, `quantity_increase_logs` table in MySQL, `GET /api/requests/{id}` (detail + history), and Increase + History UI.
- **4.3**: Add `POST /api/requests/{id}/issue` with handling fee, delivery fee, stock deduction, and `ISSUED` status; add `GET /api/reports/monthly?month=YYYY-MM` grouped by `OFFICE`, `CLEANING`, `IT`; add Issue modal/controls and Monthly Report section in React UI.

### Out of Scope (Phạm vi không làm)
- User authentication, roles, or login screens.
- Rejecting, cancelling, or deleting requests via API/UI.
- Editing `unitPrice`, `departmentName`, or `neededDate` after request creation.
- Partial/split stock issuance or backorder tracking.
- Modifying `sample-agent.diff` or `STOCKROOM_TODAY`.

---

## 2. Feature 4.1 – Create Validation, Month Filter, Approve
### 2.1 `POST /api/requests` (Bug Fix)
- Validate `quantity % material.getPackSize() == 0`. If not, return `400` `{ "error": "..." }`.
- Existing validations remain: `departmentName` non-blank (`400`), `materialId` exists (`404`), `neededDate >= TODAY` (`400`), `quantity >= 1` (`400`), `quantity <= stockQuantity` (`409`).

### 2.2 `GET /api/requests?status=...&month=YYYY-MM`
- `month` is optional. If provided and non-empty:
  - Must match `^\d{4}-\d{2}$` and parse as a valid `YearMonth`; otherwise `400`.
  - Filter requests where `YearMonth.from(r.getNeededDate()).equals(targetMonth)` (matches **both year and month**).
- Combines with `status` filter using logical AND. Ordered by `id ASC`.

### 2.3 `POST /api/requests/{id}/approve`
- If request `{id}` not found → `404`.
- If `status != PENDING` → `409`.
- If `neededDate.isBefore(TODAY)` → `409` (`neededDate == TODAY` is allowed).
- Does **not** check or deduct `stockQuantity`.
- Sets `status = APPROVED`, returns `200` `{ "request": ... }`.

---

## 3. Feature 4.2 – Quantity Increase & History
### 3.1 Database Table: `quantity_increase_logs`
| Column | Type | Notes |
|---|---|---|
| `id` | `BIGINT AUTO_INCREMENT PK` | |
| `request_id` | `BIGINT NOT NULL` | FK → `issue_requests(id)` |
| `old_quantity` | `INT NOT NULL` | |
| `new_quantity` | `INT NOT NULL` | |
| `added_quantity` | `INT NOT NULL` | `new_quantity - old_quantity` |
| `fee` | `INT NOT NULL` | VND |
| `created_at` | `DATE NOT NULL` | `TODAY` |

### 3.2 `POST /api/requests/{id}/increase`
Request body: `{ "newQuantity": <int> }`.
Validation order & edge cases:
1. Request `{id}` must exist → `404`.
2. `status` must be `PENDING` or `APPROVED` (`ISSUED` / `REJECTED` → `409`).
3. `newQuantity` must be non-null, `> request.quantity`, `(newQuantity - request.quantity) <= 60`, and `newQuantity % material.packSize == 0` → otherwise `400`.
4. `neededDate` must not be before `TODAY` (`neededDate == TODAY` is allowed) → `409`.
5. `modifyCount` must be `< 3` (`modifyCount >= 3` → `409`).
6. `newQuantity <= material.stockQuantity` (`newQuantity == stockQuantity` is allowed; `newQuantity > stockQuantity` → `409` without modifying request). Other non-issued requests do not reduce `stockQuantity`.

Tiered fee calculation (using `request.unitPrice`, rounded to nearest VND):
- Units `1..20`: `100%` of `unitPrice`
- Units `21..40`: `90%` of `unitPrice`
- Units `41..60`: `80%` of `unitPrice`
- Updates `quantity = newQuantity`, `modifyCount += 1`, `addedAmount += fee`, saves `QuantityIncreaseLog`, returns `200` `{ "request": ..., "fee": ..., "history": [...] }`.

### 3.3 `GET /api/requests/{id}`
- Returns `200` `{ "request": ..., "history": [...] }` (or `404` if not found).

---

## 4. Feature 4.3 – Stock Issue, Custom Rule & Monthly Report
### 4.1 `POST /api/requests/{id}/issue`
Request body (optional): `{ "deliveryType": "PICKUP" | "DOOR" }`. Default `PICKUP` if omitted/null/blank.
Validation:
1. Request `{id}` exists → `404`.
2. `deliveryType` valid (`PICKUP` or `DOOR`) → otherwise `400`.
3. `status == APPROVED` → otherwise `409`.
4. **Custom Rule (Insufficient Stock on Issue)**:
   - **Câu hỏi**: Khi xuất kho yêu cầu `APPROVED` nhưng số lượng yêu cầu lớn hơn tồn kho hiện tại (`request.quantity > material.stockQuantity`), ví dụ yêu cầu `#8` cần `40` đôi găng tay nhưng kho chỉ còn `30` đôi, có xuất một phần hay không?
   - **Quyết định**: **Không xuất một phần — từ chối toàn bộ thao tác xuất kho với mã `409 Conflict`** (`{ "error": "Not enough stock to issue this request" }`). Giữ nguyên trạng thái `APPROVED` và giữ nguyên `stockQuantity` của vật tư.
   - **Lý do**: Hệ thống quy định tồn kho không âm, chỉ xuất nguyên gói (`packSize`), và bảng `issue_requests` chỉ lưu một `quantity` và một `issued_date` duy nhất cho mỗi yêu cầu. Từ chối `409` đảm bảo tính nhất quán dữ liệu, không phát sinh tách đơn hay tính phí nhiều lần, và cho phép xuất đủ sau khi kho nhập thêm hàng.
   - **Ca kiểm**: Gọi `POST /api/requests/8/issue` với `{"deliveryType":"PICKUP"}` (yêu cầu `#8` có `quantity=40`, vật tư `6` có `stockQuantity=30`) → trả về `409`, `#8` vẫn là `APPROVED`, tồn kho vật tư `6` vẫn là `30`.

Fee & Stock Calculation:
- `subtotal = baseAmount + addedAmount`
- `handlingFee = Math.max(10000, ((int) Math.floor(subtotal * 0.02) / 1000) * 1000)` (2% of `subtotal`, floored to nearest 1,000, minimum 10,000).
- `deliveryFee = (deliveryType == DOOR && subtotal < 1500000) ? 30000 : 0`.
- `totalAmount = subtotal + handlingFee + deliveryFee`.
- Deduct `material.stockQuantity -= request.quantity`.
- Set `deliveryType`, `handlingFee`, `deliveryFee`, `totalAmount`, `status = ISSUED`, `issuedDate = TODAY`.
- Return `200` `{ "request": ... }`.

### 4.2 `GET /api/reports/monthly?month=YYYY-MM`
- `month` is required and must be a valid `YYYY-MM`; missing or invalid → `400`.
- Filter `ISSUED` requests where `issuedDate != null && YearMonth.from(issuedDate).equals(targetMonth)`.
- Always return 3 category rows in order: `OFFICE`, `CLEANING`, `IT` (with `requestCount = 0`, `totalQuantity = 0`, `totalAmount = 0` if empty).
- Also return `totalRequests` and `totalAmount` for the entire month.
