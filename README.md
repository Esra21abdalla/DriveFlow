# Drive Flow

### Driving School Management — Made Simple.

**Drive Flow** is an Android application designed to simplify the management of driving schools by connecting administrators, instructors, and students through one organized platform.

The project aims to make everyday driving school operations easier, from student registration and instructor assignment to lesson scheduling and progress tracking.

---

## Overview

Drive Flow provides a role-based experience for three types of users:

- **Administrators:** Manage instructors, register teachers, and monitor school statistics.
- **Instructors:** View assigned students, schedule lessons, and manage lesson status.
- **Students:** View their instructor, track remaining lessons, and follow their lesson schedule.

## Features

### User Management
- Role-based login for administrators, instructors, and students.
- Student registration.
- Instructor registration and management.
- Assign students to instructors.

### Lesson Management
- Schedule driving lessons.
- View upcoming lessons.
- Postpone scheduled lessons.
- Cancel lessons according to scheduling rules.
- Mark lessons as completed.
- Automatically update the student's remaining lesson balance.

### Dashboard
- Separate interfaces for each user role.
- Administrator statistics.
- Student lesson balance and schedule.
- Instructor student management.

## Screenshots

*Screenshots will be added as the application interface evolves.*

## Tech Stack

| Technology | Purpose |
|---|---|
| Java | Android application development |
| XML | User interface layouts |
| SQLite | Local database |
| Android SDK | Android platform |
| Gradle | Build automation |
| Git & GitHub | Version control |

## Project Structure

```text
DriveFlow/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/driveflow/app/
│           │   ├── AdminActivity.java
│           │   ├── LoginActivity.java
│           │   ├── SplashActivity.java
│           │   ├── StudentActivity.java
│           │   ├── TeacherActivity.java
│           │   └── DatabaseHelper.java
│           │
│           ├── res/
│           │   ├── drawable/
│           │   ├── layout/
│           │   ├── mipmap-anydpi-v26/
│           │   └── values/
│           │
│           └── AndroidManifest.xml
│
├── gradle/
├── build.gradle
├── settings.gradle
└── README.md
```

## Getting Started

### Requirements
- Java Development Kit (JDK)
- Android SDK
- Gradle (the project includes a Gradle Wrapper)
- Visual Studio Code or Android Studio

### Run the Project

1. Clone the repository:

```bash
git clone https://github.com/Esra21abdalla/DriveFlow.git
```

2. Open the project directory:

```bash
cd DriveFlow
```

3. Build the application:

```bash
./gradlew assembleDebug
```

On Windows PowerShell, use:

```powershell
.\gradlew.bat assembleDebug
```

4. Install it on a connected Android device:

```powershell
.\gradlew.bat installDebug
```

## Demo Account

The initial database setup creates a default administrator account:

| Field | Value |
|---|---|
| Phone | `0900000000` |
| Password | `Admin@123` |
| Role | Administrator |

*For development and demonstration purposes only. Change these credentials before any real-world deployment.*

## Current Development Status

**Status: In Development**

The current version uses a local SQLite database and provides the core workflows for administrators, instructors, and students.

Future improvements may include:

- Cloud-based database and backend integration.
- Push notifications and lesson reminders.
- School information and announcements.
- Photo and event management.
- Improved authentication and data security.

## Project Vision

Drive Flow is being developed with the goal of creating a flexible management solution for driving schools.

The long-term vision is to support independent school deployments, allowing each school to have its own identity, data, and configuration.

---

**Built with care, one feature at a time.**

*Drive Flow — Every lesson moves you forward.*