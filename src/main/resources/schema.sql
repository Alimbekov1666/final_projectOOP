DROP TABLE IF EXISTS attendance;
DROP TABLE IF EXISTS submission;
DROP TABLE IF EXISTS assignment;
DROP TABLE IF EXISTS announcement;
DROP TABLE IF EXISTS enrollment;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS app_user;
DROP TABLE IF EXISTS study_group;

CREATE TABLE study_group (
  id   BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE app_user (
  id        BIGINT AUTO_INCREMENT PRIMARY KEY,
  username  VARCHAR(50)  NOT NULL UNIQUE,
  full_name VARCHAR(150) NOT NULL,
  password  VARCHAR(100) NOT NULL,
  role      VARCHAR(20)  NOT NULL,
  group_id  BIGINT NULL,
  CONSTRAINT fk_user_group FOREIGN KEY (group_id) REFERENCES study_group(id)
);

CREATE TABLE course (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  code        VARCHAR(30)  NOT NULL UNIQUE,
  title       VARCHAR(200) NOT NULL,
  department  VARCHAR(100),
  description VARCHAR(2000),
  color       VARCHAR(20) NOT NULL DEFAULT '#0f6cbf',
  credits            INT NOT NULL DEFAULT 3,
  weight_attendance  INT NOT NULL DEFAULT 10,
  weight_assignments INT NOT NULL DEFAULT 30,
  weight_midterm     INT NOT NULL DEFAULT 20,
  weight_final       INT NOT NULL DEFAULT 40
);

-- N:M between students and courses, with its own attributes (status)
CREATE TABLE enrollment (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  student_id   BIGINT NOT NULL,
  course_id    BIGINT NOT NULL,
  status       VARCHAR(20) NOT NULL,
  requested_at TIMESTAMP NOT NULL,
  CONSTRAINT uq_enrollment UNIQUE (student_id, course_id),
  CONSTRAINT fk_enr_student FOREIGN KEY (student_id) REFERENCES app_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_enr_course  FOREIGN KEY (course_id)  REFERENCES course(id)   ON DELETE CASCADE
);

CREATE TABLE assignment (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  course_id   BIGINT NOT NULL,
  kind        VARCHAR(20) NOT NULL DEFAULT 'HOMEWORK',
  title       VARCHAR(200) NOT NULL,
  description VARCHAR(3000),
  due_date    TIMESTAMP NOT NULL,
  max_grade   INT NOT NULL,
  created_at  TIMESTAMP NOT NULL,
  CONSTRAINT fk_asg_course FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE CASCADE
);

CREATE TABLE submission (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  assignment_id BIGINT NOT NULL,
  student_id    BIGINT NOT NULL,
  content       VARCHAR(5000),
  submitted_at  TIMESTAMP,
  grade         INT NULL,
  feedback      VARCHAR(1000),
  CONSTRAINT uq_submission UNIQUE (assignment_id, student_id),
  CONSTRAINT fk_sub_asg     FOREIGN KEY (assignment_id) REFERENCES assignment(id) ON DELETE CASCADE,
  CONSTRAINT fk_sub_student FOREIGN KEY (student_id)    REFERENCES app_user(id)   ON DELETE CASCADE
);

CREATE TABLE announcement (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  course_id  BIGINT NULL,
  title      VARCHAR(200) NOT NULL,
  body       VARCHAR(3000),
  created_at TIMESTAMP NOT NULL,
  CONSTRAINT fk_ann_course FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE CASCADE
);

-- one row per student per class day
CREATE TABLE attendance (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  course_id  BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  class_date DATE NOT NULL,
  status     VARCHAR(20) NOT NULL,
  CONSTRAINT uq_attendance UNIQUE (course_id, student_id, class_date),
  CONSTRAINT fk_att_course  FOREIGN KEY (course_id)  REFERENCES course(id)   ON DELETE CASCADE,
  CONSTRAINT fk_att_student FOREIGN KEY (student_id) REFERENCES app_user(id) ON DELETE CASCADE
);
