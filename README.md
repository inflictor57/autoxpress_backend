# AutoXpress Uganda Limited: Java backend

Spring Boot 3.5 + MySQL. Data access uses **Spring Data JPA (Hibernate)**: entities, repositories and JPQL. The database itself is still created by `database/autoxpress.sql` (Hibernate never changes the tables).

## 1. Create the database
Open `database/autoxpress.sql` in MySQL Workbench and run the whole script (lightning-bolt icon).

## 2. Set your MySQL password
Edit `src/main/resources/application.properties` and change `YOUR_MYSQL_PASSWORD`.

## 3. Run it (Java 21 is required, NOT Java 27)
```
sudo apt install maven                       # once
cd autoxpress-java-backend
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
mvn -v                                       # must show "Java version: 21..."
mvn spring-boot:run
```
The first run downloads libraries (needs internet, a few minutes).
When you see `Started AutoXpressApplication`, the API is live at http://localhost:8080.
Then start the frontend (see the frontend README) and log in: `admin / admin123` or `cashier / cashier123`.
You can also call every endpoint straight from Bruno, no login needed: `http://localhost:8080/api/...`

## How the code is organised (`src/main/java/com/autoxpress`)
| Where | What it does |
|---|---|
| `Product.java`, `Customer.java`, `Sale.java` ... | One controller per screen. Receives the browser's request, uses repositories, returns JSON (records with snake_case keys). |
| `entity/` | One class per table (`ProductEntity` = table `product`, ...). `SaleBalanceView` and `ProductStockView` map the two read-only database views. |
| `repository/` | One interface per entity. Spring writes the SQL from method names (`findByUsername`) or from the JPQL in `@Query`. |
| `SaleService`, `PaymentService` | Save a whole sale / a payment in ONE transaction (`@Transactional`). Rows are locked with `PESSIMISTIC_WRITE` (`SELECT ... FOR UPDATE`). |
| `AuthService` | Login with plain-text password comparison, in-memory tokens. |
| `ApiExceptionHandler` | Turns errors into `{"error": "message"}` for the frontend. |

## API
| Method and path | Used by |
|---|---|
| POST `/api/auth/login`, `/api/auth/logout` | Login |
| GET `/api/dashboard` | Dashboard |
| GET/POST `/api/products`, PUT/DELETE `/api/products/{id}`, GET `/api/categories` | Products |
| GET/POST `/api/suppliers`, PUT/DELETE `/api/suppliers/{id}` | Suppliers |
| GET/POST `/api/batches`, GET `/api/batches/available` | Stock Batches, New Sale |
| GET/POST `/api/customers`, PUT/DELETE `/api/customers/{id}` | Customers |
| POST `/api/sales`, GET `/api/sales` (filters), GET `/api/sales/{id}` | New Sale, Sales History, receipt |
| GET `/api/deferred`, GET `/api/sales/{id}/payments`, POST `/api/payments` | Deferred Payments |
| GET/POST `/api/clinic-jobs`, PUT/DELETE `/api/clinic-jobs/{id}`, GET/POST `/api/services` | Tire Clinic |
| GET `/api/reports` | Reports |

## Testing mode (read this)
- **No CORS.** The backend sends no CORS headers, so a browser page on another port (5500) cannot call it directly. The frontend therefore calls `/api/...` on its own origin and a proxy forwards to port 8080 (see the frontend README). Bruno / curl are not affected.
- **No login required.** Every `/api/**` endpoint is open, including admin-only ones (reports, deletes, changes to products, suppliers, batches, services). `/api/auth/login` still exists and checks the username and password.
- **Passwords are plain text.** The `users` table column is now `password` (was `password_hash`) and login compares the text as typed. Re-run `database/autoxpress.sql` to recreate the table.
- `POST /api/sales` accepts an optional `"user_id"` (who served the sale). If left out, the first user in the `users` table is used.
- Selling prices come from the database, never from the browser.
- `spring.jpa.hibernate.ddl-auto=none`: keep creating the database with `database/autoxpress.sql`. Set `spring.jpa.show-sql=true` in `application.properties` to see the SQL Hibernate runs.
