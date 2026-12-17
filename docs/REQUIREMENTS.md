# PawCare Requirements
PawCare manages kennel stays, filtering, cancellation, rescheduling, completion, loyalty discounts, occupancy, and daily revenue.

## Functional requirements
- List 9 initial stays and support trimmed, case-insensitive pet-name search and status filtering.
- Create SMALL/LARGE stays with 1-30 nights, valid future dates, fixed prices, and 4-booked-stay capacity per cage/date.
- Cancel only BOOKED stays without deleting records.
- Reschedule only BOOKED stays, no more than twice, with TODAY-based notice fees and persistent history.
- Complete only BOOKED stays, accept PAW10 only for stays of at least 2 nights, and reject all invalid codes.
- Report occupied/available SMALL and LARGE cages and completed-stay revenue for an exact date.

## Statuses
`BOOKED`, `CANCELLED`, `COMPLETED`.

## Acceptance boundaries
Invalid dates return 400, missing records return 404, full capacity and business conflicts return 409. Data remains in MySQL after reload and cancelled stays remain in the database.
