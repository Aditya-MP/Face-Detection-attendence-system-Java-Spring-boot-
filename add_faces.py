import cv2
import pickle
import numpy as np
import os

def add_faces():
    # Initialize camera
    video = cv2.VideoCapture(0)
    detector = cv2.CascadeClassifier(cv2.data.haarcascades + 'haarcascade_frontalface_default.xml')
    
    # Get person's name
    name = input("Enter the person's name: ")
    
    faces_data = []
    i = 0
    
    print(f"Collecting face data for {name}...")
    print("Press 'q' to quit or collect 100 samples")
    
    while True:
        ret, frame = video.read()
        if not ret:
            break
            
        gray = cv2.cvtColor(frame, cv2.COLOR_BGR2GRAY)
        faces = detector.detectMultiScale(gray, 1.3, 5)
        
        for (x, y, w, h) in faces:
            cv2.rectangle(frame, (x, y), (x+w, y+h), (50, 50, 255), 1)
            face = frame[y:y+h, x:x+w]
            resized_face = cv2.resize(face, (50, 50))
            
            if len(faces_data) <= 100 and i % 10 == 0:
                faces_data.append(resized_face)
            i += 1
            
        cv2.imshow('Frame', frame)
        
        if cv2.waitKey(1) & 0xFF == ord('q') or len(faces_data) >= 100:
            break
    
    video.release()
    cv2.destroyAllWindows()
    
    # Convert to numpy array and flatten
    faces_data = np.asarray(faces_data)
    faces_data = faces_data.reshape(100, -1)
    
    # Create data directory if it doesn't exist
    if not os.path.exists('data/'):
        os.makedirs('data/')
    
    # Load existing data or create new
    if 'names.pkl' not in os.listdir('data/'):
        names = [name] * 100
        with open('data/names.pkl', 'wb') as f:
            pickle.dump(names, f)
    else:
        with open('data/names.pkl', 'rb') as f:
            names = pickle.load(f)
        names = names + [name] * 100
        with open('data/names.pkl', 'wb') as f:
            pickle.dump(names, f)
    
    if 'faces_data.pkl' not in os.listdir('data/'):
        with open('data/faces_data.pkl', 'wb') as f:
            pickle.dump(faces_data, f)
    else:
        with open('data/faces_data.pkl', 'rb') as f:
            faces = pickle.load(f)
        faces = np.append(faces, faces_data, axis=0)
        with open('data/faces_data.pkl', 'wb') as f:
            pickle.dump(faces, f)
    
    print(f"Face data for {name} saved successfully!")

if __name__ == "__main__":
    add_faces()