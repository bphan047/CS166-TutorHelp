DROP INDEX IF EXISTS index_reviews_tutor;
DROP INDEX IF EXISTS index_reviews_student;
DROP INDEX IF EXISTS index_reviews_rating;
DROP INDEX IF EXISTS index_sessions_tutor;
DROP INDEX IF EXISTS index_sessions_student;
DROP INDEX IF EXISTS index_sessions_status;
DROP INDEX IF EXISTS index_tutor_apply_session;
DROP INDEX IF EXISTS index_student_apply_session;

CREATE INDEX index_reviews_tutor ON reviews USING BTREE (tutorID);
CREATE INDEX index_reviews_student ON reviews USING BTREE (studentID);
CREATE INDEX index_reviews_rating ON reviews USING BTREE (rating);

CREATE INDEX index_sessions_tutor ON sessions USING BTREE (tutorID);
CREATE INDEX index_sessions_student ON sessions USING BTREE (studentID);
CREATE INDEX index_session_status ON sessions USING BTREE(status);

-- AI recommended adding these ones during testing 
CREATE INDEX index_tutor_apply_session ON tutor_apply USING BTREE (sessionID);
CREATE INDEX index_student_apply_session ON student_apply USING BTREE (sessionID);