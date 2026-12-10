# Submission in an LMS - Creative Exam

Information and Communication Technologies, creative exam project (topic 34).
Student: Alan Usseinov.

The project manages **submissions** in a learning management system (LMS): a student submits work
for an assignment, the work can be edited while it is not graded, the instructor grades it (0-100),
and a submission can be deleted.

It has two parts:

| Part | Technology | What it does |
|------|------------|--------------|
| `java-app/` | Java 17, Maven, JDBC, MongoDB Java driver | Console application with the Repository pattern. The same business logic works with **PostgreSQL** or **MongoDB**. |
| `web-app/` | Node.js, Express, PostgreSQL, HTML/CSS/JavaScript | REST API and a web page for CRUD operations on submissions stored in PostgreSQL. |

Both parts use the same PostgreSQL table, so a submission created in the Java application is also
visible in the web application.

## Data model

Every submission has an `id` and six attributes:

| PostgreSQL column | MongoDB field | Type | Rule |
|-------------------|---------------|------|------|
| `id` | `id` | integer | generated (SERIAL / `counters` collection) |
| `student_name` | `studentName` | text | required, max 100 characters |
| `assignment_title` | `assignmentTitle` | text | required, max 150 characters |
| `content` | `content` | text | required (answer text or a link) |
| `submitted_at` | `submittedAt` | timestamp / date | set when the work is submitted |
| `status` | `status` | text | `SUBMITTED` or `GRADED` |
| `grade` | `grade` | integer or null | 0-100, set only when graded |

Business rules: a graded submission cannot be edited (only re-graded), and grading sets the status to `GRADED`.

## Project structure

```
lms-submission-project/
├── database/
│   ├── postgresql.sql            table "submissions" with constraints and sample data
│   └── mongodb.js                collection "submissions" with a validator, index, counter and sample data
├── java-app/
│   ├── pom.xml                   Maven: PostgreSQL JDBC driver, MongoDB driver
│   ├── database.properties.example
│   └── src/main/java/cc/ku/ict/lms/
│       ├── Main.java                         entry point: choose a database, start the menu
│       ├── model/Submission.java             entity (encapsulation)
│       ├── model/SubmissionStatus.java
│       ├── repository/ISubmissionRepository.java          the interface (abstraction)
│       ├── repository/SubmissionPostgresqlImplementation.java
│       ├── repository/SubmissionMongodbImplementation.java
│       ├── repository/RepositoryFactory.java              creates the chosen implementation
│       ├── repository/DatabaseType.java, RepositoryException.java
│       ├── service/SubmissionService.java    business logic, depends only on the interface
│       ├── service/ValidationException.java, NotFoundException.java
│       ├── ui/ConsoleMenu.java               console user interface
│       └── config/DatabaseConfig.java        reads database.properties
└── web-app/
    ├── package.json
    ├── .env.example
    ├── src/
    │   ├── server.js                         Express app, error handling
    │   ├── config.js, errors.js, validation.js
    │   ├── routes/submissions.js             REST endpoints (HTTP layer)
    │   └── repositories/postgresql/          SQL (data access layer)
    ├── public/                               index.html, style.css, app.js (fetch API)
    └── tests/
        ├── api-tests.http                          25 requests, 44 tests (IntelliJ HTTP Client)
        └── lms-submissions.postman_collection.json the same tests for Postman
```

## 1. Databases

**PostgreSQL** (pgAdmin):
1. Create the database: `CREATE DATABASE lms;`
2. Select the `lms` database, open **Tools -> Query Tool**, open `database/postgresql.sql` and run it (F5).

**MongoDB** (MongoDB Compass):
1. Connect to `mongodb://localhost:27017`.
2. Open the **MONGOSH** panel at the bottom, paste the content of `database/mongodb.js` and press Enter.
   It creates the `lms` database, the `submissions` collection and three sample documents.

## 2. Java application

Requirements: JDK 17 or newer, IntelliJ IDEA (Community is enough).

1. Open the `java-app` folder in IntelliJ IDEA. Maven downloads the drivers automatically.
2. Copy `database.properties.example` to `database.properties` and write your PostgreSQL password into it.
3. Run `cc.ku.ict.lms.Main`.
4. Choose the database (`1` PostgreSQL or `2` MongoDB) and use the menu:
   list, find by id, submit, edit, grade, delete. Option `7` switches to the other database
   without restarting the program.

The database can also be passed as a program argument: `postgresql` or `mongodb`.

## 3. Web application

Requirements: Node.js 20.12 or newer.

```
cd web-app
copy .env.example .env      (then write your PostgreSQL password into .env)
npm install
npm start
```

Open http://localhost:3000.

### REST API

| Method | URL | Description | Success | Errors |
|--------|-----|-------------|---------|--------|
| GET | `/api/submissions` | all submissions (`?status=SUBMITTED` or `GRADED` to filter) | 200 | 400 |
| GET | `/api/submissions/:id` | one submission | 200 | 404 |
| POST | `/api/submissions` | submit work: `student_name`, `assignment_title`, `content` | 201 | 400 |
| PUT | `/api/submissions/:id` | replace `student_name`, `assignment_title`, `content` | 200 | 400, 404, 409 |
| PATCH | `/api/submissions/:id` | change some fields and/or set `grade` (0-100) | 200 | 400, 404, 409 |
| DELETE | `/api/submissions/:id` | delete | 204 | 404 |

409 Conflict is returned when the details of a graded submission are changed.

### API tests

The server must be running. The tests can be run many times: they delete what they create.

- **IntelliJ IDEA (Ultimate):** open `web-app/tests/api-tests.http` and click **Run All Requests in File**.
- **Postman:** **Import** `web-app/tests/lms-submissions.postman_collection.json`, then **Run collection**.
