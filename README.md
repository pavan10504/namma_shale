# Namma-Shaale Inventory
**Android App Development using GenAI**

## Problem Statement
Primary/Secondary schools receive sports kits, lab equipment, and tablets, but there is no easy way to track their "Health." Often, a broken tablet or a lost football is only discovered months later. There is no simple way for a teacher to audit the school's assets.

Namma-Shaale Inventory is a "Digital Asset Auditor." It is a simplified asset management tool. Teachers can "Scan" or "Tag" every item in the school. It tracks the "Condition" (Working, Broken, Needs Repair). It ensures that every government-funded resource is used and maintained properly.

## Features
- **Asset Register**: Add items (e.g., "Football"), Serial Numbers, and Photos.
- **Condition Update**: Monthly "Health Check" – Green/Yellow/Red status for assets.
- **Issue Log**: Log missing items or incidents (e.g., "Football lost during match") with a date and reason.
- **Repair Request**: Generate a list of items that need the School Development and Monitoring Committee's (SDMC) attention.
- **Summary Report**: Generate a simple summary report that can be shared.

## Tech Stack
- **Platform**: Android
- **UI**: Jetpack Compose
- **Database**: Room DB (stores full asset list and history of health checks)
- **Camera**: CameraX (documents the condition of high-value items)
- **Language**: Kotlin

## Installation Steps
1. Clone the repository:
   ```bash
   git clone https://github.com/pavan10504/namma_shale.git
   ```
2. Open the project in Android Studio.
3. Sync project with Gradle files.
4. Set up an Android Emulator or connect a physical device.

## Run Command
- Build and run the app from Android Studio using the Run button, or run the following command in terminal:
  ```bash
  ./gradlew assembleDebug
  ```

## Folder Structure
```
namma_shale/
├── app/                  # Main Android application module
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/     # Kotlin source code files
│   │   │   └── res/      # UI resources, layouts, strings, etc.
│   └── build.gradle.kts  # App-level build configurations
├── gradle/               # Gradle wrapper files
├── build.gradle.kts      # Project-level build configurations
└── README.md             # Project documentation
```

## Future Improvements
- Barcode/QR Code scanning for quick asset tagging.
- Cloud syncing and backup for school data.
- User roles (e.g., Admin, Teacher) with different access levels.
- Push notifications to remind teachers of the Monthly Health Check.
