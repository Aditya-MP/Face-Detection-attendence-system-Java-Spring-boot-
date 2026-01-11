# Face Recognition Attendance System

A real-time face recognition system built with Streamlit for automated attendance tracking using computer vision and machine learning.

## Features

- **Real-time Face Detection**: Uses OpenCV's Haar Cascade classifier for accurate face detection
- **Face Recognition**: KNN-based machine learning model for person identification
- **Attendance Management**: Automatic attendance logging with timestamps
- **Web Interface**: User-friendly Streamlit web application
- **Data Persistence**: CSV-based attendance records with date organization
- **Live Camera Feed**: Real-time video processing for face recognition

## Prerequisites

- Python 3.7 or higher
- Webcam/Camera access
- Windows/Linux/macOS

## Installation

1. **Clone or download the project**
   ```bash
   cd face-detection
   ```

2. **Install required packages**
   ```bash
   pip install streamlit opencv-python pandas numpy scikit-learn
   ```

## Setup

1. **Add face data for recognition**
   ```bash
   python add_faces.py
   ```
   - Enter the person's name when prompted
   - Look at the camera and let it collect 100 face samples
   - Press 'q' to finish early if needed

2. **Repeat step 1 for each person** you want to add to the system

## Usage

1. **Start the application**
   ```bash
   streamlit run app.py
   ```

2. **Access the web interface**
   - Open your browser and go to `http://localhost:8501`
   - The application will automatically open in your default browser

3. **Take Attendance**
   - Select "Take Attendance" from the sidebar menu
   - Click "📷 Start Camera" to begin face recognition
   - Position your face in front of the camera
   - Confirm attendance when your name is recognized
   - Click "⏹ Stop Camera" when finished

4. **View Attendance Records**
   - Select "View Attendance" from the sidebar menu
   - Choose a date to view attendance records
   - Records are automatically saved as CSV files

## Project Structure

```
face-detection/
├── app.py                 # Main Streamlit application
├── add_faces.py          # Script to add new faces to the system
├── data/                 # Training data storage
│   ├── faces_data.pkl    # Face feature data
│   └── names.pkl         # Associated names
├── Attendance/           # Attendance records
│   └── Attendance_DD-MM-YYYY.csv
└── README.md            # Project documentation
```

## Technical Details

- **Face Detection**: Haar Cascade Classifier (OpenCV)
- **Face Recognition**: K-Nearest Neighbors (KNN) algorithm
- **Image Processing**: 50x50 pixel face normalization
- **Data Storage**: Pickle files for model data, CSV for attendance
- **Framework**: Streamlit for web interface

## Troubleshooting

**Camera not working:**
- Ensure your camera is not being used by another application
- Check camera permissions in your system settings

**Recognition accuracy issues:**
- Add more face samples using `add_faces.py`
- Ensure good lighting conditions
- Position face clearly in front of camera

**Missing training data error:**
- Run `python add_faces.py` to add face data before using the system

## Requirements

```
streamlit>=1.28.0
opencv-python>=4.8.0
pandas>=2.0.0
numpy>=1.24.0
scikit-learn>=1.3.0
```

## License

This project is open source and available under the MIT License.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

## Support

For issues and questions, please create an issue in the project repository.