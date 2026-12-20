# Ala-Too LMS
GitHub: https://github.com/Alimbekov1666/final_projectOOP

A Moodle-style learning management system for the OOP (Java) final project.

**Domain.** Students belong to study groups (COMCIF, COMCEH, COMSE) and request to join courses. An admin (teacher) accepts requests or enrolls whole groups, publishes assignments, grades submissions and posts announcements.

**Stack.** Java 17, Spring Boot 3.2, Spring Data JPA, H2, Thymeleaf. Layers: `model` (entities) → `repository` (Spring Data interfaces) → `service` (business rules, `BusinessException`) → `controller` (Web UI). Dependencies are wired by constructor injection.

## Run
```
mvn spring-boot:run
```
Open http://localhost:8080 (H2 console: /h2-console, JDBC URL `jdbc:h2:mem:lmsdb`, user `sa`, empty password).
The database is in memory and is rebuilt from `schema.sql` and `data.sql` on every start.

## Accounts
| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Student | student ID, e.g. `250142004` | the same student ID |

Passwords are stored as SHA-256 hashes.

## Endpoints
Student: `GET /dashboard`, `/my-courses`, `/catalog`, `/courses/{id}`, `/grades`; `POST /courses/{id}/enroll`, `/assignments/{id}/submit`.

Admin (role ADMIN):
- `GET /admin`, `/admin/groups`, `/admin/groups/{id}`, `/admin/courses`, `/admin/courses/new`, `/admin/courses/{id}`, `/admin/courses/{id}/edit`, `/admin/assignments/{id}`, `/admin/announcements`
- `POST /admin/courses/save`, `/admin/courses/{id}/delete`, `/admin/courses/{id}/add-student`, `/admin/courses/{id}/add-group`, `/admin/groups/{id}/enroll`
- `POST /admin/enrollments/{id}/accept|reject|remove`
- `POST /admin/courses/{id}/assignments`, `/admin/assignments/{id}/grade|clear-grade|delete`
- `POST /admin/announcements`, `/admin/announcements/{id}/delete`

Auth: `GET/POST /login`, `GET /logout`.

## Attendance, exams, final grade, GPA
- Admin marks attendance per day: `GET/POST /admin/courses/{id}/attendance`. Present = 1, late = 0.5, absent = 0, excused is ignored.
- Assignments have a type: homework, midterm or final exam (`kind`). Exams are graded by the teacher on the same grading page.
- Each course has credits and four weights (attendance, homework, midterm, final) that add up to 100. Final grade = weighted average; parts without grades yet are skipped ("so far").
- Letter grade and points use a 4.0 scale (A 90+, A- 85, B+ 80, B 75, B- 70, C+ 65, C 60, D 50). GPA = credit-weighted average of points. See `GradeService`.
- Admin gradebook: `GET /admin/courses/{id}/gradebook`. Student view: `/grades`.

## Notes
`tools/gen_data.py` regenerates `data.sql` from the student lists; `tools/gen_entities.py` regenerates the entity classes.
