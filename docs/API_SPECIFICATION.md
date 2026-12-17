# PawCare API
- `GET /api/health`
- `GET /api/stays`
- `GET /api/stays?petName=milo&status=BOOKED`
- `POST /api/stays`
- `PATCH /api/stays/{id}/cancel`
- `PATCH /api/stays/{id}/reschedule` with `{ "newCheckInDate": "2026-12-27" }`
- `GET /api/stays/{id}/reschedule-history`
- `PATCH /api/stays/{id}/complete` with `{ "loyaltyCode": "PAW10" }`
- `GET /api/reports/daily?date=2026-12-26`

Successful creates return 201. Other successful requests return 200. Invalid input returns 400, missing stays return 404, and business conflicts return 409. Error bodies use `{"error":"Meaningful message"}`.
