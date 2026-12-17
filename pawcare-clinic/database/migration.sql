-- Run once against an existing pawcare_db database.
-- This migration is intentionally non-destructive.
ALTER TABLE stays ADD COLUMN IF NOT EXISTS reschedule_count INT NOT NULL DEFAULT 0;
ALTER TABLE stays ADD COLUMN IF NOT EXISTS total_fee INT NOT NULL DEFAULT 0;
ALTER TABLE stays ADD COLUMN IF NOT EXISTS discount INT NOT NULL DEFAULT 0;
ALTER TABLE stays ADD COLUMN IF NOT EXISTS final_amount INT NULL;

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

CREATE INDEX IF NOT EXISTS idx_stays_capacity
  ON stays (check_in_date, kennel_type, status);

UPDATE stays
SET final_amount = total_price + total_fee - discount
WHERE status = 'COMPLETED' AND final_amount IS NULL;
