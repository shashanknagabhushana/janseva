# JanSEVA database setup

This project uses Spring Boot 2.7.18, Java 8, JSP and MySQL 5.x-compatible SQL.
The JPA configuration uses `spring.jpa.hibernate.ddl-auto=validate`; Hibernate
checks the schema but does not create missing tables or columns.

## Choose the correct script

### A. Fresh installation (empty database only)

1. Create/select the `janseva` database.
2. Run `database/janseva_schema.sql`.
3. Start the application.

Example:

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS janseva CHARACTER SET utf8 COLLATE utf8_general_ci;"
mysql -u root -p janseva < database/janseva_schema.sql
```

WARNING: `janseva_schema.sql` is a fresh-install script. It contains `DROP TABLE`
statements and will delete existing tables/data in the selected database.
Never run it on a database containing data unless you have a verified backup.

### B. Existing JanSEVA database (preserve existing data)

1. Back up the database first:

```bash
mysqldump -u root -p janseva > janseva_backup_before_delivery_otp.sql
```

2. Run the repeatable additive delivery/notification migration:

```bash
mysql -u root -p janseva < database/migration_email_delivery_confirmation.sql
```

This migration checks `information_schema` before adding delivery OTP columns,
so columns already added manually are skipped. It does not drop or replace
`delivery_requests` and does not delete delivery records. It also creates the
beneficiary notifications table if missing and aligns `read_status` to
`TINYINT(1)` for the Java `Byte` mapping.

3. Verify the active database and columns:

```sql
SELECT DATABASE();
SHOW CREATE TABLE delivery_requests;
SHOW CREATE TABLE beneficiary_notifications;
```

Make sure `SELECT DATABASE()` returns `janseva` and that this is the same
database named in `spring.datasource.url` (or `JANSEVA_DB_URL`).

## Delivery confirmation columns

`delivery_requests` must contain:

- `delivery_otp_hash VARCHAR(100)`
- `delivery_otp_expires_at DATETIME`
- `delivery_otp_sent_at DATETIME`
- `delivery_otp_attempts INT(11) NOT NULL DEFAULT 0`
- `delivery_otp_window_started_at DATETIME`
- `delivery_otp_request_count INT(11) NOT NULL DEFAULT 0`
- `delivery_attempt_reason VARCHAR(500)`
- `delivery_attempted_date DATETIME`

The existing `assigned_date`, `delivered_date`, and `status` columns remain
unchanged.

## Other legacy schema migrations

`database/migration_notes.sql` documents the one-time alignment of the older
Servlet/JDBC database with the Spring Data JPA model (legacy ENUM/DOUBLE types,
monthly collection key, indexes and character set). It is not an idempotent
script: inspect the current schema and back up before running it. Do not run it
if those changes have already been applied.

## MySQL driver and notification status

`application.properties` sets `tinyInt1isBit=false`. The notification entity
uses Java `Byte`: `0 = unread`, `1 = read`. The SQL column is `TINYINT(1)`.

## Email

Delivery OTP email requires SMTP configuration. Set `JANSEVA_MAIL_ENABLED=true`
and supply `JANSEVA_MAIL_USERNAME`, `JANSEVA_MAIL_PASSWORD` (Google App Password
for Gmail), and `JANSEVA_MAIL_FROM`. Do not commit real mail credentials.
