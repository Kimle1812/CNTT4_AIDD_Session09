# PHIẾU NỘP BAI - HACKATHON 01

- **Ma de:** 01
- **Ho va ten:** Nguyen Thi Kim Le
- **Lop:** CNTT4
- **Link repository GitHub:**
- **He dieu hanh:** Windows
- **Phien ban Java:** 17.0.12
- **Phien ban Gradle:** Wrapper 8.10.2
- **Phien ban Node:** 22.18.0

---

## 1. Tom tat quy trinh AI-Driven va tai lieu trong repository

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

Quy trinh da thong nhat cac quy tac du an, TODAY = 2026-12-20, MySQL la nguon du lieu duy nhat, khong thay doi sample-agent.diff va khong mo hoac commit .env.

---

## 2. Bang chung chay that - Van de 1

Backend unit test va frontend build da chay thanh cong. Kiem chung MySQL/API truc tiep chua thuc hien duoc vi moi truong hien tai khong co thong tin ket noi MySQL hop le. Khong co API/MySQL bang chung gia trong muc nay.

### Ket qua da kiem chung bang test

```text
Khong co test V1-01 den V1-24 trong dong suot nay vi gia lap unit test khong thay the kiem tra MySQL/API.
Trang thai nay phai duoc thay the bang bang chung curl/Postman sau khi cau hinh DB_URL, DB_USERNAME va DB_PASSWORD.
```

### Cau hinh va loi thuc te da gap

```text
Lenh khoi dong backend:
.\gradlew.bat bootRun

Ket qua:
Access denied for user 'root'@'localhost' (using password: NO)

Ket luan:
Backend khong ket noi duoc MySQL cho den khi runtime nhan duoc credential hop le.
Khong doc, khong ghi, khong in .env hoac password.
```

Da kiem tra lan thu hai vao 2026-12-17:

```text
DB_URL: khong xuat hien trong process
DB_USERNAME: khong xuat hien trong process
DB_PASSWORD: khong xuat hien trong process
PAWCARE_TODAY: khong xuat hien trong process

MySQL80: Running
Ket noi bang backend voi gia tri mac dinh: Access denied for user 'root'@'localhost' (using password: NO)
```

Vi du lieu xac thuc khong san sang trong process, viec dung curl/API/MySQL bi chan.

### Trien khai V1 trong ma nguon

- GET /api/stays: danh sach sap tang id, tim ten gan dung, loc trang thai.
- POST /api/stays: validation ten, chuong, ngay, so dem va tinh totalPrice tu backend.
- PATCH /api/stays/{id}/cancel: khoa dong, chi cho phep trang thai BOOKED.
- Khoa MySQL trang thai va lock dieu kien suc chua trong transaction.

---

## 3. Bang chung chay that - Van de 2

Chua co bang chung API/MySQL truc tiep cho V2. Ma nguon da trien khai:

- Chi cho phep doi BOOKED.
- Gioi han rescheduleCount toi da 2.
- Ngay moi truoc TODAY hoac trung ngay cu tra 400.
- Don qua han tra 409.
- NOTICE >= 3: 0 VND.
- NOTICE 1 hoac 2: 15% cua totalPrice lam tron HALF_UP.
- NOTICE 0: 30% cua totalPrice lam tron HALF_UP.
- Kiem tra suc chua theo check_in_date, kennel_type va BOOKED.
- Tao ban ghi lich su trong cung transaction voi cap nhat stay.
- Lock capacity gate bang MySQL va pessimistic lock tren stay.

Khi MySQL duoc cau hinh, cac thong so 15% va 30% co the kiem tra lai truc tiep theo cac du lieu sau:

```text
Mau #1 Milo: totalPrice 400000, ngay cu 2026-12-25, TODAY 2026-12-20
Mau #2 Bong: totalPrice 600000, NOTICE 2, fee mong doi 90000
Mau #3 Lucky: totalPrice 500000, NOTICE 0, fee mong doi 150000
```

Cac gia tri tren la mong doi nghiep vu, khong phai bang chung da chay tren MySQL.

---

## 4. Bang chung chay that - Van de 3

Da chay unit test cho logic hoan tat va bao cao.

```text
StayServiceTest: 3 test
- PAW10 voi 2 dem: discount 60000 va finalAmount 540000
- PAW10 voi 1 dem: bi tu choi 400
- Hoan tat don CANCELLED: bi tu choi 409

Ket qua: 3 test, 0 failures, 0 errors
```

```text
ReportServiceTest: 2 test
- Ngay khong co COMPLETED: completedCount 0, netRevenue 0
- COMPLETED 600000, fee 90000, discount 60000: netRevenue 630000

Ket qua: 2 test, 0 failures, 0 errors
```

Chua co bang chung API/MySQL cho cac ca bao cao ngay 2026-12-29 va 2026-12-26 vi chua the khoi dong backend voi database.

---

## 5. Phan bien ma agent - Van de 4

| STT | Vi tri / doan ma loi | Hau qua khi chay thuc te | Cach sua dung |
|---|---|---|---|
| 1 | `cancelStay` bo kiem tra trang thai BOOKED va truc tiep dat CANCELLED | Don da CANCELLED hoac COMPLETED co the bi huy lai, vi pham nghiep vu va de race condition | Dung PESSIMISTIC_WRITE lock va chi thay doi khi trang thai hien tai la BOOKED |
| 2 | Dem capacity bang `countByCheckInDateAndStatus(newDate, StayStatus.BOOKED)` ma khong loc kennelType | Don SMALL co the bi tinh cung voi LARGE va bao day/khong day sai | Dem dong thoi theo checkInDate, kennelType va StayStatus.BOOKED |
| 3 | Tinh ngay theo oldCheckInDate va newCheckInDate thay vi TODAY; khong tao history va khong transaction/lock | Phi tinh sai, co the vuot gioi han 2 lan, mat lich su neu mot phan ghi that bai | Tinh notice tu TODAY den old date, lock don/capacity, cap nhat stay va luu history trong transaction |

Tep sample-agent.diff khong duoc thay doi.

---

## 6. Kiem soat thay doi, Build va lich su Git

### Backend build

```text
Lenh: .\gradlew.bat clean build
Ket qua: BUILD SUCCESSFUL
8 actionable tasks
5 test da dat: 0 failures
```

### Frontend build

```text
Lenh: npm ci
Ket qua: added 63 packages

Lenh: npm run build
Kq: vite build BUILD SUCCESSFUL
31 modules transformed
dist/index.html va cac assets da duoc tao
```

### Git log

```text
e606eca fix: serialize PawCare capacity mutations with MySQL locking
c67e915 fix: harden PawCare concurrency and migration setup
a77be53 feat: implement PawCare backend and React integration
dae5501 docs: define PawCare requirements and implementation plan
3b9ece5 chore: initialize PawCare starter kit
```

### Git diff / status

```text
Tong thay doi so voi commit goc: 40 files, 1270 insertions, 161 deletions.
git status --short: sach.
sample-agent.diff: khong thay doi.
Khong co .env duoc track.
backend/build, backend/.gradle va frontend/node_modules khong duoc commit.
```

---

## 7. Han che va viec con lai

- Can cau hinh DB_URL, DB_USERNAME va DB_PASSWORD bang bien moi truong ma khong doi .env.
- Can khoi dong MySQL va backend, sau do thu cac API bang curl hoac script.
- Can bo sung bang chung thuc te cho tat ca cac edge case V1 va V2.
- Can mo frontend va kiem tra Console/Network sau khi backend da ket noi database.
- Submission nay khong tuyen bo PASS cho cac muc chua chay thuc te.
