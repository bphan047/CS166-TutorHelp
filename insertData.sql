-- TutorHelp | Phase 1, Part D: Synthetic Sample Data
-- 40 total records across 10 tables; all people, emails, and activities are fictional.
-- Generated with ChatGPT for testing and demonstration (not real student records).
-- Run createTable.sql first on an empty database, then run this file once.
-- Assumes the table/column names and constraints in the Part C SQL

BEGIN;

-- 1 Admin
INSERT INTO ADMINS (adminID, aname, email, password_hash) VALUES
(1, 'Alex Morgan', 'alex.morgan@example.com', '$2a$10$cgqwuHflEczrxOEQ5gjDdunW05ZIOim/4N9/Sk1FE6CaWiMV.fzmC');

-- 3 Courses: CRN and college jointly identify a course
INSERT INTO COURSES (crn, college, courseID, cname) VALUES
(1001, 'UCR', 'CS166', 'Database Management Systems'),
(1002, 'UCR', 'CS141', 'Intermediate Data Structures'),
(1003, 'UCR', 'MATH009A', 'Calculus I');

-- 5 Students, including one banned student
INSERT INTO STUDENTS (studentID, sname, college, major, email, year, banned_by, ban_comment, password_hash) VALUES
(1, 'Jordan Lee', 'UCR', 'Computer Science', 'jordan.lee@example.com', 2, NULL, NULL, '$2a$10$cgqwuHflEczrxOEQ5gjDdunW05ZIOim/4N9/Sk1FE6CaWiMV.fzmC'),
(2, 'Maya Patel', 'UCR', 'Computer Science', 'maya.patel@example.com', 3, NULL, NULL, '$2a$10$cgqwuHflEczrxOEQ5gjDdunW05ZIOim/4N9/Sk1FE6CaWiMV.fzmC'),
(3, 'Evan Brooks', 'UCR', 'Mathematics', 'evan.brooks@example.com', 1, NULL, NULL, '$2a$10$cgqwuHflEczrxOEQ5gjDdunW05ZIOim/4N9/Sk1FE6CaWiMV.fzmC'),
(4, 'Sofia Nguyen', 'UCR', 'Computer Science', 'sofia.nguyen@example.com', 4, NULL, NULL, '$2a$10$cgqwuHflEczrxOEQ5gjDdunW05ZIOim/4N9/Sk1FE6CaWiMV.fzmC'),
(5, 'Noah Rivera', 'UCR', 'Statistics', 'noah.rivera@example.com', 2, 1, 'Repeated inappropriate messages', '$2a$10$cgqwuHflEczrxOEQ5gjDdunW05ZIOim/4N9/Sk1FE6CaWiMV.fzmC');

-- 5 Tutors, including one banned tutor
INSERT INTO TUTORS (tutorID, tname, college, email, expertise, availability, banned_by, ban_comment, password_hash) VALUES
(1, 'Taylor Chen', 'UCR', 'taylor.chen@example.com', 'CS166', 'Weekday evenings', NULL, NULL, '$2a$10$cgqwuHflEczrxOEQ5gjDdunW05ZIOim/4N9/Sk1FE6CaWiMV.fzmC'),
(2, 'Avery Kim', 'UCR', 'avery.kim@example.com', 'MATH009A', 'Monday and Wednesday afternoons', NULL, NULL, '$2a$10$cgqwuHflEczrxOEQ5gjDdunW05ZIOim/4N9/Sk1FE6CaWiMV.fzmC'),
(3, 'Casey Johnson', 'UCR', 'casey.johnson@example.com', 'CS141', 'Weekends', NULL, NULL, '$2a$10$cgqwuHflEczrxOEQ5gjDdunW05ZIOim/4N9/Sk1FE6CaWiMV.fzmC'),
(4, 'Riley Davis', 'UCR', 'riley.davis@example.com', 'CS166', 'Tuesday and Thursday mornings', NULL, NULL, '$2a$10$cgqwuHflEczrxOEQ5gjDdunW05ZIOim/4N9/Sk1FE6CaWiMV.fzmC'),
(5, 'Morgan Scott', 'UCR', 'morgan.scott@example.com', 'CS141', 'Friday afternoons', 1, 'Repeated no-shows', '$2a$10$cgqwuHflEczrxOEQ5gjDdunW05ZIOim/4N9/Sk1FE6CaWiMV.fzmC');

-- 5 Tutor-Course associations
INSERT INTO TUTOR_COURSES (tutorID, crn, college) VALUES
(1, 1001, 'UCR'),
(2, 1003, 'UCR'),
(3, 1002, 'UCR'),
(4, 1001, 'UCR'),
(5, 1002, 'UCR');

-- 5 Student-Course associations
INSERT INTO STUDENT_COURSES (studentID, crn, college) VALUES
(1, 1001, 'UCR'),
(2, 1001, 'UCR'),
(3, 1003, 'UCR'),
(4, 1002, 'UCR'),
(5, 1003, 'UCR');

-- 5 sessions, covering all allowed session statuses and both host types.
-- An Open student-hosted session has a NULL tutorID until someone is selected.
INSERT INTO SESSIONS
(sessionID, session_date, start_time, end_time, hourly_rate, status,
 course_name, location, studentID, tutorID, session_summary, session_host)
VALUES
(1, '2026-12-01', '14:00', '15:00', 25.00, 'Open',
 'Database Management Systems', 'UCR Library', 1, NULL, 'Help with SQL joins', 'Student'),
(2, '2026-12-02', '16:00', '17:00', 30.00, 'Scheduled',
 'Database Management Systems', 'Online', 2, 1, 'Practice SQL subqueries', 'Tutor'),
(3, '2026-11-16', '13:00', '14:00', 20.00, 'In Progress',
 'Calculus I', 'Study Room A', 3, 2, 'Review derivatives', 'Student'),
(4, '2026-11-10', '11:00', '12:00', 28.00, 'Completed',
 'Intermediate Data Structures', 'Online', 4, 3, 'Review hash tables', 'Tutor'),
(5, '2026-11-08', '09:00', '10:00', 24.00, 'Canceled',
 'Database Management Systems', 'UCR Library', 5, 4, 'Review database keys', 'Student');

-- 3 tutor applications: multiple tutors apply to the same open student post
INSERT INTO TUTOR_APPLY (tutorID, sessionID) VALUES
(1, 1),
(3, 1),
(5, 1);

-- 3 student applications: student applicants for tutor-hosted sessions
INSERT INTO STUDENT_APPLY (studentID, sessionID) VALUES
(2, 2),
(1, 2),
(4, 4);

-- 5 reviews: both author types, varied ratings, one soft-deleted review.
-- review_type = 'Student' means the student wrote the review about the tutor;
-- review_type = 'Tutor' means the tutor wrote the review about the student.
-- removed_by NULL = visible; removed_by = adminID = hidden.
INSERT INTO REVIEWS
(reviewID, rating, comment, review_date, studentID, tutorID, review_type, removed_by)
VALUES
(1, 5, 'Explained hash tables clearly', '2026-11-10', 4, 3, 'Student', NULL),
(2, 4, 'Arrived prepared and asked questions', '2026-11-10', 4, 3, 'Tutor', NULL),
(3, 1, 'Communication was difficult', '2026-11-07', 2, 1, 'Student', NULL),
(4, 3, 'Helpful practice problems', '2026-11-07', 3, 2, 'Student', NULL),
(5, 2, 'Inappropriate language in review', '2026-11-08', 5, 4, 'Student', 1);

COMMIT;

-- Quick validation queries (run after the inserts above):
-- SELECT COUNT(*) FROM ADMINS;           -- 1
-- SELECT COUNT(*) FROM STUDENTS;         -- 5
-- SELECT COUNT(*) FROM TUTORS;           -- 5
-- SELECT COUNT(*) FROM COURSES;          -- 3
-- SELECT COUNT(*) FROM TUTOR_COURSES;    -- 5
-- SELECT COUNT(*) FROM STUDENT_COURSES;  -- 5
-- SELECT COUNT(*) FROM SESSIONS;         -- 5
-- SELECT COUNT(*) FROM TUTOR_APPLY;      -- 3
-- SELECT COUNT(*) FROM STUDENT_APPLY;    -- 3
-- SELECT COUNT(*) FROM REVIEWS;          -- 5
-- SELECT sessionID, session_host, status, studentID, tutorID FROM SESSIONS ORDER BY sessionID;
-- SELECT * FROM REVIEWS WHERE removed_by IS NULL; -- visible reviews only


-- EXPECTED TO FAIL
-- Duplicate email
INSERT INTO ADMINS (adminID, aname, email) VALUES (2, 'Duplicate', 'alex.morgan@example.com');

-- Rating out of range (CHECK constraint)
INSERT INTO REVIEWS (reviewID, rating) VALUES (99, 6);

-- Foreign key violation (tutor 999 doesnt exist)
INSERT INTO TUTOR_APPLY (tutorID, sessionID) VALUES (999, 1);