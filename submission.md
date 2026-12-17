# PHIẾU NỘP BÀI – HACKATHON 01 (150 PHÚT)

- **Mã đề:** 01
- **Họ và tên:Nguyễn Thị Kim Lệ**
- **Lớp:CNTT4**
- **Link repository GitHub:**
- **Hệ điều hành:** Windows
- **Phiên bản Java, Gradle, Node:** Java 17.0.12; Gradle Wrapper 8.10.2; Node 22.18.0

---

## 1. Tóm tắt quy trình AI-Driven & Tài liệu trong repository
Liệt kê đường dẫn các tệp quy ước, phân tích/đặc tả và kế hoạch bạn đã tạo trong repository:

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
database/init.sql
database/migration.sql
```

---

## 2. Bằng chứng chạy thật – Vấn đề 1 (Quản lý đơn cốt lõi: Danh sách, Lọc, Tạo đơn, Huỷ đơn)
Dán đầu vào và kết quả chạy thực tế (cả ca thành công lẫn ca lỗi biên như tìm `" milo "`, trạng thái sai, đầy 4 chuồng, huỷ đơn đã huỷ):

```text
Not completed: live MySQL/API data evidence is blocked because the process rejected the default root credentials.
Unit verification completed for completion and report business rules; see backend/build/test-results/test.
The backend cannot reach live MySQL until DB_URL, DB_USERNAME, and DB_PASSWORD are configured in the runtime environment.
```

---

## 3. Bằng chứng chạy thật – Vấn đề 2 (Đổi ngày nhận chuồng & Lịch sử đổi lịch)
Dán đầu vào và kết quả chạy thực tế (phí 0%, phí 15%, phí 30%, chặn lần 3, chặn đầy 4 chỗ cùng loại, lịch sử đổi):

```text
Not completed: live MySQL/API evidence is blocked by missing configured database credentials.
Implementation includes TODAY-based notice fee calculation, 2-change limit, cage/date capacity, pessimistic locking, and persistent history.
```

---

## 4. Bằng chứng chạy thật – Vấn đề 3 (Hoàn tất đơn với PAW10 & Báo cáo theo ngày)
Dán đầu vào và kết quả chạy thực tế (hoàn tất đơn #2 có PAW10, từ chối mã sai/đơn 1 đêm, báo cáo ngày 2026-12-29 & 2026-12-26):

```text
Not completed: live completion/report evidence is blocked by missing configured database credentials.
Unit tests verified PAW10 10% discount, 1-night PAW10 rejection, cancelled completion rejection, and 630000 VND report scenario.
```

---

## 5. Phản biện mã agent – Vấn đề 4 (`sample-agent.diff`)

| STT | Vị trí / Đoạn mã lỗi | Hậu quả khi chạy thực tế | Cách sửa đúng |
|---|---|---|---|
| 1 | `cancelStay` bỏ kiểm tra trạng thái BOOKED và trực tiếp đặt CANCELLED | CANCELLED/COMPLETED có thể bị hủy lại; vi phạm trạng thái và race condition | Khóa dòng bằng PESSIMISTIC_WRITE và chỉ cho phép khi trạng thái hiện tại là BOOKED |
| 2 | `countByCheckInDateAndStatus(newDate, BOOKED)` không lọc `kennelType` | Đơn SMALL có thể trùng loại được tính theo tổng cả LARGE và thông báo đầy sai | Tách đếm theo cả check-in date, kennel/cage type và trạng thái BOOKED |
| 3 | Tính `ChronoUnit.DAYS.between(oldCheckInDate, newDate)`, không lưu history/transaction và thiếu kiểm tra ngày/giới hạn | Phí bị tính sai theo ngày mới, có thể đổi quá 2 lần/ngày cũ, mất lịch sử hoặc cập nhật nửa chừng | Tính notice theo TODAY đến old date, kiểm tra mọi điều kiện, dùng transaction/lock, cộng fee và ghi history cùng lúc |

---

## 6. Rà soát thay đổi, Build React & Lịch sử Git
Dán kết quả `git log --oneline`, `git diff --stat` (hoặc `git log --stat -n 3`), `git status` và kết quả `npm run build` ở `frontend/`:

```text
Backend: ./gradlew.bat clean test -> BUILD SUCCESSFUL; 5 tests, 0 failures.
Frontend: npm ci -> successful; npm run build -> successful.
npm audit reported 1 moderate and 1 critical dependency advisory; no force fix was applied.
Git baseline commit: 3b9ece5.
Live MySQL/API verification: NOT RUN due to missing valid external DB credentials.
```