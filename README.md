# Student Records

An Android application built with Java and Firebase Cloud Firestore for managing student records with real-time updates and full CRUD (Create, Read, Update, Delete) functionality.

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Tech Stack & Architecture](#tech-stack--architecture)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Firebase Setup](#firebase-setup)
- [Building and Running](#building-and-running)
- [Usage Guide](#usage-guide)

---

## Overview

**Student Records** is a lightweight Android management application designed for academic or administrative tracking. It allows users to register, search, update, and remove student information. All records are synchronized in real time with Google Cloud Firestore, providing instant updates across connected devices.

---

## Features

- **Add Student (Create)**: Register new students with Registration Number, Name, Course, and Year of Study (1 to 6). Prevents accidental overwrites of existing records.
- **Find Student (Read)**: Lookup student details using their Registration Number and populate the form fields.
- **Live Real-time List (Read)**: Dynamically updates and displays all stored student records sorted by registration number using Firestore's snapshot listeners.
- **Update Student (Update)**: Modify an existing student's name, course, or year of study.
- **Delete Student (Delete)**: Safely remove student records with a double-check confirmation dialog (`AlertDialog`).
- **Input Validation**: Form checks ensure all fields are filled, valid year limits (1–6) are respected, and registration numbers adhere to formatted inputs.

---

## Tech Stack & Architecture

- **Language**: Java 11
- **Min SDK**: 26 (Android 8.0 Oreo)
- **Target SDK**: 37
- **UI Framework**: Native Android XML Layouts, Material Design Components
- **Database**: Google Cloud Firestore (Firebase Android BoM `35.2.0`)
- **Build System**: Gradle with Kotlin DSL (`.gradle.kts`) & Version Catalog (`libs.versions.toml`)

---

## Project Structure

```text
StudentRecords/
├── app/
│   ├── build.gradle.kts                   # App module build configuration
│   └── src/
│       ├── google-services.json           # Firebase configuration file
│       └── main/
│           ├── AndroidManifest.xml        # App manifest & permissions
│           ├── java/com/example/studentrecords/
│           │   ├── MainActivity.java      # Main activity handling UI & Firestore operations
│           │   └── Student.java           # Data model class for Student entity
│           └── res/
│               └── layout/
│                   └── activity_main.xml  # Main screen layout
├── gradle/
│   └── libs.versions.toml                 # Dependency version catalog
├── build.gradle.kts                       # Top-level build file
└── settings.gradle.kts                    # Project settings
```

---

## Prerequisites

Before setting up the project, ensure you have:

1. **Android Studio** (2024.1 or newer recommended).
2. **JDK 11** or higher configured in Android Studio.
3. An **Android Device** or **Emulator** running Android 8.0 (API Level 26) or higher.
4. A **Google Account** to set up Firebase.

---

## Firebase Setup

This app requires a Firebase project with Cloud Firestore enabled.

1. Go to the [Firebase Console](https://console.firebase.google.com/) and create a new project.
2. Add an **Android Application** to your Firebase project:
   - **Android package name**: `com.example.studentrecords`
3. Download the `google-services.json` file provided by Firebase.
4. Place `google-services.json` into the `app/` directory of this project:
   ```text
   StudentRecords/app/google-services.json
   ```
5. In the Firebase Console, navigate to **Build > Firestore Database** and click **Create database**.
6. Start in **Test mode** (or configure security rules to allow read/write access to the `students` collection):
   ```javascript
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /students/{studentId} {
         allow read, write: if true;
       }
     }
   }
   ```

---

## Building and Running

### Using Android Studio

1. Open Android Studio and select **Open** to import the `StudentRecords` folder.
2. Allow Gradle to sync (`File > Sync Project with Gradle Files`).
3. Select an active emulator or connected physical Android device.
4. Click the **Run** button (`Shift + F10`) or choose `Run > Run 'app'`.

### Using Command Line (Gradle Wrapper)

1. Open a terminal in the root project directory.
2. Build the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
3. Install and run on an attached device/emulator:
   ```bash
   ./gradlew installDebug
   ```

---

## Usage Guide

1. **Adding a Student**:
   - Fill in **Registration No.** (e.g., `CS001-2024`), **Full name**, **Course**, and **Year of study** (1–6).
   - Tap **Add**.

2. **Searching for a Student**:
   - Enter the **Registration No.** in the first field.
   - Tap **Find** to load the student's details into the form.

3. **Updating a Student**:
   - Enter the **Registration No.** of the student to update.
   - Enter updated values for **Full name**, **Course**, or **Year**.
   - Tap **Update**.

4. **Deleting a Student**:
   - Enter the **Registration No.** in the form.
   - Tap **Delete** and confirm the prompt in the alert dialog.
