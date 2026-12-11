# Student Training and Tracking System

A Spring Boot + PostgreSQL backend and React frontend for a training institute. The application supports Admin and Student roles, student records, batches, enrollments, attendance, payment validity, and batch QR attendance.

## Project structure

- `src/main/java`: Spring Boot backend
- `src/main/resources/application.properties`: database and server configuration
- `frontend`: React + Vite frontend

## Requirements

- Java 17 or newer
- PostgreSQL
- Maven 3.9+ (or run through IntelliJ's Maven support)
- Node.js 18+ and npm

## 1. Create the PostgreSQL database

Create a database named `employee_db` in PostgreSQL/pgAdmin. The default local connection in `application.properties` is:

- URL: `jdbc:postgresql://localhost:5432/employee_db`
- Username: `postgres`
- Password: `123`

Change these values to match your own PostgreSQL installation. Environment variables can override them:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `SERVER_PORT` (default `8081`)

Hibernate uses `ddl-auto=update`, so it creates/updates tables when the application starts. Back up any existing database before running schema changes.

## 2. Run the backend

Open the `jspiders` folder in IntelliJ as a Maven project and run `JspidersApplication.java`, or run:

```bash
./mvnw spring-boot:run
```

On Windows:

```bat
mvnw.cmd spring-boot:run
```

The API runs at `http://localhost:8081`.

### Initial Admin account

On first startup, the application creates an Admin account if the configured email does not already exist:

- Email: `admin@gmail.com`
- Password: `Admin@123`
- Role: `ADMIN`

Override the initial values with `ADMIN_EMAIL` and `ADMIN_PASSWORD`. If an Admin row already exists, the initializer will not reset its password. These are development credentials: change them before deployment and use HTTPS in production.

Authentication currently uses HTTP Basic for local learning/testing. The React app keeps the credentials in memory only for the active page session; refreshing the page requires signing in again.

## 3. Run the React frontend

Open a terminal in the `frontend` folder:

```bash
npm install
npm run dev
```

Open `http://localhost:5173`.

The frontend expects the backend at `http://localhost:8081`. To change it, copy `.env.example` to `.env` and set `VITE_API_URL`.

## 4. Typical setup flow

1. Sign in as Admin.
2. Open **Students** and create a student. Use a unique email address.
3. In **Students → Create student login**, choose that student and set a temporary password of at least 8 characters.
4. Open **Batches** and create a batch.
5. Open **Enrollments** and enroll the student in the batch.
6. In **Students**, record payment for that student. This sets `paymentStatus=Paid`, records today's payment date, and sets expiry one year from today.
7. The student signs in using their student email and the password created by Admin.
8. Admin opens **Batches** and displays the QR code for the relevant batch. The student opens **Scan attendance** and scans it. The backend checks the logged-in student's enrollment and active membership before recording Present.

## API overview

All Admin endpoints require Basic Auth with an `ADMIN` user. Student self-service endpoints require Basic Auth with a `STUDENT` user.

| Method | Endpoint | Role | Purpose |
|---|---|---|---|
| POST | `/students` | Admin | Create student |
| GET | `/students` | Admin | List students |
| GET | `/students/{id}` | Admin | Get student |
| PUT | `/students/{id}` | Admin | Update student |
| DELETE | `/students/{id}` | Admin | Delete student |
| POST | `/batches` | Admin | Create batch |
| GET | `/batches` | Admin | List batches |
| POST | `/enrollments/{studentId}/{batchId}` | Admin | Enroll student |
| GET | `/enrollments` | Admin | List enrollments |
| GET | `/enrollments/{id}` | Admin | Get enrollment |
| POST | `/attendance/{enrollmentId}/{Present\|Absent}` | Admin | Manually record attendance |
| GET | `/attendance` | Admin | List attendance |
| GET | `/attendance/student/{studentId}` | Admin | Attendance by student |
| GET | `/attendance/batch/{batchId}` | Admin | Attendance by batch |
| POST | `/payments/{studentId}` | Admin | Record payment and renew one-year validity |
| POST | `/users/student/{studentId}` | Admin | Create student login; JSON body: `{"password":"Temporary@123"}` |
| GET | `/api/student/me/profile` | Student | Own profile |
| GET | `/api/student/me/batches` | Student | Own batch enrollments |
| GET | `/api/student/me/attendance` | Student | Own attendance |
| GET | `/api/student/me/validity` | Student | Own membership validity |
| POST | `/api/student/me/attendance/scan/{batchId}` | Student | Record own Present attendance after QR scan |

## Attendance and QR notes

- A student can have one attendance record per enrollment per calendar date. The service checks for duplicates and the database has a matching unique constraint.
- A QR contains a batch identifier. The logged-in student is identified from their authenticated account; the frontend does not accept a student ID from the scan request.
- The scan endpoint checks that the account is linked to a student, the student is enrolled in that batch, the enrollment is active, and membership is paid and unexpired.
- Camera scanning requires a supported browser and a secure context (localhost is allowed; deployed sites should use HTTPS).
- This is a basic classroom QR workflow, not a rotating/time-limited anti-sharing QR token. For production, add short-lived signed QR tokens and server-side rate limiting.

## Current scope and limitations

- Payment is recorded manually by Admin. No payment gateway is integrated.
- HTTP Basic is used for local development. A production deployment should use HTTPS and a token/session strategy such as JWT with appropriate refresh/logout handling.
- The frontend is a functional starter dashboard, not a production-designed system. Add stronger validation, audit logging, pagination, password reset, and deployment configuration before real institute use.
- Do not expose the database or demo credentials publicly.
