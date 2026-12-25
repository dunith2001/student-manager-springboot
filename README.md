# Student Registration System — Lab Sheet 04

A Spring Boot MVC application for COSC 32133 / BECS 32263 (Full-Stack Software Development), University of Kelaniya.

## Requirements

- JDK 21 or later (the project targets Java 21).
- An internet connection for the first Maven run.
- VS Code, IntelliJ IDEA or another Java IDE.
- Git and GitHub for version control.

The Maven Wrapper is included. No MySQL, XAMPP or Postman is needed for this lab.

## Run locally

Extract the ZIP and open the inner `student-manager` directory, which contains `pom.xml`.

Windows CMD:

```cmd
java -version
mvnw.cmd spring-boot:run
```

Windows PowerShell: `.\mvnw.cmd spring-boot:run`

Linux/macOS: `./mvnw spring-boot:run`

Open http://localhost:8080/students. If another application uses port 8080, stop it first or run with `-Dspring-boot.run.arguments=--server.port=8081` and open port 8081 instead.

The project uses Spring Boot 4.2.1 (the same version used in the earlier employee-manager setup), Java 21, Spring MVC, Thymeleaf, Data JPA, validation, DevTools, H2 and the Boot 4 H2 console module.

## Features and routes

| Method | Path | Purpose |
|---|---|---|
| GET | /students | Registration form and student table |
| POST | /students | Register student |
| GET | /students/{id}/edit | Edit form |
| POST | /students/{id}/update | Update student |
| POST | /students/{id}/delete | Delete student |

The system checks required fields, valid emails, duplicate emails (case-insensitive), ten-digit phone numbers, valid courses and age 15–100.

## H2 console

While the application is running, open http://localhost:8080/h2-console.

- JDBC URL: `jdbc:h2:mem:studentdb`
- User Name: `sa`
- Password: leave blank

Click Connect and execute:

```sql
SELECT * FROM STUDENTS;
```

The default database is in memory: refreshing the browser preserves records, but restarting the application normally clears them.

## Manual verification

Use fictional student details. Register these four records:

| Name | Email | Phone | Course | Age |
|---|---|---|---|---|
| Nimal Perera | nimal@example.com | 0771234567 | Statistics | 21 |
| Kamal Silva | kamal@example.com | 0711234567 | Computer Science | 22 |
| Amali Fernando | amali@example.com | 0761234567 | Data Science | 20 |
| Kasun Bandara | kasun@example.com | 0751234567 | Information Systems | 23 |

1. Submit the empty form and confirm that errors appear.
2. Submit an invalid email, five-digit phone and age below 15. Confirm that no row is created.
3. Register all four example students.
4. Submit a new student with a previously registered email. Confirm the duplicate error.
5. Edit Nimal: change course to Data Science and phone to 0701112222; save and confirm the table and H2 console reflect the change.
6. Delete Kasun and confirm that three rows remain.
7. Refresh the browser and check that the three records remain.
8. Run SELECT * FROM STUDENTS in the console and compare the output with the web page.

Automated integration tests are included. Run them from a second CMD window (or stop the application first):

```cmd
mvnw.cmd test
```

These tests exercise rendering, CRUD, validation and duplicate-email behavior against an isolated in-memory H2 database. They are provided for local verification; the authoring workspace did not have Maven/dependency access to execute them.

## Task 11: permanent database challenge

Stop the normal application with Ctrl+C. Run the same application using the included permanent profile.

Windows CMD:

```cmd
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=permanent
```

For PowerShell, quote the property: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=permanent"`.

This profile loads `application-permanent.properties` and switches the database URL to `jdbc:h2:file:./data/studentdb`. The H2 console must use that JDBC URL. Add new sample data, stop the application, restart with the same command and verify that the data remains. The file database is separate from the initial in-memory database, and `data/` is ignored by Git.

## GitHub workflow

Create a new **empty** GitHub repository called `student-manager-springboot`. Do not initialize it with a README, .gitignore or license. Replace YOUR_USERNAME below with your GitHub username.

The ZIP already contains the complete code, but you can stage the files in logical groups as required by the lab. Run these commands in the extracted project folder. Check `git status` before committing. Do not upload `target/` or `data/`.

Initial setup on main:

```cmd
git init
git branch -M main
git add .gitignore .gitattributes .mvn mvnw mvnw.cmd pom.xml
git add src/main/java/com/example/studentmanager/StudentManagerApplication.java src/main/resources/application.properties
git commit -m "Initial Spring Boot project and H2 configuration"
git remote add origin https://github.com/YOUR_USERNAME/student-manager-springboot.git
git push -u origin main
```

Feature branch and implementation commits:

```cmd
git switch -c feature/student-crud
git add src/main/java/com/example/studentmanager/model
git commit -m "Add student entity and validation"
git add src/main/java/com/example/studentmanager/repository src/main/java/com/example/studentmanager/service
git commit -m "Add student repository and service"
git add src/main/java/com/example/studentmanager/controller
git commit -m "Add student CRUD controller"
git add src/main/resources/templates src/main/resources/static src/test
git commit -m "Add Thymeleaf pages, CSS and integration tests"
git add src/main/resources/application-permanent.properties
git commit -m "Add permanent H2 database profile"
git status
git log --oneline
git push -u origin feature/student-crud
```

On GitHub create a pull request (base: main, compare: feature/student-crud) titled "Add student CRUD with H2 database". Review Files changed, then merge. Use the real merged PR screenshot in the submission.

Update the local main branch and add the README on a second branch:

```cmd
git switch main
git pull origin main
git switch -c docs/readme
git add README.md
git commit -m "Document setup and testing"
git push -u origin docs/readme
```

Create and merge the README pull request on GitHub. Then:

```cmd
git switch main
git pull origin main
git log --oneline --graph --all
git status
```

## Submission checklist (Lab Sheet 04, page 22)

Prepare a PDF containing your name, student ID, date, course code, course name and GitHub URL.

Include real screenshots of:

1. Spring Initializr metadata and the six required dependencies (Spring Web, Spring Data JPA, H2 Database, Thymeleaf, Validation and Spring Boot DevTools).
2. Application startup in the terminal.
3. Validation errors.
4. Registered students table with at least four records.
5. Edit page.
6. Updated table and table after deletion.
7. H2 console query `SELECT * FROM STUDENTS;`.
8. Final GitHub repository with files.
9. Merged feature pull request.
10. Output of `git log --oneline --graph`.

Include code for Student.java, StudentRepository.java, StudentService.java, StudentController.java, students.html and application.properties. Other files and screenshots can be included as additional evidence. For the challenge, include proof of file-based H2 persistence after restart.

Name the final PDF `Labsheet04_YOUR_STUDENT_ID.pdf` and submit it through the appropriate course assignment in eKel. The lab requires a PDF; the project ZIP is useful for running the system and is not a substitute for the PDF unless the lecturer requests it too.
