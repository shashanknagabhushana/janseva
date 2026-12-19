# JanSEVA setup guide

## Existing database

Run the required migrations once against the existing `janseva` database:

```bash
mysql -u root -p janseva < database/migration_add_beneficiary_notifications.sql
mysql -u root -p janseva < database/migration_email_delivery_confirmation.sql
mysql -u root -p janseva < database/migration_add_stock_allocations.sql
```

For a brand-new, empty database, run only `database/janseva_schema.sql` instead;
it already includes every required table, including `stock_allocations`.

The application uses `spring.jpa.hibernate.ddl-auto=validate`. If any table or
column is missing, startup fails with `Schema-validation: missing table ...` or
`Schema-validation: missing column ...`. Run the scripts above against the same
database configured by `JANSEVA_DB_URL`, not just against any local `janseva`
schema.

The beneficiary workflow remains unchanged: a beneficiary must add family members, submit Aadhaar and e-KYC documents, and receive administrator approval before applying for a ration card.

## Email OTP delivery confirmation

The delivery partner cannot directly mark an order as `DELIVERED`. The delivery partner requests an OTP, JanSEVA emails it to the beneficiary's registered email address, and the partner enters the OTP shared by the beneficiary. The server marks the order `DELIVERED` only after a successful OTP check.

Configure SMTP using environment variables before running the application:

```cmd
set JANSEVA_MAIL_ENABLED=true
set JANSEVA_MAIL_HOST=smtp.gmail.com
set JANSEVA_MAIL_PORT=587
set JANSEVA_MAIL_USERNAME=your-gmail@gmail.com
set JANSEVA_MAIL_PASSWORD=your-google-app-password
set JANSEVA_MAIL_FROM=your-gmail@gmail.com
```

Use a Google App Password rather than your normal Gmail password. Do not commit real SMTP credentials to source control. The current `application.properties` contains a preconfigured Gmail account and enables mail by default; on another machine either supply your own values through the environment variables above (including `JANSEVA_MAIL_HOST` and `JANSEVA_MAIL_PORT`) or set `JANSEVA_MAIL_ENABLED=false`. Delivery OTP requests will show an error until SMTP is enabled and configured.

OTP policy:
- Six-digit numeric OTP
- Five-minute expiry
- Five incorrect attempts maximum
- Sixty-second resend cooldown
- Five OTP requests per delivery in a rolling 24-hour window
- OTP is stored as a BCrypt hash, never as plain text

A failed delivery can be recorded with a reason. Its status becomes `DELIVERY_ATTEMPTED`; it is not treated as delivered.

## Run

```bash
mvn clean test
mvn spring-boot:run
```

The project uses `spring.jpa.hibernate.ddl-auto=validate`; run both migrations before starting an existing database. Do not switch to `create` or `create-drop` for an existing database.
