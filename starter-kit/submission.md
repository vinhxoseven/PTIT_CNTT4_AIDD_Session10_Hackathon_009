# PHIẾU NỘP BÀI – HACKATHON 01

- **Mã đề:** 09
- **Họ và tên:**
- **Lớp:**
- **Link repository GitHub:** https://github.com/vinhxoseven/PTIT_CNTT4_AIDD_Session10_Hackathon_009.git
- **Hệ điều hành:** Windows
- **Phiên bản Java, Node.js:** OpenJDK 17.0.18, Node.js v22.18.0 (npm 10.9.3)

---

## 1. Tài liệu chuẩn bị trước khi giao việc cho agent (mục 4.5)

Ghi đường dẫn các tệp quy ước dự án, đặc tả và kế hoạch trong repository (giảng viên chấm trực tiếp trên các tệp này). Ghi rõ tệp và mục chứa quyết định của bạn về trường hợp xuất kho khi không đủ tồn kho (mục 4.3):

```text
- Quy ước dự án: starter-kit/AGENTS.md
- Đặc tả chức năng: starter-kit/docs/SPEC.md
- Kế hoạch triển khai: starter-kit/docs/PLAN.md
- Quyết định về trường hợp xuất kho khi không đủ tồn kho (mục 4.3): xem mục "4.1 POST /api/requests/{id}/issue" -> "Custom Rule (Insufficient Stock on Issue)" trong tệp starter-kit/docs/SPEC.md (không xuất một phần, từ chối toàn bộ thao tác xuất kho với mã 409 Conflict, giữ nguyên trạng thái APPROVED và tồn kho).
```

---

## 2. Bằng chứng chạy thật – mục 4.1 (Tạo yêu cầu, lọc theo tháng, duyệt)

Ghi đầu vào và kết quả chạy thật: ca thành công và ca lỗi (VD: tạo yêu cầu sai quy cách, lọc tháng `2026-12`, tháng sai, duyệt yêu cầu đã qua ngày cần, duyệt yêu cầu không tồn tại).

```shell
# Khởi tạo lại CSDL mẫu init.sql, chạy Backend (.\gradlew.bat bootRun) và gọi API trên http://localhost:8080/api
POST /api/requests {"materialId":2,"departmentName":"Phong Sales","neededDate":"2026-12-25","quantity":25}
POST /api/requests {"materialId":2,"departmentName":"Phong Sales","neededDate":"2026-12-25","quantity":30}
GET  /api/requests?month=2026-12&status=APPROVED
GET  /api/requests?month=2026-13
POST /api/requests/1/approve
POST /api/requests/3/approve
POST /api/requests/999/approve
```

```text
[4.1 Create bad packSize] 400 {"error":"quantity must be a multiple of the pack size (10)"}
[4.1 Create valid packSize] 201 {"request":{"id":23,"material":{"id":2,"name":"But bi Thien Long","category":"OFFICE","unit":"cay","packSize":10,"unitPrice":4000,"stockQuantity":300},"departmentName":"Phong Sales","neededDate":"2026-12-25","quantity":30,"unitPrice":4000,"baseAmount":120000,"status":"PENDING","modifyCount":0,"addedAmount":0,"deliveryType":null,"handlingFee":0,"deliveryFee":0,"totalAmount":0,"issuedDate":null}}
[4.1 Filter 2026-12 APPROVED] 200 ids=[4,5,8]
[4.1 Filter bad month] 400 {"error":"month is not a valid month"}
[4.1 Approve #1 (today)] 200 status=APPROVED
[4.1 Approve #3 (past date)] 409 {"error":"The needed date has passed"}
[4.1 Approve #999] 404 {"error":"Request not found"}
```

---

## 3. Bằng chứng chạy thật – mục 4.2 (Tăng số lượng và lịch sử)

Ghi các ca: thêm 1–20 đơn vị, thêm từ 21 đơn vị, tăng vượt tồn kho, tăng bằng đúng tồn kho, tăng lần thứ 4, số lượng mới sai, yêu cầu đã qua ngày cần, xem lịch sử.

```shell
POST /api/requests/2/increase {"newQuantity":60}
POST /api/requests/5/increase {"newQuantity":150}
POST /api/requests/6/increase {"newQuantity":13}
POST /api/requests/6/increase {"newQuantity":12}
POST /api/requests/7/increase {"newQuantity":70}
POST /api/requests/2/increase {"newQuantity":65}
POST /api/requests/3/increase {"newQuantity":12}
GET  /api/requests/5
```

```text
[4.2 Increase #2 50->60 (+10)] 200 fee=40000 qty=60 modifyCount=1
[4.2 Increase #5 100->150 (+50)] 200 fee=276000 addedAmount=276000
[4.2 Increase #6 over stock (13>12)] 409 {"error":"Not enough stock for the new quantity"}
[4.2 Increase #6 equal stock (12==12)] 200 fee=6900000 qty=12
[4.2 Increase #7 4th time] 409 {"error":"Maximum increase limit (3) reached"}
[4.2 Increase #2 bad packSize] 400 {"error":"newQuantity must be a multiple of the pack size (10)"}
[4.2 Increase #3 past date] 409 {"error":"The needed date has passed"}
[4.2 History #5] 200 historyCount=1 firstAdded=50 fee=276000
```

---

## 4. Bằng chứng chạy thật – mục 4.3 (Xuất kho và báo cáo)

Ghi các ca: phí quản lý làm tròn xuống, phí quản lý tối thiểu, giao tận nơi có phí và được miễn phí, tồn kho giảm sau khi xuất, cách giao sai, xuất yêu cầu chưa duyệt, xuất khi không đủ tồn kho (theo quyết định của bạn), báo cáo một tháng, báo cáo sai tham số.

```shell
POST /api/requests/5/issue {"deliveryType":"DOOR"}
POST /api/requests/4/issue {"deliveryType":"DOOR"}
POST /api/requests/10/approve
POST /api/requests/10/issue {"deliveryType":"PICKUP"}
GET  /api/materials
POST /api/requests/1/issue {"deliveryType":"EXPRESS"}
POST /api/requests/2/issue {"deliveryType":"PICKUP"}
POST /api/requests/8/issue {"deliveryType":"PICKUP"}
GET  /api/reports/monthly?month=2026-12
GET  /api/reports/monthly?month=2026-99
```

```text
[4.3 Issue #5 DOOR (handling floor, delivery 30k)] 200 handling=17000 delivery=30000 total=923000 status=ISSUED
[4.3 Issue #4 DOOR (free delivery)] 200 handling=50000 delivery=0 total=2550000
[4.3 Issue #10 PICKUP (min handling 10k)] 200 handling=10000 delivery=0 total=170000
[4.3 Stock material #5 after issue] stockQuantity=250
[4.3 Issue bad deliveryType] 400 {"error":"deliveryType must be PICKUP or DOOR"}
[4.3 Issue non-APPROVED #2] 409 {"error":"Only APPROVED requests can be issued"}
[4.3 Issue #8 insufficient stock] 409 {"error":"Not enough stock to issue this request"}
[4.3 Monthly Report 2026-12] 200 {"month":"2026-12","categories":[{"category":"OFFICE","requestCount":3,"totalQuantity":140,"totalAmount":3357000},{"category":"CLEANING","requestCount":3,"totalQuantity":370,"totalAmount":2522000},{"category":"IT","requestCount":3,"totalQuantity":16,"totalAmount":5946000}],"totalRequests":9,"totalAmount":11825000}
[4.3 Monthly Report bad month] 400 {"error":"month is not a valid month"}
```

---

## 5. Phản biện mã agent – mục 4.4 (`sample-agent.diff`)

| STT | Đoạn mã lỗi | Hậu quả khi chạy thật (ví dụ bằng dữ liệu mẫu) | Cách sửa đúng |
|---|---|---|---|
| 1 | `IssueRequestService.java` (dòng 231–233 trong diff): `.filter(r -> r.getNeededDate().getMonthValue() == targetMonth.getMonthValue())` | Chỉ kiểm tra tháng mà bỏ qua năm. Khi gọi `GET /api/requests?month=2026-12`, kết quả trả nhầm cả yêu cầu `#20` (`2025-12-10`) và `#21` (`2025-12-19`) của năm 2025. | So sánh cả năm và tháng bằng `YearMonth.from(r.getNeededDate()).equals(targetMonth)`. |
| 2 | `IssueRequestService.java` (dòng 285 trong diff): `IssueRequest request = issueRequestRepository.findById(requestId).get();` | Gọi `.get()` trực tiếp trên `Optional` nên khi yêu cầu không tồn tại (VD `POST /api/requests/999/increase`), hệ thống ném `NoSuchElementException` và trả lỗi `500` thay vì `404`. | Dùng `IssueRequest request = findRequest(requestId);` (dùng `.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Request not found"))`). |
| 3 | `IssueRequestService.java` (dòng 306 trong diff): `if (request.getModifyCount() > MAX_INCREASE_COUNT)` | Dùng dấu `>` thay vì `>=`, cho phép tăng số lượng lần thứ 4 (vượt giới hạn 3 lần). Với dữ liệu mẫu `#7` (`modifyCount = 3`, `quantity = 60`), gọi `POST /api/requests/7/increase` với `newQuantity = 70` vẫn thành công (`200`) thay vì bị chặn `409`. | Sửa thành `if (request.getModifyCount() >= MAX_INCREASE_COUNT)`. |

---

## 6. Git, phạm vi sửa và build (mục 4.5)

Dán kết quả `git log --oneline`, `git diff --stat <commit đầu> HEAD`, `git status` và `npm run build` (trong `frontend/`). Ghi 1–2 câu nhận xét: có tệp nào bị sửa ngoài phạm vi không.

```text
> git log --oneline
3b71912 feat(4.3): add stock issue with fees, custom stock rule, and monthly report
25c89ad feat(4.2): add quantity increase with tiered fee and MySQL history
077cfdf feat(4.1): fix packSize validation, add month filter and request approval
d9ea2f5 docs: add project conventions, specification, and implementation plan
d6eda8c add

> git diff --stat d6eda8c HEAD
 starter-kit/AGENTS.md                              |  24 +++
 starter-kit/docs/PLAN.md                           |  37 ++++
 starter-kit/docs/SPEC.md                           |  97 +++++++++
 .../controller/IssueRequestController.java         |  34 ++-
 .../com/stockroom/controller/ReportController.java |  23 ++
 .../com/stockroom/dto/IncreaseQuantityRequest.java |  13 ++
 .../com/stockroom/dto/IssueRequestPayload.java     |  13 ++
 .../com/stockroom/dto/MonthlyCategoryReport.java   |  23 ++
 .../com/stockroom/dto/MonthlyReportResponse.java   |  23 ++
 .../com/stockroom/model/QuantityIncreaseLog.java   |  51 +++++
 .../repository/QuantityIncreaseLogRepository.java  |   9 +
 .../com/stockroom/service/IssueRequestService.java | 219 ++++++++++++++++++-
 starter-kit/stockroom-supply/frontend/src/App.jsx  | 237 ++++++++++++++++++++-
 .../frontend/src/api/requestsApi.js                |  41 +++-
 14 files changed, 837 insertions(+), 7 deletions(-)

> npm run build (trong frontend/)
vite v5.4.21 building for production...
✓ 32 modules transformed.
dist/index.html                   0.42 kB │ gzip:  0.29 kB
dist/assets/index-D5ARogeF.css    0.97 kB │ gzip:  0.47 kB
dist/assets/index-Dn9GNMw8.js   153.10 kB │ gzip: 48.89 kB
✓ built in 1.81s

> git status
nothing to commit, working tree clean

Nhận xét phạm vi sửa: Tất cả thay đổi chỉ nằm trong tài liệu chuẩn bị (AGENTS.md, docs/SPEC.md, docs/PLAN.md), mã nguồn Backend/Frontend của các mục 4.1–4.3 và submission.md. Không có tệp nào bị sửa ngoài phạm vi (sample-agent.diff, init.sql, .env đều giữ nguyên và không commit .env, build/, .gradle/, node_modules/).
```
