-- The 6 queries here are for the indexing analysis, and can be found in the admin menu as well. I used Riley Patel for the input names in query 2 and 3.

-- Query 1: List all tutors who currently have no sessions scheduled and have an average of 4 stars rating
-- EXPLAIN ANALYZE
SELECT T.tutorID, T.tname, T.expertise, T.availability, ROUND(AVG(R.rating), 2) AS avg_rating
FROM TUTORS T, REVIEWS R
WHERE T.tutorID = R.tutorID AND R.review_type = 'Student'
AND R.removed_by IS NULL AND T.banned_by IS NULL
AND NOT EXISTS (SELECT 1 FROM SESSIONS S
                WHERE S.tutorID = T.tutorID AND S.status = 'Scheduled')
GROUP BY T.tutorID, T.tname, T.expertise, T.availability
HAVING AVG(R.rating) >= 4
ORDER BY avg_rating DESC;

-- Query 2: Find the reviews of students who have booked a session with the input name (chose Riley Patel)
-- EXPLAIN ANALYZE 
SELECT R.reviewID, ST.sname AS student, T2.tname AS reviewed_tutor, R.rating, R.comment, R.review_date
FROM REVIEWS R, STUDENTS ST, TUTORS T2
WHERE R.studentID = ST.studentID AND R.tutorID = T2.tutorID
AND R.review_type = 'Student' AND R.removed_by IS NULL
AND ST.studentID IN (SELECT S.studentID FROM SESSIONS S, TUTORS T
                     WHERE S.tutorID = T.tutorID AND LOWER(T.tname) LIKE LOWER('%Riley Patel%')
                     AND S.status IN ('Scheduled', 'In Progress', 'Completed'))
ORDER BY R.review_date, R.reviewID;

-- Query 3: Find the lowest rated review for the input Tutor name (Chose Riley Patel)
-- EXPLAIN ANALYZE 
SELECT R.reviewID, T.tname AS tutor, ST.sname AS student, R.rating, R.comment, R.review_date
FROM REVIEWS R, TUTORS T, STUDENTS ST
WHERE R.tutorID = T.tutorID AND R.studentID = ST.studentID
AND R.review_type = 'Student' AND R.removed_by IS NULL
AND LOWER(T.tname) LIKE LOWER('%Riley Patel%')  -- AI suggested switching this to lower
AND R.rating = (SELECT MIN(R2.rating) FROM REVIEWS R2
                WHERE R2.tutorID = R.tutorID AND R2.review_type = 'Student' AND R2.removed_by IS NULL);

-- Query 4: Find all tutors with less than 2 star average rating and no sessions with scheduled status
-- EXPLAIN ANALYZE 
SELECT T.tutorID, T.tname, T.email, ROUND(AVG(R.rating), 2) AS avg_rating
FROM TUTORS T, REVIEWS R
WHERE T.tutorID = R.tutorID AND R.review_type = 'Student'
AND R.removed_by IS NULL AND T.banned_by IS NULL
AND NOT EXISTS (SELECT 1 FROM SESSIONS S        -- AI suggested this implementation as a fix for excluding tutors who currently have a 'Scheduled' session
                WHERE S.tutorID = T.tutorID AND S.status = 'Scheduled')
GROUP BY T.tutorID, T.tname, T.email
HAVING AVG(R.rating) < 2
ORDER BY avg_rating;

-- Query 5: Find all student names and their count of session status of cancelled
-- EXPLAIN ANALYZE 
SELECT ST.studentID, ST.sname, COUNT(*) AS canceled_sessions
FROM STUDENTS ST, SESSIONS S
WHERE ST.studentID = S.studentID AND S.status = 'Canceled'
GROUP BY ST.studentID, ST.sname
ORDER BY canceled_sessions DESC, ST.sname;

-- Query 6: Find all sessions with status of scheduled
-- EXPLAIN ANALYZE 
SELECT S.sessionID, S.course_name, S.session_date, S.start_time, S.end_time, S.location, ST.sname AS student, T.tname AS tutor
FROM SESSIONS S, STUDENTS ST, TUTORS T
WHERE S.studentID = ST.studentID AND S.tutorID = T.tutorID AND S.status = 'Scheduled'
ORDER BY S.session_date, S.start_time;