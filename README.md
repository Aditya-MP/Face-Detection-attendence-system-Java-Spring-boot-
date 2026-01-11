# Java Face Recognition Attendance System

A Spring Boot web application for automated attendance tracking using face recognition technology.

## Quick Start

1. **Run the application:**
   ```
   .\run.bat
   ```

2. **Access the web interface:**
   ```
   http://localhost:8080
   ```

## Requirements

- Java 11 or higher
- Web browser with camera access

## Features

- **Add Faces** - Register new people in the system
- **Take Attendance** - Real-time face recognition with photo confirmation
- **View Records** - Browse attendance history by date
- **Auto Navigation** - Seamless user experience with back buttons
- **CSV Export** - Attendance data saved in CSV format

## How It Works

1. **Add Face**: Enter name → Capture face samples → Auto-redirect to home
2. **Take Attendance**: Start camera → Face detected → Show captured photo → Confirm → Save attendance
3. **View Records**: Select date → View attendance table

## Technology Stack

- **Backend**: Spring Boot 2.7.0
- **Frontend**: Thymeleaf + Bootstrap 5
- **Computer Vision**: OpenCV 4.5.1
- **Data**: CSV files, JSON processing
- **Build Tool**: Maven

## Project Structure

```
src/main/java/com/facerecognition/
├── FaceRecognitionApplication.java    # Main application
├── controller/                        # Web controllers
├── service/                          # Business logic
└── util/                            # Utilities

src/main/resources/templates/
├── index.html                       # Home page
├── add-faces.html                   # Add new faces
├── take-attendance.html             # Take attendance
└── view-attendance.html             # View records
```

## Manual Setup (Alternative)

If `run.bat` doesn't work:

```bash
mvn clean compile
mvn spring-boot:run
```

---

**Built with ❤️ using Spring Boot and OpenCV**