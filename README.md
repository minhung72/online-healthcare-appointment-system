# Online Healthcare Appointment System

A multi-role medical appointment booking platform built with **Java 21**, **Spring Boot**, **Spring Security**, **Spring Data JPA**, **MySQL**, and **Thymeleaf**. Designed with dedicated portals for **Patients**, **Doctors**, and **Administrators**, featuring role-based access control (RBAC), BCrypt password encryption, CSRF protection, and asynchronous Specialty-to-Doctor selection via Fetch API.

---

## ✨ Key Features

### 👤 Patient Portal
- Account registration & secure login with **BCrypt** password hashing.
- **Online Appointment Booking** (`/booking`):
  - Dynamic cascading dropdown (**Specialty → Doctor**) powered by JavaScript Fetch API (`GET /api/doctors?facultyId=...`) without full page reloads.
  - Client-side and server-side validation preventing past-date bookings.
- **My Appointments** (`/my-appointments`): View personal booking history ordered by date and time.
- **Account Profile** (`/account`): Manage account details and view booking confirmations.

### 🩺 Doctor Portal
- **Daily & Date-Range Schedule** (`/doctor/appointments`): View assigned patient appointments and filter schedules by custom start/end dates with server-side range validation.

### 🛡️ Admin Portal
- **Hospital-wide Appointment Coordination** (`/admin/appointments`): Filter all appointments by medical specialty (`facultyId`) and date range.
- **Doctor Management** (`/admin/accounts`, `/admin/doctors/...`): Full CRUD for doctors with email uniqueness validation, specialty assignment, and safe deletion checks (blocks deleting doctors with active appointments).
- **Specialty (Faculty) Management** (`/admin/faculties/...`): Full CRUD for hospital departments with duplicate-name checks and referential integrity protection.
- **Patient Records & History** (`/admin/patients`, `/admin/patients/{id}/appointments`): Inspect patient lists and individual medical booking histories.

### 🔒 Security Highlights
- **Spring Security** `SecurityFilterChain` enforcing strict route-level RBAC (`ROLE_Admin`, `ROLE_Doctor`, `ROLE_Patient`).
- Built-in **CSRF token protection** across state-changing forms.
- **BCrypt** password hashing (`BCryptPasswordEncoder`) via `DaoAuthenticationProvider` and custom `UserDetailsService`.

---

## 🛠️ Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java 21, Spring Boot, Spring Web MVC, Spring Security, Spring Data JPA (Hibernate), Bean Validation |
| **Database** | MySQL 8+ |
| **Frontend** | Thymeleaf (`thymeleaf-extras-springsecurity6`), HTML5, CSS3, JavaScript (Fetch API) |
| **Build Tool** | Apache Maven (`mvnw`) |

---

## 🗄️ Database Schema (ERD)

```mermaid
erDiagram
    Role ||--o{ Account : "has"
    Faculty ||--o{ Account : "assigned to (Doctor)"
    Account ||--o{ Appointment : "books (Patient)"
    Account ||--o{ Appointment : "handles (Doctor)"

    Role {
        int id PK
        varchar name "Admin | Doctor | Patient"
    }

    Faculty {
        int id PK
        varchar name
    }

    Account {
        int id PK
        varchar email UK
        varchar Password
        varchar FullName
        date dob
        int RoleId FK
        int FacultyId FK
    }

    Appointment {
        int id PK
        int PatientId FK
        int DoctorId FK
        date Date
        time Time
        text Content
    }
```

---

## 🔗 Key Routes & API Endpoints

| Method | Endpoint | Access Role | Description |
| :--- | :--- | :---: | :--- |
| `GET` | `/`, `/login`, `/register` | Public | Landing page, authentication, and patient registration |
| `GET` | `/api/doctors?facultyId={id}` | Authenticated | REST endpoint returning doctors in a specialty (JSON) |
| `GET` / `POST` | `/booking` | `Patient` | Display booking form & submit a new appointment |
| `GET` | `/my-appointments` | `Patient` | View logged-in patient's appointment history |
| `GET` | `/doctor/appointments` | `Doctor` | View & filter doctor's appointments by date range |
| `GET` | `/admin/appointments` | `Admin` | View & filter all hospital appointments |
| `GET` / `POST` | `/admin/doctors/create`, `/edit/{id}`, `/delete/{id}` | `Admin` | Create, update, and safely delete doctor accounts |
| `GET` / `POST` | `/admin/faculties`, `/create`, `/edit/{id}`, `/delete/{id}` | `Admin` | Manage medical specialties (faculties) |
| `GET` | `/admin/patients`, `/admin/patients/{id}/appointments` | `Admin` | View patients and filter individual booking histories |

---

## 📂 Project Structure

```text
DatLichKhamBenh/
├── src/main/java/com/example/datlichkhambenh/
│   ├── config/          # SecurityConfig & CustomUserDetailsService
│   ├── controllers/     # MVC Controllers + DoctorApiController (REST)
│   ├── entities/        # JPA Entities (Account, Appointment, Faculty, Role)
│   ├── repositories/    # Spring Data JPA Repositories
│   └── DatLichKhamBenhApplication.java
├── src/main/resources/
│   ├── static/css/      # Custom stylesheets
│   ├── templates/       # 18 Thymeleaf views (Patient, Doctor, Admin portals)
│   └── application.properties
└── pom.xml
```

---

## 🚀 Getting Started

### Prerequisites
- **JDK 21**
- **MySQL 8.0+**
- **Maven 3.9+** (or use the included `./mvnw` wrapper)

### 1. Create the Database
Create a MySQL database named `datlichkhambenh` and initialize the tables (or temporarily set `spring.jpa.hibernate.ddl-auto=update` on first run), then seed the 3 default roles:

```sql
CREATE DATABASE IF NOT EXISTS datlichkhambenh CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE datlichkhambenh;

INSERT INTO Role (name) VALUES ('Admin'), ('Doctor'), ('Patient');
```

### 2. Configure Database Credentials
Credentials are read from environment variables with safe defaults in `src/main/resources/application.properties`:

```powershell
# Windows PowerShell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
```

*(Alternatively, copy `application.properties` settings into a git-ignored `application-local.properties` and run with `--spring.profiles.active=local`.)*

### 3. Run the Application

```powershell
./mvnw spring-boot:run
```

Open your browser at **`http://localhost:8083`**.

---

## 👨‍💻 Author

**Minh Hung Nguyen** — Fresher Java Backend Developer  
- GitHub: [@minhung72](https://github.com/minhung72)  
- Email: [mhung3895@gmail.com](mailto:mhung3895@gmail.com)
