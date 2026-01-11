import streamlit as st
import cv2
import pandas as pd
import numpy as np
import pickle
import os
from datetime import datetime
from sklearn.neighbors import KNeighborsClassifier

# Initialize session state
if 'camera_on' not in st.session_state:
    st.session_state.camera_on = False
if 'captured_frame' not in st.session_state:
    st.session_state.captured_frame = None
if 'recognized_name' not in st.session_state:
    st.session_state.recognized_name = None

# Load face recognition model and data
@st.cache_resource
def load_model():
    try:
        # Verify data directory exists
        if not os.path.exists('data'):
            os.makedirs('data', exist_ok=True)
            st.error("Data directory not found! Created empty directory. Please run add_faces.py first.")
            return None
            
        # Verify files exist
        if not os.path.exists('data/names.pkl') or not os.path.exists('data/faces_data.pkl'):
            st.error("Training data files not found! Run add_faces.py first.")
            return None
            
        with open('data/names.pkl', 'rb') as f:
            labels = pickle.load(f)
        with open('data/faces_data.pkl', 'rb') as f:
            faces = pickle.load(f)
            
        if len(labels) == 0 or len(faces) == 0:
            st.error("Training data is empty! Run add_faces.py first.")
            return None
            
        knn = KNeighborsClassifier(n_neighbors=5)
        knn.fit(faces, labels)
        return knn
    except Exception as e:
        st.error(f"Error loading model: {str(e)}")
        return None

knn_model = load_model()

def main():
    st.title("Face Recognition Attendance System")
    
    # Create required directories if they don't exist
    os.makedirs("Attendance", exist_ok=True)
    
    # Sidebar menu
    menu = st.sidebar.selectbox("Menu", ["View Attendance", "Take Attendance"])
    
    if menu == "View Attendance":
        view_attendance()
    else:
        take_attendance()

def view_attendance():
    st.header("View Attendance Records")
    date = st.date_input("Select date", datetime.now())
    date_str = date.strftime("%d-%m-%Y")
    
    try:
        df = pd.read_csv(f"Attendance/Attendance_{date_str}.csv")
        if not df.empty:
            st.dataframe(df.style.highlight_max(axis=0))
        else:
            st.warning(f"No attendance records found for {date_str}")
    except FileNotFoundError:
        st.warning(f"No attendance records found for {date_str}")

def take_attendance():
    st.header("Take Attendance")
    
    if knn_model is None:
        st.error("Face recognition model not loaded. Please train the system first.")
        return
    
    # Camera controls
    col1, col2 = st.columns(2)
    with col1:
        if st.button("📷 Start Camera"):
            st.session_state.camera_on = True
    with col2:
        if st.button("⏹ Stop Camera"):
            st.session_state.camera_on = False
            st.session_state.captured_frame = None
            st.session_state.recognized_name = None
    
    # Camera feed section
    if st.session_state.camera_on:
        try:
            video = cv2.VideoCapture(0)
            if not video.isOpened():
                st.error("Failed to access camera")
                return
            
            # Use OpenCV's built-in cascade classifier
            detector = cv2.CascadeClassifier(
                cv2.data.haarcascades + 'haarcascade_frontalface_default.xml'
            )
            
            frame_placeholder = st.empty()
            
            while st.session_state.camera_on and not st.session_state.recognized_name:
                ret, frame = video.read()
                if not ret:
                    st.error("Failed to capture frame")
                    break
                
                # Detect faces
                gray = cv2.cvtColor(frame, cv2.COLOR_BGR2GRAY)
                faces = detector.detectMultiScale(gray, 1.3, 5)
                
                if len(faces) > 0:
                    (x, y, w, h) = faces[0]
                    cv2.rectangle(frame, (x,y), (x+w,y+h), (0,255,0), 2)
                    
                    # Process face
                    face_roi = frame[y:y+h, x:x+w]
                    resized_face = cv2.resize(face_roi, (50, 50)).flatten().reshape(1, -1)
                    
                    # Recognize face
                    try:
                        name = knn_model.predict(resized_face)[0]
                        st.session_state.recognized_name = name
                        st.session_state.captured_frame = cv2.resize(face_roi, (300, 300))
                    except Exception as e:
                        st.error(f"Recognition error: {str(e)}")
                        break
                
                # Show live feed
                frame_placeholder.image(frame, channels="BGR")
            
            video.release()
        except Exception as e:
            st.error(f"Camera error: {str(e)}")
    
    # Recognition results
    if st.session_state.recognized_name:
        st.subheader("Recognition Results")
        
        col1, col2 = st.columns([1, 2])
        with col1:
            st.image(st.session_state.captured_frame, 
                   caption="Detected Face", 
                   width=300)
        
        with col2:
            st.markdown(f"### Recognized: {st.session_state.recognized_name}")
            if st.button("✅ Confirm Attendance"):
                save_attendance()
                st.success("Attendance saved successfully!")
                st.session_state.recognized_name = None
                st.session_state.captured_frame = None
            
            if st.button("🔄 Retry Recognition"):
                st.session_state.recognized_name = None
                st.session_state.captured_frame = None

def save_attendance():
    date = datetime.now().strftime("%d-%m-%Y")
    time_str = datetime.now().strftime("%H:%M:%S")
    
    entry = {
        "Name": st.session_state.recognized_name,
        "Time": time_str
    }
    
    file_path = f"Attendance/Attendance_{date}.csv"
    file_exists = os.path.exists(file_path)
    
    try:
        df = pd.DataFrame([entry])
        df.to_csv(
            file_path,
            mode='a',
            header=not file_exists,
            index=False
        )
    except Exception as e:
        st.error(f"Failed to save attendance: {str(e)}")

if __name__ == "__main__":
    main()