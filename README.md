# BukaBuku

The customer and admin Swing applications share a local MySQL database (configured for Laragon / HeidiSQL).

## Run locally

Requirements: Java 11 or newer, Maven, and Laragon (MySQL).

1. Start MySQL in Laragon (default port `3306`, user `root`, empty password).

2. Compile and start the application (single Login entry point):

   ```powershell
   javac -encoding UTF-8 -cp ".;mysql-connector-j-8.4.0.jar" Database.java BukaBukuApp.java AdminDashboardApp.java
   java -cp ".;mysql-connector-j-8.4.0.jar" BukaBukuApp
   ```

   Or with Maven:

   ```powershell
   mvn compile exec:java -Dexec.mainClass=BukaBukuApp
   ```

On first startup, the application automatically creates the `tubespbol` database (via `createDatabaseIfNotExist=true`), creates all required tables, seeds the initial book catalog, and creates a default admin account (`Admin123` / `admin123`) if no admin exists yet. Customer accounts are created from the registration screen with role `Pelanggan`. Custom database settings can be supplied with `DB_URL`, `DB_USER`, and `DB_PASSWORD`; defaults match Laragon's local MySQL configuration.
