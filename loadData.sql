-- 5,000 students
-- 2,000 tutors
-- 50,000 sessions
-- 40,000 reviews
-- 7,500 tutor applications
-- 7,500 student applications
-- Total: 112,000 records

\set ON_ERROR_STOP on
BEGIN;
\copy students(studentID,sname,college,major,email,year,banned_by,ban_comment,password_hash) FROM 'students.dat' WITH (FORMAT csv, NULL '\N')
\copy tutors(tutorID,tname,college,email,password_hash,expertise,availability,banned_by,ban_comment) FROM 'tutors.dat' WITH (FORMAT csv, NULL '\N')
\copy sessions(sessionID,session_date,start_time,end_time,hourly_rate,status,course_name,location,studentID,tutorID,session_summary,session_host) FROM 'sessions.dat' WITH (FORMAT csv, NULL '\N')
\copy tutor_apply(tutorID,sessionID) FROM 'tutor_apply.dat' WITH (FORMAT csv, NULL '\N')
\copy student_apply(studentID,sessionID) FROM 'student_apply.dat' WITH (FORMAT csv, NULL '\N')
\copy reviews(reviewID,rating,comment,review_date,studentID,tutorID,review_type,removed_by) FROM 'reviews.dat' WITH (FORMAT csv, NULL '\N')
COMMIT;
ANALYZE students;
ANALYZE tutors;
ANALYZE sessions;
ANALYZE reviews;
ANALYZE tutor_apply;
ANALYZE student_apply;
