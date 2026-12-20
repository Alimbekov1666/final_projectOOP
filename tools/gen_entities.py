"""Generates the JPA entity classes (private fields + getters/setters + equals/hashCode/toString)."""
import os
OUT = "src/main/java/com/alatoo/lms/model"
ID = ("Long", "id", "@Id @GeneratedValue(strategy = GenerationType.IDENTITY)", None, True)
# (type, name, annotations, init, inToString)
ENT = {
 "StudyGroup": ("study_group", [ID,
   ("String","name",'@Column(nullable = false, unique = true, length = 50)',None,True),
   ("List<AppUser>","students",'@OneToMany(mappedBy = "studyGroup") @OrderBy("fullName ASC")',"new ArrayList<>()",False)]),
 "AppUser": ("app_user", [ID,
   ("String","username",'@Column(nullable = false, unique = true, length = 50)',None,True),
   ("String","fullName",'@Column(name = "full_name", nullable = false, length = 150)',None,True),
   ("String","password",'@Column(nullable = false, length = 100)',None,False),
   ("String","role",'@Column(nullable = false, length = 20)',None,True),
   ("StudyGroup","studyGroup",'@ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "group_id")',None,False)]),
 "Course": ("course", [ID,
   ("String","code",'@Column(nullable = false, unique = true, length = 30)',None,True),
   ("String","title",'@Column(nullable = false, length = 200)',None,True),
   ("String","department",'@Column(length = 100)',None,True),
   ("String","description",'@Column(length = 2000)',None,False),
   ("String","color",'@Column(nullable = false, length = 20)','"#0f6cbf"',False),
   ("Integer","credits",'@Column(nullable = false)',"3",True),
   ("Integer","weightAttendance",'@Column(name = "weight_attendance", nullable = false)',"10",False),
   ("Integer","weightAssignments",'@Column(name = "weight_assignments", nullable = false)',"30",False),
   ("Integer","weightMidterm",'@Column(name = "weight_midterm", nullable = false)',"20",False),
   ("Integer","weightFinal",'@Column(name = "weight_final", nullable = false)',"40",False)]),
 "Enrollment": ("enrollment", [ID,
   ("AppUser","student",'@ManyToOne(optional = false) @JoinColumn(name = "student_id")',None,False),
   ("Course","course",'@ManyToOne(optional = false) @JoinColumn(name = "course_id")',None,False),
   ("String","status",'@Column(nullable = false, length = 20)',None,True),
   ("LocalDateTime","requestedAt",'@Column(name = "requested_at", nullable = false)',"LocalDateTime.now()",True)]),
 "Assignment": ("assignment", [ID,
   ("Course","course",'@ManyToOne(optional = false) @JoinColumn(name = "course_id")',None,False),
   ("String","kind",'@Column(nullable = false, length = 20)','"HOMEWORK"',True),
   ("String","title",'@Column(nullable = false, length = 200)',None,True),
   ("String","description",'@Column(length = 3000)',None,False),
   ("LocalDateTime","dueDate",'@Column(name = "due_date", nullable = false)',None,True),
   ("Integer","maxGrade",'@Column(name = "max_grade", nullable = false)',"100",True),
   ("LocalDateTime","createdAt",'@Column(name = "created_at", nullable = false)',"LocalDateTime.now()",False)]),
 "Submission": ("submission", [ID,
   ("Assignment","assignment",'@ManyToOne(optional = false) @JoinColumn(name = "assignment_id")',None,False),
   ("AppUser","student",'@ManyToOne(optional = false) @JoinColumn(name = "student_id")',None,False),
   ("String","content",'@Column(length = 5000)',None,False),
   ("LocalDateTime","submittedAt",'@Column(name = "submitted_at")',None,True),
   ("Integer","grade",'',None,True),
   ("String","feedback",'@Column(length = 1000)',None,False)]),
 "Attendance": ("attendance", [ID,
   ("Course","course",'@ManyToOne(optional = false) @JoinColumn(name = "course_id")',None,False),
   ("AppUser","student",'@ManyToOne(optional = false) @JoinColumn(name = "student_id")',None,False),
   ("LocalDate","classDate",'@Column(name = "class_date", nullable = false)',None,True),
   ("String","status",'@Column(nullable = false, length = 20)',None,True)]),
 "Announcement": ("announcement", [ID,
   ("Course","course",'@ManyToOne @JoinColumn(name = "course_id")',None,False),
   ("String","title",'@Column(nullable = false, length = 200)',None,True),
   ("String","body",'@Column(length = 3000)',None,False),
   ("LocalDateTime","createdAt",'@Column(name = "created_at", nullable = false)',"LocalDateTime.now()",True)]),
}
cap = lambda s: s[0].upper()+s[1:]
for cls,(table,fields) in ENT.items():
    L = ["package com.alatoo.lms.model;","","import jakarta.persistence.*;","import java.time.LocalDate;","import java.time.LocalDateTime;","import java.util.ArrayList;","import java.util.List;","",
         "@Entity",f'@Table(name = "{table}")',f"public class {cls} {{",""]
    for t,n,a,i,_ in fields:
        if a: L.append("    "+a)
        L.append(f"    private {t} {n}"+(f" = {i}" if i else "")+";")
        L.append("")
    L += [f"    public {cls}() {{ }}",""]
    for t,n,a,i,_ in fields:
        L.append(f"    public {t} get{cap(n)}() {{ return {n}; }}")
        if n!="id" or True: L.append(f"    public void set{cap(n)}({t} {n}) {{ this.{n} = {n}; }}")
    L += ["","    @Override","    public boolean equals(Object o) {","        if (this == o) return true;",
          f"        if (!(o instanceof {cls} other)) return false;","        return id != null && id.equals(other.id);","    }","",
          "    @Override","    public int hashCode() { return getClass().hashCode(); }","","    @Override","    public String toString() {"]
    ts = [f for f in fields if f[4]]
    parts = " + \", ".join(f'{n}=\" + {n}' for _,n,_,_,_ in ts)
    L.append(f'        return "{cls}{{" + "{ts[0][1]}=" + {ts[0][1]}'+"".join(f' + ", {n}=" + {n}' for _,n,_,_,_ in ts[1:])+' + "}";')
    L += ["    }","}"]
    open(f"{OUT}/{cls}.java","w").write("\n".join(L)+"\n")
