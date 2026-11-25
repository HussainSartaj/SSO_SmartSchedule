 # SSO SmartSchedule

Android app for CUSIT faculty timetable management. Built with Java, XML, Material 3, Room Database, and WorkManager.

## Run
1. Open the `SSO_SmartSchedule` project in Android Studio.
2. Build & Run the `app` configuration (min SDK 24, compile/target SDK 35).
3. Run Unit Tests: `./gradlew testDebugUnitTest`

## Demo Accounts (Seeded on first launch, passwords stored as salted PBKDF2 hashes)
| Role | Email | Password |
|---|---|---|
| Administrator | admin@cusit.edu.pk | admin123 |
| Faculty Member | faculty@cusit.edu.pk | faculty123 |

*Note: Demo data only. Not connected to CUSIT's real SSO.*

---

## Features

### 1. Course, Faculty & Classroom Management (CRUD)
- Complete administrative management screens for Faculty Members, Courses, and Classrooms.
- Add, Edit, Delete records with live Room database updates.

### 2. Automatic Timetable Generator
- Automated constraint-based scheduling engine (`AutoScheduleGenerator`).
- Automatically resolves time slots across Courses, Faculty, Classrooms, and Sections while avoiding conflicts.
- Generates comprehensive scheduling logs and summary reports.

### 3. Timetable Change Requests & Notifications
- Faculty members can request class reschedules or classroom swaps directly within the app.
- Administrators review, approve, or reject requests with admin remarks.
- Automatic schedule updates and in-app notifications upon approval or rejection.

### 4. Smart Offline Assistant
- Offline natural language assistant (`OfflineAssistantEngine`) operating locally on Room database data.
- Answers queries regarding today's schedule, available classrooms, course schedules, and faculty locations without internet.

### 5. Central Backend & Multi-Device Sync
- Simulated central backend client (`CentralBackendClient`) enabling multi-device synchronization.
- Tracks local unsynced changes (`SyncLog`) and syncs with the central server via `SyncManager` and background `SyncWorker` (WorkManager).

---

## Architecture

```
core/        AppExecutors, PasswordHasher, SessionManager, TimeFormat
data/        AppDatabase, DAOs, entities, DatabaseSeeder, ScheduleRepository
data/sync/   CentralBackendClient, SyncManager, SyncWorker
domain/      ConflictDetector, AutoScheduleGenerator, OfflineAssistantEngine
ui/          admin/{ManageFacultyActivity, ManageCoursesActivity, ManageClassroomsActivity}
             assistant/AssistantActivity
             auth/LoginActivity
             generator/AutoGeneratorActivity
             main/MainActivity
             notifications/NotificationsActivity
             requests/ChangeRequestsActivity
             timetable/TimetableActivity
```
