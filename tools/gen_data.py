import hashlib
G = {}
G["COMCIF"] = """240142032 Сыдыкова Аделина
240142034 Калысбеков Айдар
250142004 Шейшембекова Айгерим
250142008 Шамканова Айман
250142018 Сыдыгалиева Айназик
250142026 Алымбекова Айсулу
250142013 Сагынбекова Айжылдыз
250142021 Саламов Амир
250142011 Ботаева Арууке
240142035 Мырзамуратова Арууке
250142007 Акбаралиева Асемай
260142008 Асанов Атахан
250142023 Кутманова Азема
250142029 Койчубаев Бейкут
250142017 Дыйканбаев Даниел
250142038 Абдирафыков Данияр
240142017 Бейшенбеков Давлет
250142028 Аскерова Диана
250142019 Ким Диана"""
G["COMCEH"] = """250141024 Нургазыев Аббас
250141035 Балмухамбетов Абылайхан
250141013 Кубанычбеков Адил
250141017 Кадырова Айканыш
250141002 Айбек Алия
250141037 Абитов Алихан
250141043 Абдырашов Амир
250141022 Чойбеков Амир
250102010 Үрстөмбеков Арсен
250141033 Эрмаматова Арууке
250141038 Жоробаев Асан
250141039 Качканакова Асема
240141008 Асатбеков Азамат
250141015 Урманбетов Азим
250141014 Абдимаметов Баястан
250141041 Айбеков Байэл
240141037 Болотбекова Бегимай
250141003 Нурланов Чынгыз
240141004 Турусбеков Данияр
250141023 Кемелов Даниэль"""
G["COMSE"] = """250104025 Абдурауф Абдулла
260104075 Рахматиллаев Адилет
250104004 Тешебаев Адилет
250104037 Таалайбекова Адинай
250104020 Маматибраимова Аида
250142024 Собурбекова Айгерим
260104045 Абилмуканова Айнуру
250104022 Шабданалиева Айпери
260104079 Абдрашидова Айша
250104044 Калыбаев Аким
250104031 Акматказиева Альбина
260104087 Калыков Али
250104027 Асанбекова Алтынай
250104029 Есеналиев Аман
250104001 Кадинов Аман
250104011 Кенешбеков Арсен
250104009 Кенжалиева Арууке
240104039 Ташанова Асел
250104023 Тургунбеков Атай
250104019 Ташбаева Аяна"""
h = lambda s: hashlib.sha256(s.encode()).hexdigest()
q = lambda s: s.replace("'", "''")
o = []
for g in G: o.append(f"INSERT INTO study_group(name) VALUES ('{g}');")
o.append(f"INSERT INTO app_user(username, full_name, password, role, group_id) VALUES ('admin', 'Администратор', '{h('admin123')}', 'ADMIN', NULL);")
for g, txt in G.items():
    for line in txt.splitlines():
        sid, name = line.split(" ", 1)
        o.append(f"INSERT INTO app_user(username, full_name, password, role, group_id) VALUES ('{sid}', '{q(name.strip())}', '{h(sid)}', 'STUDENT', (SELECT id FROM study_group WHERE name='{g}'));")
courses = [
 ("COM235","COM 235: Object Oriented Programming (Java)","Computer Science","Classes, inheritance, polymorphism, design patterns and Spring Boot. Final project: a layered web application with a relational database.","#c8461f"),
 ("COM031","COM 031: Cybersecurity Foundations","Computer Science","Core concepts of information security, threats, cryptography basics and secure coding.","#119b7a"),
 ("MAT110","Discrete Mathematics","Applied Mathematics & Informatics","Logic, sets, relations, graphs and combinatorics.","#6b7280"),
 ("COM100","COM 100.2: Introduction for Engineering and IT","Computer Science","Introduction to engineering practice, teamwork and academic skills.","#2f5d8a"),
 ("COM319","COM 319, COM 320, COM 420: Internships","Computer Science","Internship reports, video reports and pre-qualification submissions.","#b7791f"),
 ("KOR101","Korean Language","Management in IT","Beginner Korean: Hangul, basic grammar and everyday phrases.","#7c3a8e"),
]
for c in courses:
    o.append("INSERT INTO course(code,title,department,description,color) VALUES (" + ",".join("'"+q(x)+"'" for x in c) + ");")
C = lambda code: f"(SELECT id FROM course WHERE code='{code}')"
o.append(f"INSERT INTO assignment(course_id,title,description,due_date,max_grade,created_at) VALUES ({C('COM235')},'Final Project: Spring Boot LMS','Build a layered web application (entities, repositories, services, Web UI). Submit the GitHub link and README.',TIMESTAMP '2026-12-18 23:59:00',40,TIMESTAMP '2026-12-01 09:00:00');")
o.append(f"INSERT INTO assignment(course_id,title,description,due_date,max_grade,created_at) VALUES ({C('COM235')},'Lab 12: Dependency Injection','Refactor the service layer to use constructor injection.',TIMESTAMP '2026-12-28 12:00:00',10,TIMESTAMP '2026-12-15 09:00:00');")
o.append(f"INSERT INTO assignment(course_id,title,description,due_date,max_grade,created_at) VALUES ({C('COM031')},'Quiz: Symmetric Encryption','Short written answers about AES and block cipher modes.',TIMESTAMP '2026-12-30 18:00:00',20,TIMESTAMP '2026-12-15 09:00:00');")
o.append(f"INSERT INTO assignment(course_id,title,description,due_date,max_grade,created_at) VALUES ({C('MAT110')},'Homework 8: Graphs','Problems 1-10 on Euler and Hamilton paths.',TIMESTAMP '2026-12-26 23:00:00',10,TIMESTAMP '2026-12-14 09:00:00');")
def enr_group(code, g, status):
    o.append(f"INSERT INTO enrollment(student_id,course_id,status,requested_at) SELECT u.id, {C(code)}, '{status}', TIMESTAMP '2026-09-01 10:00:00' FROM app_user u JOIN study_group g ON u.group_id=g.id WHERE g.name='{g}';")
enr_group('COM235','COMCIF','ACCEPTED'); enr_group('COM235','COMCEH','ACCEPTED')
enr_group('COM031','COMSE','ACCEPTED'); enr_group('MAT110','COMCIF','ACCEPTED')
for sid in ["250104025","250104004","250104037"]:
    o.append(f"INSERT INTO enrollment(student_id,course_id,status,requested_at) VALUES ((SELECT id FROM app_user WHERE username='{sid}'),{C('COM235')},'PENDING',TIMESTAMP '2026-12-19 11:00:00');")
o.append(f"INSERT INTO announcement(course_id,title,body,created_at) VALUES (NULL,'Winter session schedule','The exam schedule is published. Check the dates for your group.',TIMESTAMP '2026-12-15 10:00:00');")
o.append(f"INSERT INTO announcement(course_id,title,body,created_at) VALUES ({C('COM235')},'Final project defense','Defense is individual, 10-15 minutes: live demo and an express refactoring task.',TIMESTAMP '2026-12-10 10:00:00');")

o.append(f"INSERT INTO assignment(course_id,kind,title,description,due_date,max_grade,created_at) VALUES ({C('COM235')},'MIDTERM','Midterm exam','Written exam: OOP principles, collections, exceptions.',TIMESTAMP '2026-11-05 10:00:00',100,TIMESTAMP '2026-10-20 09:00:00');")
o.append(f"INSERT INTO assignment(course_id,kind,title,description,due_date,max_grade,created_at) VALUES ({C('COM235')},'FINAL','Final exam','Final written exam and project defense.',TIMESTAMP '2026-12-20 10:00:00',100,TIMESTAMP '2026-11-20 09:00:00');")
A = lambda t: f"(SELECT id FROM assignment WHERE title='{t}')"
o.append(f"INSERT INTO submission(assignment_id,student_id,grade) SELECT {A('Midterm exam')}, e.student_id, 55 + MOD(e.student_id*7, 45) FROM enrollment e WHERE e.course_id={C('COM235')} AND e.status='ACCEPTED';")
o.append(f"INSERT INTO submission(assignment_id,student_id,grade) SELECT {A('Lab 12: Dependency Injection')}, e.student_id, 5 + MOD(e.student_id, 6) FROM enrollment e WHERE e.course_id={C('COM235')} AND e.status='ACCEPTED';")
for d in ["2026-09-08","2026-09-15","2026-09-22","2026-09-29","2026-10-06"]:
    o.append(f"INSERT INTO attendance(course_id,student_id,class_date,status) SELECT e.course_id, e.student_id, DATE '{d}', CASE WHEN MOD(e.student_id + {int(d[-2:])}, 9)=0 THEN 'ABSENT' WHEN MOD(e.student_id + {int(d[-2:])}, 7)=0 THEN 'LATE' ELSE 'PRESENT' END FROM enrollment e WHERE e.course_id={C('COM235')} AND e.status='ACCEPTED';")
open("src/main/resources/data.sql","w",encoding="utf-8").write("\n".join(o)+"\n")
print(len(o))
