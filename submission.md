# PHIẾU NỘP BÀI - HACKATHON 01

- **Mã đề:** 01
- **Họ và tên:** Nguyễn Thị Kim Lệ
- **Lớp:** CNTT4
- **Link repository GitHub:**
- **Hệ điều hành:** Windows
- **Java:** 17.0.12
- **Gradle:** Wrapper 8.10.2
- **Node.js:** 22.18.0

---

## 1. Quy trình AI-Driven và tài liệu trong repository

Các tài liệu và mã nguồn liên quan:

```text
AGENTS.md
README.md
docs/REQUIREMENTS.md
docs/BUSINESS_RULES.md
docs/IMPLEMENTATION_PLAN.md
docs/API_SPECIFICATION.md
docs/DATABASE_DESIGN.md
docs/TEST_PLAN.md
docs/WORK_LOG.md
pawcare-clinic/database/init.sql
pawcare-clinic/database/migration.sql
pawcare-clinic/backend/src/main/java/com/pawcare/
pawcare-clinic/frontend/src/
```

Quy ước dự án giữ TODAY mặc định là `2026-12-20`, dùng MySQL làm nguồn dữ liệu, không sửa `sample-agent.diff`, và không mở hoặc commit `.env`. Kiểm thử API bên dưới chạy trên MySQL test độc lập, không phải dữ liệu của cơ sở dữ liệu MySQL đang dùng cho công việc khác.

---

## 2. Bằng chứng chạy thật - Vấn đề 1

Các request sau đã chạy trên backend tại cổng 8080, kết nối MySQL test độc lập trên cổng 3307:

```text
GET /api/health
HTTP 200
{"ok":true,"today":"2026-12-20"}

GET /api/stays
HTTP 200
Trả 9 đơn mẫu, sắp xếp theo id tăng dần.

GET /api/stays?petName=%20milo%20
HTTP 200
Trả đơn Milo; tìm kiếm đã bỏ khoảng trắng hai đầu và không phân biệt hoa thường.

GET /api/stays?status=INVALID
HTTP 400
{"error":"Invalid stay status"}

POST /api/stays
Request: {"petName":"Coco","ownerName":"Test Owner","cageType":"SMALL","checkInDate":"2026-12-27","nights":3}
HTTP 201
Đơn id=10, totalPrice=600000, status=BOOKED.

POST /api/stays với checkInDate=2026-02-31
HTTP 400
{"error":"checkInDate is not a valid calendar date"}

POST /api/stays với checkInDate=2026-12-19
HTTP 400
{"error":"checkInDate cannot be before TODAY"}

POST /api/stays SMALL, ngày 2026-12-26 khi đã đủ 4 đơn SMALL
HTTP 409
{"error":"New date is at full capacity"}

POST /api/stays LARGE, ngày 2026-12-26
HTTP 201
Xác nhận sức chứa LARGE được tính riêng với SMALL.

POST /api/stays với nights=1.5
HTTP 400
{"error":"Invalid JSON or field value"}

PATCH /api/stays/10/cancel
HTTP 200
Trạng thái chuyển thành CANCELLED; dòng dữ liệu không bị xóa.

PATCH /api/stays/10/cancel lần thứ hai
HTTP 409
{"error":"Only BOOKED stays can be cancelled"}

PATCH /api/stays/4/cancel (đơn CANCELLED)
HTTP 409

PATCH /api/stays/5/cancel (đơn COMPLETED)
HTTP 409
```

---

## 3. Bằng chứng chạy thật - Vấn đề 2

Các request đổi lịch và truy vấn lịch sử đã chạy trên MySQL test độc lập:

```text
Milo: đổi ngày cũ 2026-12-25 sang 2026-12-27
HTTP 200, noticeDays=5, fee=0.

Bong: lần đổi thứ nhất, ngày cũ 2026-12-22, TODAY=2026-12-20
HTTP 200, noticeDays=2, fee=90000 (15% của 600000).

Bong: lần đổi thứ hai sang 2026-12-29
HTTP 200, noticeDays=8, fee=0, rescheduleCount=2.

Bong: lần đổi thứ ba
HTTP 409
{"error":"Maximum reschedule limit reached"}

Lucky: đổi ngay trong ngày 2026-12-20
HTTP 200, noticeDays=0, fee=150000 (30% của 500000).

GET /api/stays/2/reschedule-history
HTTP 200
Trả hai mục lịch sử của Bong, gồm ngày cũ/mới, noticeDays và fee.

Đổi đơn CANCELLED hoặc COMPLETED
HTTP 409.

Đổi sang ngày không hợp lệ 2026-02-31
HTTP 400.
```

Các thao tác cập nhật stay và ghi lịch sử chạy trong transaction. Kiểm tra sức chứa theo ngày nhận, loại chuồng và trạng thái BOOKED.

---

## 4. Bằng chứng chạy thật - Vấn đề 3

### Kiểm thử tự động

```text
StayServiceTest: 3 test, 0 lỗi
- PAW10 cho 2 đêm: discount=60000, finalAmount=540000.
- PAW10 cho 1 đêm: bị từ chối.
- Hoàn tất đơn CANCELLED: bị từ chối.

ReportServiceTest: 2 test, 0 lỗi
- Ngày không có đơn COMPLETED: các chỉ số doanh thu bằng 0.
- totalPrice=600000, totalFee=90000, discount=60000:
  netRevenue=630000.

CreateStayRequestTest: 2 test, 0 lỗi
- nights=1.5 bị từ chối.
- nights=2 được chấp nhận.
```

### Kiểm thử API/MySQL

```text
PATCH /api/stays/2/complete
Request: {"loyaltyCode":"PAW10"}
HTTP 200
totalPrice=600000, totalFee=90000, discount=60000, finalAmount=630000.

PATCH /api/stays/1/complete
Không nhập mã ưu đãi.
HTTP 200, discount=0, finalAmount=400000.

PATCH /api/stays/6/complete với PAW10 (đơn 1 đêm)
HTTP 400
{"error":"PAW10 requires at least 2 nights"}

PATCH /api/stays/7/complete với mã INVALID
HTTP 400
{"error":"Only PAW10 is accepted"}

Hủy hoặc đổi lịch đơn COMPLETED
HTTP 409.

GET /api/reports/daily?date=2026-12-29
HTTP 200
completedCount=1, grossRevenue=600000,
totalRescheduleFee=90000, totalDiscount=60000, netRevenue=630000.

GET /api/reports/daily?date=2026-12-26
HTTP 200
Tại thời điểm request: SMALL used=4/4, LARGE used=0/4.
Kết quả được ghi trước khi tạo đơn LARGE kiểm thử bổ sung cho cùng ngày.

GET /api/reports/daily (thiếu date)
HTTP 400
{"error":"date is required"}

GET /api/reports/daily?date=2026-02-31
HTTP 400
{"error":"date is not a valid calendar date"}
```

---

## 5. Phản biện mã agent - Vấn đề 4 (`sample-agent.diff`)

| STT | Vị trí / đoạn mã lỗi | Hậu quả thực tế | Cách sửa |
|---|---|---|---|
| 1 | `cancelStay` bỏ kiểm tra trạng thái `BOOKED` và đặt `CANCELLED` trực tiếp | Có thể hủy lại đơn `CANCELLED` hoặc hủy đơn `COMPLETED`, trái quy tắc nghiệp vụ | Khóa dòng bằng `PESSIMISTIC_WRITE`; chỉ hủy khi trạng thái hiện tại là `BOOKED` |
| 2 | `countByCheckInDateAndStatus(newDate, BOOKED)` không lọc `kennelType` | Số đơn `SMALL` và `LARGE` bị cộng chung, dẫn đến kết luận sức chứa sai | Đếm theo ngày nhận, loại chuồng và trạng thái `BOOKED` |
| 3 | Tính ngày bằng `between(oldCheckInDate, newDate)`, không ghi lịch sử và thiếu transaction/kiểm tra điều kiện | Tính phí dựa trên ngày mới thay vì ngày báo trước; có thể vượt giới hạn đổi lịch hoặc cập nhật dở dang, mất lịch sử | Tính từ `TODAY` đến ngày cũ; kiểm tra giới hạn và trạng thái; khóa dữ liệu, cập nhật stay và ghi lịch sử trong cùng transaction |

`sample-agent.diff` không bị chỉnh sửa.

---

## 6. Build, giao diện và Git

### Build và test Backend

```text
Lệnh: .\gradlew.bat --no-daemon clean build
Kết quả: BUILD SUCCESSFUL
8 actionable tasks
7 test, 0 lỗi.
```

### Build Frontend

```text
Lệnh: npm ci
Kết quả: cài đặt thành công.

Lệnh: npm run build
Kết quả: Vite build thành công; 31 modules transformed.
```

### Chạy Frontend

```text
Lệnh: npm run dev -- --host 127.0.0.1
Vite sẵn sàng tại http://127.0.0.1:5173/
GET http://127.0.0.1:5173/ -> HTTP 200.
```

Chưa kiểm tra Browser Console/Network bằng trình duyệt tự động; HTTP 200 chỉ xác nhận máy chủ frontend phản hồi, không thay thế kiểm tra thao tác giao diện.

### Git và an toàn kho mã

Các commit tiến độ gần nhất đã xác nhận:

```text
acc1ce8 docs: record live MySQL credential blocker
a1a1f7b docs: finalize submission evidence report
e606eca fix: serialize PawCare capacity mutations with MySQL locking
c67e915 fix: harden PawCare concurrency and migration setup
a77be53 feat: implement PawCare backend and React integration
dae5501 docs: define PawCare requirements and implementation plan
3b9ece5 chore: initialize PawCare starter kit
```

`.env` không được track; chỉ `.env.example` được track. Không commit `backend/build/`, `backend/.gradle/` hoặc `frontend/node_modules/`. Database test độc lập được khởi tạo từ dữ liệu mẫu; không thay đổi database nghiệp vụ bên ngoài.

Tại thời điểm hoàn thiện phiếu này, worktree có thay đổi chưa commit ở `submission.md`, `CreateStayRequest.java`, `StrictIntegerDeserializer.java` và `CreateStayRequestTest.java`. Chưa tạo commit cho các thay đổi này.

---

## 7. Trạng thái cuối và giới hạn

- Đã khởi động MySQL test độc lập tại `127.0.0.1:3307`, Backend tại cổng `8080` và Frontend tại cổng `5173` để thực hiện các kiểm tra nêu trên. Các process test đã được dừng sau khi hoàn tất.
- Đã gọi API thật cho danh sách, lọc, tạo, hủy, đổi lịch, lịch sử, hoàn tất và báo cáo.
- Các thao tác kiểm thử đã làm thay đổi dữ liệu trong database test độc lập; không dùng dữ liệu này làm bằng chứng rằng database khác đã được thay đổi.
- Chưa xác nhận lỗi Console trình duyệt hoặc hoàn tất toàn bộ kịch bản bằng thao tác UI.
- Các kết quả nêu trên là kết quả đã quan sát được; không tự điền kết quả chưa chạy.
