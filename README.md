# Forge fitness app

Native Android fitness tracker built with Java and XML layouts, with a PHP API and MySQL storage. Features include account registration, six activity types, calorie estimates, goals, workout history, reminders, and foreground GPS route capture.

The interface uses Deep Navy Blue, True Blue, White, and Slate Gray. Logo assets and palette details are in [branding](branding/README.md). The updated assignment report is available in [Word](Forge%20Fitness%20Report.docx) and [PDF](Forge%20Fitness%20Report.pdf), with supporting images in `report-evidence/`.

## Android setup

1. Open `Fitness/` in Android Studio.
2. Use JDK 21 for Gradle and install Android SDK 35. The app supports Android API 24 and later.
3. Let Android Studio generate `Fitness/local.properties` with your SDK location.
4. Start the backend as described below, then build and run the app.

From `Fitness/`, build and run the Java unit tests on Windows:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest
```

On macOS or Linux, use `./gradlew assembleDebug testDebugUnitTest`.

## Backend setup

1. Install PHP 8 with `mysqli`, and MySQL 8.
2. Create a database named `fitness_app` and import `backend/api_endpoints/fitness_app.sql`. The export contains the schema and activity definitions, without saved user accounts or workout records.
3. Copy `backend/api_endpoints/config.example.php` to `backend/api_endpoints/config.local.php` and set your database credentials. The local file is ignored by Git. Environment variables `FITNESS_DB_NAME`, `FITNESS_DB_HOST`, `FITNESS_DB_USER`, and `FITNESS_DB_PASSWORD` can override these values.
4. Run `php backend/migrate_workouts.php` to initialize workout history storage.
5. Serve the backend from the project root:

```powershell
php -S 127.0.0.1:8080 -t backend
```

In another terminal, forward the port for your connected Android emulator or device:

```powershell
adb reverse tcp:8080 tcp:8080
```

The app includes `http://127.0.0.1:8080/api_endpoints/API_endpoint.php` as a fallback endpoint. It also supports Apache on the Android emulator host at `http://10.0.2.2/api_endpoints/API_endpoint.php`. Register an account in the app after importing the clean database.

Run the isolated backend integration checks with a MySQL user permitted to create and drop test databases:

```powershell
php backend/tests/workouts_test.php
```

The checks create a randomly named test database and remove it afterwards.

## Project files

- `Fitness/`: Android source, resources, Gradle configuration, and tests.
- `backend/`: PHP API, database schema, migration, and integration checks.
- `branding/`: Forge Fitness logo assets and colour palette.
- `report-evidence/`: Report screenshots, diagrams, and source excerpts. Interface screenshots use isolated demonstration data.

This assignment retains the original password handling and lacks authenticated sessions. Local HTTP is intended for development; production authentication and transport hardening remain future work.
