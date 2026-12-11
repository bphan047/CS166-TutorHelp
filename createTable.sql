DROP TABLE IF EXISTS ADMINS, COURSES, STUDENTS, TUTORS, TUTOR_COURSES, STUDENT_COURSES, SESSIONS, TUTOR_APPLY, STUDENT_APPLY, REVIEWS;

-- PART C
CREATE TABLE ADMINS(
    adminID INT PRIMARY KEY,
    aname VARCHAR(50),
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(60)
);

CREATE TABLE COURSES(
    CRN INT,
    college VARCHAR(200),
    courseID VARCHAR(50),
    cname VARCHAR(100),
    PRIMARY KEY (crn, college)
);

CREATE TABLE STUDENTS(
    studentID INT PRIMARY KEY,
    sname VARCHAR(50),
    college VARCHAR(200),
    major VARCHAR(100),
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(60),
    year INT CHECK (year > 0),
    banned_by INT,
    ban_comment VARCHAR(200),
    FOREIGN KEY (banned_by) REFERENCES ADMINS(adminID)
);

CREATE TABLE TUTORS(
    tutorID INT PRIMARY KEY,
    tname VARCHAR(50),
    college VARCHAR(200),
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(60),
    expertise VARCHAR(200),
    availability VARCHAR(200),
    banned_by INT,
    ban_comment VARCHAR(200),
    FOREIGN KEY (banned_by) REFERENCES ADMINS(adminID)
);

CREATE TABLE TUTOR_COURSES( -- taken relationship
    tutorID INT,
    crn INT,
    college VARCHAR(200),
    PRIMARY KEY (tutorID, crn, college),
    FOREIGN KEY (tutorID) REFERENCES TUTORS(tutorID),
    FOREIGN KEY (crn, college) REFERENCES COURSES(crn, college)
);

CREATE TABLE STUDENT_COURSES( -- taking relationship
    studentID INT,
    crn INT,
    college VARCHAR(200),
    PRIMARY KEY (studentID, crn, college),
    FOREIGN KEY (studentID) REFERENCES STUDENTS(studentID),
    FOREIGN KEY (crn, college) REFERENCES COURSES(crn, college)
);


-- Used AI to troubleshoot how to implement variable datatypes for date, start time, end time, and hourly rate
CREATE TABLE SESSIONS(
    sessionID INT PRIMARY KEY,
    session_date DATE,
    start_time TIME,
    end_time TIME,
    hourly_rate DECIMAL(6,2) CHECK (hourly_rate >= 0),
    status VARCHAR(100) CHECK (
    status = 'Open' OR
    status = 'Scheduled' OR
    status = 'In Progress' OR
    status = 'Completed' OR
    status = 'Canceled'),
    course_name VARCHAR(200),
    location VARCHAR(200),
    studentID INT,
    tutorID INT,
    session_summary VARCHAR(500),
    session_host VARCHAR(100) CHECK (
    session_host = 'Student' OR
    session_host = 'Tutor'),
    CHECK (end_time > start_time),
    FOREIGN KEY (studentID) REFERENCES STUDENTS(studentID),
    FOREIGN KEY (tutorID) REFERENCES TUTORS(tutorID)
);

CREATE TABLE TUTOR_APPLY( -- relationship table
    tutorID INT,
    sessionID INT,
    PRIMARY KEY (tutorID, sessionID),
    FOREIGN KEY (tutorID) REFERENCES TUTORS(tutorID),
    FOREIGN KEY (sessionID) REFERENCES SESSIONS(sessionID)
);

CREATE TABLE STUDENT_APPLY( -- relationship table
    studentID INT,
    sessionID INT,
    PRIMARY KEY (studentID, sessionID),
    FOREIGN KEY (studentID) REFERENCES STUDENTS(studentID),
    FOREIGN KEY (sessionID) REFERENCES SESSIONS(sessionID)
);

CREATE TABLE REVIEWS( -- used AI for to troubleshoot making ratings valid only between 1-5 stars
    reviewID INT PRIMARY KEY,
    rating INT CHECK (rating BETWEEN 1 AND 5),
    comment VARCHAR(500),
    review_date DATE,
    studentID INT,
    tutorID INT,
    review_type VARCHAR(50) CHECK (
    review_type = 'Student' OR
    review_type = 'Tutor'),
    removed_by INT,
    FOREIGN KEY (studentID) REFERENCES STUDENTS(studentID),
    FOREIGN KEY (tutorID) REFERENCES TUTORS(tutorID),
    FOREIGN KEY (removed_by) REFERENCES ADMINS(adminID)
);