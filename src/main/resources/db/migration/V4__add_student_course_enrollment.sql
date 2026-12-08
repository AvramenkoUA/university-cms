CREATE SEQUENCE student_course_enrollment_id_seq START WITH 11 INCREMENT 1;

CREATE TABLE IF NOT EXISTS student_course_enrollment (
id BIGINT PRIMARY KEY DEFAULT nextval('student_course_enrollment_id_seq'),
 student_id BIGINT NOT NULL,
 course_id BIGINT NOT NULL,
 study_start TIMESTAMP,
 study_status VARCHAR,
 study_end TIMESTAMP,
 grade BIGINT,
 FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE SET NULL,
 FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE SET NULL);
