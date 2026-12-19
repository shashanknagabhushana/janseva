# JanSEVA workflow update report

## Requested workflow implemented

1. Beneficiary registration remains free of registration OTP email dispatch.
2. Beneficiary accounts are created with PENDING status and require administrator approval before login.
3. Beneficiaries must add at least one family member. Each family member requires a name, age, relation, and 12-digit Aadhaar number.
4. Beneficiaries must upload their own Aadhaar document. The latest Aadhaar submission must be APPROVED by an administrator.
5. Beneficiaries must upload an e-KYC photograph. The latest e-KYC submission must be APPROVED by an administrator.
6. The ration-card form is displayed only when all prerequisites pass. The service layer checks the same requirements on every application POST request.
7. A pending Aadhaar/e-KYC submission cannot be duplicated. Rejected submissions can be uploaded again.
8. Persistent in-app notifications are created for registration, family changes, Aadhaar submission/review, e-KYC submission/review, and ration-card application/review. Beneficiaries can see the latest messages on the dashboard and all messages on the Notifications page.

## Database update

For an existing database, run `database/migration_add_beneficiary_notifications.sql` once. The new entity maps to `beneficiary_notifications`. The main schema script also includes the new table for fresh installations.

## Email behavior

No registration OTP email is sent. Optional email notifications remain controlled by `JANSEVA_MAIL_ENABLED`; this package defaults mail off so a missing or broken SMTP setup does not block the beneficiary workflow. In-app notifications are stored in MySQL and do not depend on SMTP.

## Password behavior

Account passwords remain plain text as previously requested. This is insecure and is not appropriate for production or real citizen data. OTP values are still hashed; OTP hashes are not account passwords.

## Verification status

Static checks performed: POM XML parses; modified Java files have balanced braces and parentheses; new entity, repository, service, JSP and SQL migration files are present. Maven compilation and integration tests were not run in this environment because Maven is not installed. Run `mvn clean test` and `mvn spring-boot:run` on the project machine after applying the SQL migration.


## Delivery confirmation update

The existing delivery assignment and delivery history flow is retained. The former direct `DELIVERED` action is blocked. Delivery partners now request an email OTP, enter the beneficiary-shared OTP, and only a successful server-side verification changes the order to `DELIVERED`. Failed attempts are recorded as `DELIVERY_ATTEMPTED`. OTP values are BCrypt-hashed and expire after five minutes. The database migration is `database/migration_email_delivery_confirmation.sql`.

## Existing project flow preservation

No beneficiary registration, ration-card eligibility, FPS assignment, stock, or other module workflow was intentionally replaced. The changes are confined to delivery confirmation, the delivery request entity/DTO/service/controller/view, email service, delivery table schema migration, and setup documentation.
