# JanSEVA Ration — setup and portability guide

Spring Boot 2.7.18 / Java 8 / JSP / MySQL application.
The code compiles and all automated tests pass (`mvn clean test`: 47 tests, 0 failures).
If it starts on one PC and not on another, the cause is almost always **local configuration**, not the Java code. Work through this file in order on the new PC.

---

## 1. Prerequisites on the new PC

| Requirement | Notes |
| --- | --- |
| JDK 8–17 | The POM targets Java 8. JDK 8, 11 and 17 are known to work. |
| Maven 3.x | Verify with `mvn -version`. |
| MySQL 5.x or 8.x | MySQL must be **running** before the application starts. |
| Network access | Port `8086` free on the new PC; SMTP port `587` open only if email is enabled. |

---

## 2. Database setup (most common cause of failure)

`spring.jpa.hibernate.ddl-auto=validate` means the app **never creates** tables. It only checks that the database already matches the entities and stops immediately if something is missing.

### Fresh, empty database

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS janseva CHARACTER SET utf8 COLLATE utf8_general_ci;"
mysql -u root -p janseva < database/janseva_schema.sql
```

`janseva_schema.sql` starts with `DROP TABLE` statements — only run it on an empty database.

### Existing JanSEVA database (keep the data)

Back up first, then run these once:

```bash
mysqldump -u root -p janseva > janseva_backup.sql
mysql -u root -p janseva < database/migration_add_beneficiary_notifications.sql
mysql -u root -p janseva < database/migration_email_delivery_confirmation.sql
mysql -u root -p janseva < database/migration_add_stock_allocations.sql
```

`migration_add_stock_allocations.sql` is required: the `StockAllocation` entity maps to `stock_allocations`, and older copies of the schema did not create that table. Without it startup fails with `Schema-validation: missing table [stock_allocations]`.

Confirm you prepared the **same database** the app connects to:

```sql
SELECT DATABASE();
SHOW TABLES LIKE 'stock_allocations';
SHOW COLUMNS FROM delivery_requests;
```

---

## 3. Configuration

Defaults live in `src/main/resources/application.properties`. Every machine-specific value can be overridden with an environment variable — prefer this over editing the file.

| Variable | Default | Purpose |
| --- | --- | --- |
| `JANSEVA_DB_URL` | `jdbc:mysql://127.0.0.1:3306/janseva?...&tinyInt1isBit=false` | JDBC URL. Keep `tinyInt1isBit=false`. |
| `JANSEVA_DB_USERNAME` | `root` | MySQL user. |
| `JANSEVA_DB_PASSWORD` | `root` | MySQL password. Change this on any PC whose MySQL password is not `root`. |
| `SERVER_PORT` | `8086` | HTTP port. |
| `JANSEVA_UPLOAD_DIR` | `uploads` (relative to launch folder) | Where Aadhaar/e-KYC files are stored. Use an absolute path for reliability. |
| `JANSEVA_ADMIN_EMAIL` / `JANSEVA_ADMIN_PASSWORD` | `admin@janseva.local` / `Admin@123` | Administrator login. |
| `JANSEVA_MAIL_ENABLED` | `true` | Set `false` if SMTP is unavailable. |
| `JANSEVA_MAIL_HOST` / `JANSEVA_MAIL_PORT` | `smtp.gmail.com` / `587` | SMTP server. |
| `JANSEVA_MAIL_USERNAME` / `JANSEVA_MAIL_PASSWORD` / `JANSEVA_MAIL_FROM` | preconfigured Gmail account | Supply your own App Password on other machines. |

Windows CMD example (run in the same terminal you use to start the app):

```cmd
set JANSEVA_DB_USERNAME=root
set JANSEVA_DB_PASSWORD=your_mysql_password
set JANSEVA_DB_URL=jdbc:mysql://127.0.0.1:3306/janseva?useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=Asia/Kolkata&tinyInt1isBit=false
set JANSEVA_UPLOAD_DIR=C:\janseva-data\uploads
set JANSEVA_MAIL_ENABLED=false
```

PowerShell uses `$env:NAME = "value"` instead of `set`.

> Security note: `application.properties` currently contains a real Gmail App Password. Remove it from source control and pass `JANSEVA_MAIL_PASSWORD` as an environment variable on every machine.

---

## 4. Run

```bash
mvn clean test
mvn spring-boot:run
```

Then open <http://localhost:8086/>.

Packaging note: the POM uses `war` packaging with `spring-boot-starter-tomcat` marked `provided`.
- `mvn spring-boot:run` works everywhere (recommended for local development).
- `java -jar target/janseva.war` does **not** work because embedded Tomcat is excluded from the archive.
- For a standalone JAR, change `<packaging>war</packaging>` to `jar` and remove `spring-boot-starter-tomcat`'s `provided` scope; rebuild with `mvn clean package`.
- To deploy as a WAR, use an external Tomcat 9 servlet container.

---

## 5. Troubleshooting by error message

| Error in console | Fix |
| --- | --- |
| `Communications link failure` / `Connection refused: connect` | MySQL is not running, or the URL/port is wrong. Start MySQL and check `JANSEVA_DB_URL`. |
| `Access denied for user 'root'@'localhost'` | Set `JANSEVA_DB_USERNAME` / `JANSEVA_DB_PASSWORD` to the new PC's MySQL credentials. |
| `Unknown database 'janseva'` | Create the database and run `database/janseva_schema.sql`. |
| `Schema-validation: missing table [stock_allocations]` | Run `database/migration_add_stock_allocations.sql` (included in the fresh schema). |
| `Schema-validation: missing table [beneficiary_notifications]` or missing delivery OTP columns | Run both notification/delivery migrations from section 2. |
| `Schema-validation: missing column [...]` | The new PC has an older schema; run the additive migrations or compare with `janseva_schema.sql`. |
| `Web application resources not found` / JSP 404 | Run from the project root with `mvn spring-boot:run`; verify `src/main/webapp/WEB-INF/views` is present. |
| `Port 8086 is already in use` | Set `SERVER_PORT` to a free port (for example `8080`). |
| `PKIX path building failed` / SMTP timeout / `Couldn't connect to host` | network/antivirus/proxy problem or wrong SMTP credentials; set the `JANSEVA_MAIL_*` variables or `JANSEVA_MAIL_ENABLED=false`. |
| Upload fails with access denied | Point `JANSEVA_UPLOAD_DIR` at a writable absolute folder. |
| `UnsupportedClassVersionError` | Install a newer JDK (8–17) — the class files were compiled for Java 8. |

---

## 6. Application structure

- `src/main/java/com/janseva/config` — externalised configuration properties.
- `src/main/java/com/janseva/entity` — 16 JPA entities validated against MySQL at startup.
- `src/main/java/com/janseva/repository` — Spring Data repositories.
- `src/main/java/com/janseva/service` — business logic (ration, delivery OTP, notifications, etc.).
- `src/main/java/com/janseva/web` — MVC controllers and access-control interceptor.
- `src/main/resources/application.properties` — runtime configuration.
- `src/main/webapp` — JSP views and static resources.
- `database/` — fresh schema and additive migrations.
- `documentation/` — feature notes, setup guide, test report.

Default roles: `ADMIN` (credentials from `app.admin.*`), `BENEFICIARY`, `FPS`, `DELIVERY`.
New user registrations stay `PENDING` until an administrator approves them.
Delivery completion requires an email OTP sent to the beneficiary.
