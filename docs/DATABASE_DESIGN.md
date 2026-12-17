# Database Design
The `stays` table keeps the starter columns and adds `reschedule_count`, `total_fee`, `discount`, and `final_amount`. The `stay_reschedule_history` table stores old/new dates, notice days, fee, TODAY, and technical sequence data.

Initial data is in `database/init.sql`. Existing installations should run `database/migration.sql`; it does not drop tables or sample stays. The migration adds missing columns, creates history and capacity indexes, and backfills completed stays where final amount is absent.
