DROP INDEX IF EXISTS index_reviews_tutor;
DROP INDEX IF EXISTS index_reviews_student;
DROP INDEX IF EXISTS index_reviews_rating;
DROP INDEX IF EXISTS index_sessions_tutor;
DROP INDEX IF EXISTS index_sessions_student;
DROP INDEX IF EXISTS index_sessions_status;

CREATE INDEX index_reviews_tutor ON reviews USING BTREE (tutorID);
CREATE INDEX index_reviews_student ON reviews USING BTREE (studentID);
CREATE INDEX index_reviews_rating ON reviews USING BTREE (rating);

CREATE INDEX index_sessions_tutor ON sessions USING BTREE (tutorID);
CREATE INDEX index_sessions_student ON sessions USING BTREE (studentID);
CREATE INDEX index_session_status ON sessions USING BTREE(status);