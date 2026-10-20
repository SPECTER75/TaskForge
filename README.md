# TaskForge

**An online project management tool built with plain Java Servlets, JDBC and MySQL.**

Project managers create projects and assign tasks, team members track and update their work, and admins oversee the whole system. Every rule (permissions, workflow, limits) is enforced on the server, not just hidden in the interface.

Built by **Team Wayne Tech** for Java Programming (Batch 2029), Galgotias University.

| Role | Name |
|---|---|
| Team Leader | Sanidhya Singh Chauhan |
| Member | Ranbir Rajput |
| Member | Manish Panwar |

---

## Features

**Accounts and security**
- Login with BCrypt-hashed passwords, session handling and logout
- Three roles (Admin, Project Manager, Team Member), each with its own dashboard
- Role checks in filters and in the service layer, so typing a URL by hand does not bypass them

**Admin**
- Create, edit and delete users, with confirmation messages
- Oversee every project, with a system-wide dashboard
- System settings (max members per project, default task priority) that the server really applies
- Activity log viewer (newest first, search, paging)

**Project Manager**
- Create and manage projects, and add or remove team members
- Create and assign tasks on a Kanban board (To Do, In Progress, Review, Done)
- Progress dashboard with charts: status breakdown, tasks per project, workload per member, overdue flags

**Team Member**
- "My Tasks" across all projects, most urgent first
- Move tasks only through the steps the workflow allows
- Read-only project details with a progress bar and team list

**Automation**
- A background thread checks for overdue and due-soon tasks and creates notifications
- Notification bell for new assignments and review requests
- Every change is written to the activity log in the same database transaction

---

## Task workflow

```mermaid
stateDiagram-v2
    [*] --> TODO
    TODO --> IN_PROGRESS
    IN_PROGRESS --> TODO
    IN_PROGRESS --> REVIEW
    REVIEW --> IN_PROGRESS: manager only
    REVIEW --> DONE: manager only
    DONE --> IN_PROGRESS: manager only (reopen)
```

- Nothing can skip Review.
- Only the project manager (or an admin) can approve, reject or reopen a task.
- A team member can move only the tasks assigned to them.
- Invalid moves throw a `WorkflowException` and the board shows the reason.

---

## Architecture

```
Browser (HTML, Tailwind, JavaScript)
   |  JSON over HTTP
Filters      AuthFilter, SessionFilter
Servlets     parse the request, return JSON
Services     permissions, workflow rules, transactions
DAOs         SQL only (interfaces + JDBC implementations)
MySQL        accessed through a HikariCP connection pool
```

Servlets never touch SQL, and DAOs never hold business rules.

### Database

```mermaid
erDiagram
    USERS ||--o{ PROJECTS : owns
    USERS ||--o{ PROJECT_MEMBERS : joins
    PROJECTS ||--o{ PROJECT_MEMBERS : has
    PROJECTS ||--o{ TASKS : contains
    USERS ||--o{ TASKS : "assigned to"
    USERS ||--o{ ACTIVITY_LOG : performs
    USERS ||--o{ NOTIFICATIONS : receives
    TASKS ||--o{ NOTIFICATIONS : triggers
```

The full schema is in [`schema.sql`](schema.sql).

### Core Java concepts used

| Concept | Where |
|---|---|
| Inheritance and polymorphism | Abstract `Task` with `BugTask` and `FeatureTask` |
| Interfaces | `UserDAO`, `ProjectDAO`, `TaskDAO` and others, replaced by fakes in tests |
| Custom exceptions | `ValidationException`, `AccessDeniedException`, `WorkflowException`, `AuthException` |
| Enums | `Role`, `TaskStatus` (holds the allowed moves), `Priority`, `TaskType` |
| Collections and generics | `EnumMap`, `Set`, `Map.merge`, `Comparator` chains, streams with `groupingBy` |
| Multithreading | `ScheduledExecutorService` deadline checker, `ReentrantLock`, `volatile` immutable status |
| JDBC | `PreparedStatement` everywhere, transactions with commit and rollback, optimistic updates |

---

## Tech stack

Java 17, Jakarta Servlet 6.0 (Tomcat 10.1), MySQL 8, JDBC with HikariCP, jBCrypt, Gson, Maven, JUnit 5, Tailwind CSS, Chart.js, SortableJS.

---

## Getting started

### Requirements
- JDK 17
- Maven 3.8+
- MySQL 8
- Apache Tomcat **10.1** (Servlet 6.0 does not run on Tomcat 9)

### 1. Create the database
```bash
mysql -u root -p < schema.sql
```

### 2. Configure the connection
Edit the URL, username and password in `src/main/java/com/taskforge/util/DBUtil.java`.
Do not commit your real password.

### 3. Build
```bash
mvn clean package
```
This produces `target/TaskForge.war` (the project uses `war` packaging).

### 4. Deploy
Copy the war into Tomcat's `webapps` folder, start Tomcat, and open:

```
http://localhost:8080/TaskForge/login.html
```

You can also run it from IntelliJ with a Tomcat 10.1 run configuration.

### 5. Sign in
On first start, a default admin account is created automatically:

| Email | Password |
|---|---|
| `admin@taskforge.com` | `Admin@123` |

**Change this password before using the app for anything real.** Then create a Project Manager and Team Members from the Users page.

### Run the tests
```bash
mvn test
```
Tests cover the workflow rules, overdue logic, settings validation, activity-log paging and the background checker, using in-memory fakes instead of a database.

---

## Project structure

```
src/main/java/com/taskforge/
  model/      Task, BugTask, FeatureTask, User, Project, enums
  dao/        DAO interfaces and JDBC implementations
  service/    business rules, permissions, transactions
  servlet/    JSON API endpoints
  filter/     AuthFilter, SessionFilter
  listener/   AppStartupListener (seeds admin, starts the scheduler)
  job/        OverdueChecker (background thread)
  exception/  custom exceptions
  util/       DBUtil (connection pool)
src/main/webapp/
  admin/ pm/ member/ app/   pages and JavaScript
src/test/java/              JUnit 5 tests
schema.sql                  database schema
```

---

## Security notes

- Passwords are hashed with BCrypt and never sent to the browser.
- All SQL uses `PreparedStatement`, which prevents SQL injection.
- Permissions are checked on the server for every request.
- A new session is created on login to prevent session fixation.
- User-supplied text is escaped before it is shown, to prevent XSS.
- Status changes use an optimistic check (`WHERE status = ?`), so two people cannot overwrite each other.

---

## Roadmap

- Profile page and change password
- Activity log entries for user and project changes
- Email reminders
- File attachments and task dependencies
- Public deployment

---

## License

Created for academic evaluation at Galgotias University.
