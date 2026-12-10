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
