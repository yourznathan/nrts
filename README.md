# NRTS: Network Resource Tracking System

> **Status: in development.** This is a final-year project (SCI 400, Catholic University of Eastern Africa). Only the database and user-management parts are built so far. Everything else below is the planned design.

NRTS monitors the computers in a lab from one central server. A small agent on each PC reports CPU, memory, disk and network usage. The server stores the readings, raises alerts and shows lab staff which machines are online and ready for use.

## What works today

| Part | What it does |
|---|---|
| `users` table | PostgreSQL table for accounts: unique username and email, gender, mobile, role, active flag, creation time |
| Password hashing | PBKDF2-HMAC-SHA256, 600,000 iterations, a random 16-byte salt per password. Only the hash is stored |
| Test data | `SeedUsers` adds 20 made-up accounts (4 Administrators, 16 Viewers) with random passwords |
| Add User form | A JavaFX window that adds a Viewer, Administrator or Manager and reports duplicates clearly |
| Remote access | Tested connecting to the database from an Ubuntu virtual machine |

Passwords are never written in the code. Every program asks for the database password in the terminal and the typed characters are not shown.

## Planned

- **Agents** for Windows and Rocky Linux that collect CPU, memory, disk and network usage
- **Secure connections** using mutual TLS, with each agent enrolled through the server's own certificate authority after an administrator approves it
- **Online/offline status** from regular heartbeats
- **Alerts** when a reading crosses a limit, sent by email
- **Desktop application** (JavaFX) that talks only to the server, never to the database. The server checks the user's role on every request and pushes live updates
- **Roles**:
  - **Viewer** can look at dashboards, alerts and reports
  - **Administrator** (lab technicians and system administrators) approves new agents and looks after the lab machines
  - **Manager** oversees the system through reports, the audit log and user management
- **Software readiness report** showing whether a lab's PCs are ready for use

## Built with

- Java 25 (Eclipse Temurin)
- JavaFX 25.0.5.1
- PostgreSQL 18 with the PostgreSQL JDBC driver 42.7.14

## Project layout

```
src/
  UsersForm.java          JavaFX Add User form
  PasswordHasher.java     PBKDF2 password hashing
  testscripts/
    ConnectTest.java      Checks the database connection
    CreateUsersTable.java Creates the users table
    SeedUsers.java        Adds 20 test users
    HelloFX.java          Checks that JavaFX runs
images/                   Screenshots of each step working
lib/                      Libraries (not in the repository; see below)
out/                      Compiled classes (not in the repository)
```

## Running it

These steps are for Windows PowerShell, run from the project folder.

1. Install JDK 25 and PostgreSQL, then create a database called `nrts`.
2. Put the libraries in `lib/`. They are not committed, so download them yourself:
   - [PostgreSQL JDBC driver 42.7.14](https://jdbc.postgresql.org/download/) as `lib/postgresql-42.7.14.jar`
   - [JavaFX SDK 25.0.5.1](https://gluonhq.com/products/javafx/) unzipped to `lib/javafx-sdk-25.0.5.1/`
3. Check the connection, create the table and add the test users:

   ```powershell
   java -cp lib\postgresql-42.7.14.jar src\testscripts\ConnectTest.java
   java -cp lib\postgresql-42.7.14.jar src\testscripts\CreateUsersTable.java
   javac -d out src\PasswordHasher.java src\testscripts\SeedUsers.java
   java -cp "out;lib\postgresql-42.7.14.jar" SeedUsers
   ```

   `SeedUsers` is compiled first because it uses `PasswordHasher`, which is in another folder. The `-d out` option puts the compiled classes in an `out` folder instead of next to the source files. It saves the test passwords to `test-passwords.txt`. This file is in `.gitignore`, so it is never committed.

4. Create `nrts_app`, the limited account the form connects as. In SQL Shell (psql), log in as `postgres` to the `nrts` database and run:

   ```sql
   CREATE ROLE nrts_app LOGIN;
   \password nrts_app
   REVOKE ALL ON DATABASE nrts FROM PUBLIC;
   GRANT CONNECT ON DATABASE nrts TO nrts_app;
   GRANT USAGE ON SCHEMA public TO nrts_app;
   GRANT INSERT ON users TO nrts_app;
   ```

   `\password` asks for the new password without showing it, so it never ends up in the command history. The account can add users but cannot read or change them.

5. Compile and open the Add User form:

   ```powershell
   javac -d out --module-path lib\javafx-sdk-25.0.5.1\lib --add-modules javafx.controls src\UsersForm.java src\PasswordHasher.java
   java --module-path lib\javafx-sdk-25.0.5.1\lib --add-modules javafx.controls --enable-native-access=javafx.graphics -cp "out;lib\postgresql-42.7.14.jar" UsersForm
   ```

The test scripts connect as `postgres` and the form connects as `nrts_app`, both on `localhost:5432`. To use another server, change `host` in the test scripts, or `url` in `UsersForm.saveUser`.

## Author

Nathan Otieno, Bachelor of Science in Computer Science, Catholic University of Eastern Africa

## License

© 2026 Nathan Otieno. All rights reserved. The code is public so it can be read. No permission is given to copy, change or reuse it.
