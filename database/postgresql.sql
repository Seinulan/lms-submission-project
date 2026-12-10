DROP TABLE IF EXISTS submissions;

CREATE TABLE submissions (
    id               SERIAL PRIMARY KEY,
    student_name     VARCHAR(100) NOT NULL,
    assignment_title VARCHAR(150) NOT NULL,
    content          TEXT         NOT NULL,
    submitted_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status           VARCHAR(20)  NOT NULL DEFAULT 'SUBMITTED',
    grade            INTEGER,
    CONSTRAINT submissions_status_check CHECK (status IN ('SUBMITTED', 'GRADED')),
    CONSTRAINT submissions_grade_check  CHECK (grade IS NULL OR grade BETWEEN 0 AND 100),
    CONSTRAINT submissions_graded_check CHECK ((status = 'GRADED') = (grade IS NOT NULL))
);

INSERT INTO submissions (student_name, assignment_title, content, submitted_at, status, grade) VALUES
    ('Alan Usseinov', 'Assignment 1: Java Basics', 'https://github.com/alan/java-basics', '2026-11-10 14:30:00', 'GRADED', 92),
    ('Dana Serikova', 'Assignment 1: Java Basics', 'Solutions to tasks 1-5 are in the attached file.', '2026-11-11 09:15:00', 'SUBMITTED', NULL),
    ('Timur Akhmetov', 'Assignment 2: Web Service', 'https://github.com/timur/web-service', '2026-11-28 22:05:00', 'SUBMITTED', NULL);

SELECT * FROM submissions ORDER BY id;
