# Delivery email OTP implementation

## Scope

This update is limited to the existing delivery-completion workflow. Existing beneficiary registration, Aadhaar/e-KYC approvals, ration-card applications, FPS assignment, and other modules are retained.

## Existing delivery flow retained

- FPS creates/assigns a delivery request as before.
- The assigned delivery partner sees the same assigned-deliveries page.
- Delivery history continues to show records with status `DELIVERED`.
- The old direct-delivery URL remains as a compatibility redirect but no longer changes the database status.

## New confirmation flow

1. Delivery partner submits `POST /delivery/assigned/request-otp`.
2. Server verifies that the current delivery partner owns the delivery request.
3. Server finds the beneficiary's registered email through `beneficiaries.user_id -> users.user_id`.
4. A random six-digit OTP is generated and emailed to the beneficiary.
5. Only the BCrypt hash, expiry, send time and attempt counters are stored in `delivery_requests`.
6. Status becomes `DELIVERY_CONFIRMATION_PENDING`.
7. Delivery partner submits the beneficiary-shared OTP to `POST /delivery/assigned/verify-otp`.
8. A valid OTP changes status to `DELIVERED`, sets `delivered_date`, clears OTP data and publishes the existing delivery-completed event.
9. Invalid/expired OTPs do not change the delivery status.
10. If delivery cannot be completed, `POST /delivery/assigned/attempt` records a reason and sets `DELIVERY_ATTEMPTED`.

## OTP policy

The implementation uses existing `app.otp` settings:
- Length: 6 digits
- Expiry: 5 minutes
- Maximum verification attempts: 5
- Resend cooldown: 60 seconds
- Maximum requests per delivery per 24-hour window: 5

## Changed files

- `DeliveryRequest.java`: delivery OTP and failed-attempt persistence fields.
- `DeliveryService.java`: OTP generation, email dispatch, OTP verification, failed attempt handling, and no direct completion.
- `DeliveryController.java`: request OTP, verify OTP and delivery-attempt POST routes; legacy direct route now redirects without changing status.
- `DeliveryDTO.java`: failed-attempt details.
- `EmailService.java`: strict delivery OTP email sending method.
- `assignedDeliveries.jsp`: OTP request, OTP verification and failed-attempt forms.
- `janseva_schema.sql`: new columns for fresh databases.
- `migration_email_delivery_confirmation.sql`: additive migration for existing databases.
- `application.properties`: existing mail settings are reused; mail remains disabled by default.

## Existing database migration

Run once:

```bash
mysql -u root -p janseva < database/migration_email_delivery_confirmation.sql
```

The migration adds nullable OTP metadata and default-zero counters. It does not drop tables or delete existing delivery records.

## SMTP configuration

Set `JANSEVA_MAIL_ENABLED=true` and configure `JANSEVA_MAIL_HOST`, `JANSEVA_MAIL_PORT`, `JANSEVA_MAIL_USERNAME`, `JANSEVA_MAIL_PASSWORD`, and `JANSEVA_MAIL_FROM`.

Delivery OTP dispatch fails closed if email is disabled or SMTP sending fails. It does not claim that an OTP was sent.

## Verification

Static source checks and ZIP integrity checks are performed during packaging. Maven compilation and runtime SMTP/database integration tests must be run in the user's configured environment.
