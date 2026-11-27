# Apothecary Express — E-Pharmaceutical Supply Chain & Order Fulfillment Platform

**Apothecary Express** is a complete, production-grade distributed full-stack web application designed for high-concurrency pharmaceutical supply chain and prescription order fulfillment. 

The application guarantees **100% accurate inventory allocation** using direct atomic database updates (`UPDATE medicines SET stock_quantity = stock_quantity - ? WHERE id = ? AND stock_quantity >= ?`) to eliminate race conditions, overselling, and negative inventory during simultaneous customer orders.

---

## 1. Architecture Overview

Apothecary Express is engineered as an enterprise Microservices Architecture utilizing **Spring Cloud 2023** and **Spring Boot 3**, with dynamic service discovery, API routing, inter-service Feign calls, and role-based JWT security.

```mermaid
graph TD
    Client["React + Vite Frontend\n(Port 5173)"] -->|REST / JWT| Gateway["Spring Cloud API Gateway\n(Port 8080)"]

    Gateway -->|/api/users/**| UserService["User Service\n(Port 8081)"]
    Gateway -->|/api/medicines/**| MedService["Medicine Service\n(Port 8082)"]
    Gateway -->|/api/orders/**| OrderService["Order Service\n(Port 8083)"]

    Eureka["Eureka Discovery Server\n(Port 8761)"] --- Gateway
    Eureka --- UserService
    Eureka --- MedService
    Eureka --- OrderService

    OrderService -->|OpenFeign Inter-Service Calls\n(Check, Reduce & Restore Stock)| MedService

    UserService --> DBUser[(MySQL: apothecary_users)]
    MedService --> DBMed[(MySQL: apothecary_medicines)]
    OrderService --> DBOrder[(MySQL: apothecary_orders)]
```

---

## 2. Technology Stack

### Frontend
- **Framework**: React 18
- **Build Tool**: Vite
- **Routing**: React Router DOM (v6)
- **HTTP Client**: Axios with JWT request/response interceptor
- **Icons**: Lucide React
- **Design System**: Vanilla CSS with Healthcare/Pharmacy tokens, glassmorphic cards, responsive tables, and interactive order trackers.

### Backend Microservices
- **Language**: Java 17+ (JDK 17, 21, and 25 supported)
- **Framework**: Spring Boot 3.3.4
- **Discovery**: Netflix Eureka Server
- **Routing & Gateway**: Spring Cloud Gateway (Reactive WebFlux)
- **Inter-Service Communication**: Spring Cloud OpenFeign
- **Data & Persistence**: Spring Data JPA / Hibernate
- **Security**: Spring Security 6 + JJWT (0.11.5) with HMAC-SHA256 signature verification
- **Database**: MySQL 8.0 (with automatic schema creation and standalone H2 test profile)
- **Build Tool**: Apache Maven (Parent aggregator POM)

---

## 3. Concurrency & Consistency Approach

### The Challenge: Preventing Overselling Under High Concurrency
When multiple customers simultaneously attempt to purchase remaining limited stock (e.g. Initial Stock = 10; Customer A orders 7, Customer B orders 5):
- Monolithic applications with standard `find -> if(stock >= qty) -> save` cause race conditions, resulting in stock dropping to -2.

### The Solution: Atomic Conditional Database Execution
Apothecary Express executes an atomic conditional SQL operation:
```sql
UPDATE medicines
SET stock_quantity = stock_quantity - :quantity
WHERE id = :id AND stock_quantity >= :quantity
```
1. **Row-Level Lock & Verification**: The underlying database row lock evaluates `stock_quantity >= :quantity` atomically.
2. **Affected Rows Check**:
   - If `affected rows == 1`: Stock is safely reduced.
   - If `affected rows == 0`: Throws `InsufficientStockException` (HTTP 400).
3. **Compensating Rollback Transaction**: If an order contains multiple items (e.g., Item A succeeds, but Item B fails), the Order Service triggers a compensating REST call (`PATCH /api/medicines/{id}/restore-stock`) to restore Item A's allocated inventory before aborting the order.
4. **Order Cancellation**: When a customer or admin cancels an order before delivery, `restore-stock` is automatically invoked for each item.

---

## 4. Test Credentials & Demo Personas

The system automatically initializes default demo credentials on startup:

| Role | Email | Password | Permissions |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin@apothecary.com` | `Admin@123` | Full CRUD catalog, inventory adjustment, order status updating, user auditing. |
| **Customer** | `customer@apothecary.com` | `Customer@123` | Browse catalog, search medicines, cart, place orders, cancel own orders, view order tracker. |

> [!TIP]
> The frontend login page includes **One-Click Demo Credentials** buttons so you can sign in as either Admin or Customer instantly without manual typing.

---

## 5. Directory Structure

```text
apothecary-express/
├── pom.xml                                     # Root Maven Aggregator POM
├── docker-compose.yml                          # Container orchestration for all 5 services + frontend + MySQL
├── .env.example                                # Environment variable template
├── .gitignore
├── README.md                                   # Comprehensive documentation
│
├── database/
│   └── init.sql                                # Schema initialization script
│
├── postman/
│   └── Apothecary_Express.postman_collection.json # Complete API collection with auto-JWT saving
│
├── eureka-server/                              # Port: 8761
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/apothecary/eureka/
│
├── api-gateway/                                # Port: 8080 (Entry point)
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/apothecary/gateway/
│
├── user-service/                               # Port: 8081 (DB: apothecary_users)
│   ├── pom.xml
│   ├── Dockerfile
│   ├── src/main/java/com/apothecary/user/
│   └── src/test/java/com/apothecary/user/
│
├── medicine-service/                           # Port: 8082 (DB: apothecary_medicines)
│   ├── pom.xml
│   ├── Dockerfile
│   ├── src/main/java/com/apothecary/medicine/
│   └── src/test/java/com/apothecary/medicine/  # Includes ConcurrentStockReductionTest!
│
├── order-service/                              # Port: 8083 (DB: apothecary_orders)
│   ├── pom.xml
│   ├── Dockerfile
│   ├── src/main/java/com/apothecary/order/     # Includes OpenFeign MedicineServiceClient
│   └── src/test/java/com/apothecary/order/
│
└── frontend/                                   # Port: 5173 (React + Vite)
    ├── package.json
    ├── vite.config.js
    ├── Dockerfile
    ├── nginx.conf
    └── src/
        ├── api/axiosInstance.js
        ├── context/AuthContext.jsx, CartContext.jsx
        ├── components/Navbar.jsx, MedicineCard.jsx, OrderTimeline.jsx, AdminSidebar.jsx
        └── pages/ (Home, Login, Register, Medicines, Cart, Checkout, Orders, Admin Portal)
```

---

## 6. Startup Instructions

### Prerequisites
- **Java 17+** (`java -version`)
- **Node.js 18+** & **npm** (`node -v`)
- **Maven 3.8+** (`mvn -v`)
- **MySQL 8.0** running on `localhost:3306` (or Docker)

### Step 1: Database Setup
Connect to your MySQL server and run:
```sql
SOURCE database/init.sql;
```
Or execute:
```bash
mysql -u root -p < database/init.sql
```
This creates `apothecary_users`, `apothecary_medicines`, and `apothecary_orders`.

---

### Step 2: Backend Microservices Startup Order
Start the services in the following sequence:

1. **Eureka Server** (Port `8761`):
   ```bash
   cd eureka-server
   mvn spring-boot:run
   ```
   *Verify dashboard is online at:* `http://localhost:8761`

2. **User Service** (Port `8081`):
   ```bash
   cd user-service
   mvn spring-boot:run
   ```

3. **Medicine Service** (Port `8082`):
   ```bash
   cd medicine-service
   mvn spring-boot:run
   ```

4. **Order Service** (Port `8083`):
   ```bash
   cd order-service
   mvn spring-boot:run
   ```

5. **API Gateway** (Port `8080`):
   ```bash
   cd api-gateway
   mvn spring-boot:run
   ```

> [!NOTE]
> Check `http://localhost:8761` to confirm that `API-GATEWAY`, `USER-SERVICE`, `MEDICINE-SERVICE`, and `ORDER-SERVICE` are registered as **UP**.

---

### Step 3: Frontend Startup
In a separate terminal:
```bash
cd frontend
npm install
npm run dev
```
Open your browser at `http://localhost:5173`.

---

## 7. Running Backend Tests & Concurrency Verification

Execute all unit and concurrency integration tests across modules:
```bash
mvn test
```

### Concurrency Stress Test
Run the dedicated multi-threaded race condition test in `medicine-service`:
```bash
mvn -pl medicine-service test -Dtest=ConcurrentStockReductionTest
```
This test:
- Configures Paracetamol with initial stock = 10.
- Fires simultaneous threads for Order A (7 units) and Order B (5 units).
- Asserts that exactly one order succeeds and one is rejected.
- Asserts that remaining inventory never falls below 0.

---

## 8. REST API Reference (via API Gateway `http://localhost:8080`)

### Authentication & Users (`/api/users/**`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/users/register` | Public | Register new customer account |
| `POST` | `/api/users/login` | Public | Authenticate user & generate JWT |
| `GET` | `/api/users/profile` | Authenticated | Get current authenticated user profile |
| `GET` | `/api/users/{id}` | Authenticated | Get user profile by ID |
| `GET` | `/api/users` | Admin | Get all registered accounts |

### Medicines & Inventory (`/api/medicines/**`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/medicines` | Public | List all medicines (optional `?category=`) |
| `GET` | `/api/medicines/{id}` | Public | Get medicine details by ID |
| `GET` | `/api/medicines/search` | Public | Search medicines by name (`?name=...`) |
| `POST` | `/api/medicines` | Admin | Add new medicine formulation |
| `PUT` | `/api/medicines/{id}` | Admin | Update medicine formulation |
| `DELETE` | `/api/medicines/{id}` | Admin | Delete formulation |
| `PATCH` | `/api/medicines/{id}/stock` | Admin | Manually update stock quantity |
| `PATCH` | `/api/medicines/{id}/reduce-stock` | Internal / Order | Atomic stock reduction (`{"quantity": n}`) |
| `PATCH` | `/api/medicines/{id}/restore-stock`| Internal / Order | Compensating stock restoration |
| `GET` | `/api/medicines/low-stock` | Admin | Filter depleted medicines (`?threshold=15`) |

### Orders & Fulfillment (`/api/orders/**`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/orders` | Customer | Place order (validates stock, deducts inventory, creates items) |
| `GET` | `/api/orders/my-orders` | Customer | Get order history for current customer |
| `GET` | `/api/orders/{id}` | Customer / Admin | Get detailed order status and line items |
| `PATCH` | `/api/orders/{id}/cancel` | Customer / Admin | Cancel order & restore inventory |
| `GET` | `/api/orders/admin/all` | Admin | List all orders across platform |
| `PATCH` | `/api/orders/{id}/status` | Admin | Update fulfillment status (`PROCESSING`, `SHIPPED`, `DELIVERED`) |
| `GET` | `/api/orders/admin/metrics` | Admin | Get order counts, status breakdown, and gross revenue |

---

## 9. Docker Deployment

To spin up all services, MySQL, Eureka, and the React frontend in containers:
```bash
docker-compose up --build -d
```
All containers will start, run database migrations, and expose:
- Frontend: `http://localhost:5173`
- API Gateway: `http://localhost:8080`
- Eureka Server: `http://localhost:8761`
