# SatelliteTracker

A simple Android application built with Kotlin that tracks satellites using TLE (Two-Line Element) data.

> [!NOTE]
> **Context & Background**
> - **OQ Technology Internship:** This project was originally developed as a technical assignment to obtain an internship at **OQ Technology**.
> - **NDA Notice:** Due to a Non-Disclosure Agreement (NDA), the full codebase and proprietary work developed during my internship at OQ Technology cannot be shared publicly.
> - **Recruitment Purpose:** This repository is publicly available to showcase my software engineering skills, architectural practices, and domain knowledge (Kotlin, Jetpack Compose, MVVM, Orekit, Room DB) to prospective recruiters.
> - **Job Search:** I am currently actively seeking new job opportunities!

## Features

- **TLE Input:** Paste TLE data manually or load from text files
- **Satellite Position:** Calculate current satellite position (latitude, longitude, altitude)
- **Local Database:** Store TLE history using Room database
- **Simple UI:** Clean, single-screen interface built with Jetpack Compose

## How to Run

1. Clone the repository
2. Open the project in Android Studio
3. Build and run on device or emulator (API 24+)

## Usage

- **Manual Input:** Paste TLE data in the text field (3 lines: name, line1, line2)
- **File Input:** Use "Load from File" button to import TLE from text files
- **Calculate:** Press "Calculate Position" to get current satellite coordinates
- **History:** View previously calculated satellites in the History tab

### Example TLE Format

ISS (ZARYA)
1 25544U 98067A 20344.91667824 .00001264 00000-0 29621-4 0 9991
2 25544 51.6441 178.2009 0001337 98.0270 23.1311 15.49372948256353


## Libraries Used

- Jetpack Compose: Modern UI toolkit
- Room Database: Local data persistence
- Orekit: Professional orbital mechanics library for satellite calculations
- Hipparchus: Mathematical library (dependency of Orekit)
- Material Design 3: UI components and theming

## Architecture

- **MVVM Pattern:** Clean separation of concerns
- **Repository Pattern:** Data access abstraction
- **Single Activity:** Modern Android architecture

## Technical Details

- Target SDK: 36
- Minimum SDK: 24
- Language: Kotlin
- Database: Room (SQLite)

## Trade-offs and Assumptions

- Simplified UI: Single screen design for simplicity
- Basic Error Handling: Simple toast messages for errors
- No Real-time Updates: Manual calculation trigger only
- Storage: Local Room database only (no cloud sync)
- Permissions: Basic file access permission handling
- Orekit Library: Uses Orekit for precise satellite calculations with fallback

## Future Improvements

- Map integration
- Next pass predictions
- Background notifications
