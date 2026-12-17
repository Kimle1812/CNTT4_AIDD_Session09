USE pawcare_db;

-- Run once against an existing pawcare_db database.
-- This migration is intentionally non-destructive.
SET @sql = (SELECT IF(COUNT(*) = 0,
  'ALTER TABLE stays ADD COLUMN reschedule_count INT NOT NULL DEFAULT 0',
  'SELECT 1')
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'stays' AND column_name = 'reschedule_count');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = (SELECT IF(COUNT(*) = 0,
  'ALTER TABLE stays ADD COLUMN total_fee INT NOT NULL DEFAULT 0',
  'SELECT 1')
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'stays' AND column_name = 'total_fee');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = (SELECT IF(COUNT(*) = 0,
  'ALTER TABLE stays ADD COLUMN discount INT NOT NULL DEFAULT 0',
  'SELECT 1')
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'stays' AND column_name = 'discount');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = (SELECT IF(COUNT(*) = 0,
  'ALTER TABLE stays ADD COLUMN final_amount INT NULL',
  'SELECT 1')
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'stays' AND column_name = 'final_amount');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS stay_reschedule_history (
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

SET @sql = (SELECT IF(COUNT(*) = 0,
  'ALTER TABLE stays ADD INDEX idx_stays_capacity (check_in_date, kennel_type, status)',
  'SELECT 1')
  FROM information_schema.statistics
  WHERE table_schema = DATABASE() AND table_name = 'stays' AND index_name = 'idx_stays_capacity');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE stays
SET final_amount = total_price + total_fee - discount
WHERE status = 'COMPLETED' AND final_amount IS NULL;

CREATE TABLE IF NOT EXISTS pawcare_capacity_lock (
  id TINYINT PRIMARY KEY
);
INSERT IGNORE INTO pawcare_capacity_lock (id) VALUES (1);
