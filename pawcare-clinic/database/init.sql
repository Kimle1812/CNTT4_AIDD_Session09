CREATE DATABASE IF NOT EXISTS pawcare_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pawcare_db;

DROP TABLE IF EXISTS reschedule_logs;
DROP TABLE IF EXISTS stay_reschedule_history;
DROP TABLE IF EXISTS stays;
DROP TABLE IF EXISTS pawcare_capacity_lock;

CREATE TABLE stays (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  pet_name VARCHAR(100) NOT NULL,
  owner_name VARCHAR(100) NOT NULL,
  kennel_type VARCHAR(10) NOT NULL,
  check_in_date DATE NOT NULL,
  nights INT NOT NULL,
  total_price INT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'BOOKED',
  reschedule_count INT NOT NULL DEFAULT 0,
  total_fee INT NOT NULL DEFAULT 0,
  discount INT NOT NULL DEFAULT 0,
  final_amount INT
);

-- Default system date (PAWCARE_TODAY): 2026-12-20
INSERT INTO stays (pet_name, owner_name, kennel_type, check_in_date, nights, total_price, status) VALUES
  ('Milo',  'Nguyen Minh Anh', 'SMALL', '2026-12-25', 2, 400000, 'BOOKED'),
  ('Bong',  'Tran Quoc Bao',   'SMALL', '2026-12-22', 3, 600000, 'BOOKED'),
  ('Lucky', 'Le Thu Ha',       'LARGE', '2026-12-20', 2, 500000, 'BOOKED'),
  ('Kiki',  'Pham Gia Huy',    'SMALL', '2026-12-28', 1, 200000, 'CANCELLED'),
  ('Max',   'Do Hai Nam',      'LARGE', '2026-12-15', 2, 500000, 'COMPLETED'),
  ('Su',    'Vo Lan Chi',      'SMALL', '2026-12-26', 1, 200000, 'BOOKED'),
  ('Bi',    'Hoang Duc Anh',   'SMALL', '2026-12-26', 1, 200000, 'BOOKED'),
  ('Na',    'Bui Thanh Mai',   'SMALL', '2026-12-26', 1, 200000, 'BOOKED'),
  ('Xoai',  'Dang Quang Vinh', 'SMALL', '2026-12-26', 1, 200000, 'BOOKED');

UPDATE stays
SET final_amount = total_price + total_fee - discount
WHERE status = 'COMPLETED' AND final_amount IS NULL;

CREATE TABLE stay_reschedule_history (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  stay_id BIGINT NOT NULL,
  old_check_in_date DATE NOT NULL,
  new_check_in_date DATE NOT NULL,
  notice_days INT NOT NULL,
  fee INT NOT NULL,
  rescheduled_at DATE NOT NULL,
  created_sequence BIGINT NOT NULL,
  CONSTRAINT fk_reschedule_stay FOREIGN KEY (stay_id) REFERENCES stays(id),
  INDEX idx_reschedule_stay (stay_id, id)
);

CREATE INDEX idx_stays_capacity ON stays (check_in_date, kennel_type, status);

CREATE TABLE pawcare_capacity_lock (
  id TINYINT PRIMARY KEY
);
INSERT INTO pawcare_capacity_lock (id) VALUES (1);
