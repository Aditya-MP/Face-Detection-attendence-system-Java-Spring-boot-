package com.facerecognition.util;

import org.opencv.core.*;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.videoio.VideoCapture;
import org.opencv.highgui.HighGui;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class FaceDataCollector {
    
    static {
        nu.pattern.OpenCV.loadShared();
    }
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter the person's name: ");
        String personName = scanner.nextLine();
        
        FaceDataCollector collector = new FaceDataCollector();
        collector.collectFaceData(personName);
    }
    
    public void collectFaceData(String personName) {
        CascadeClassifier faceDetector = new CascadeClassifier("haarcascade_frontalface_alt.xml");
        VideoCapture camera = new VideoCapture(0);
        
        if (!camera.isOpened()) {
            System.err.println("Error: Could not open camera");
            return;
        }
        
        Mat frame = new Mat();
        MatOfRect faces = new MatOfRect();
        List<double[]> facesData = new ArrayList<>();
        List<String> names = new ArrayList<>();
        
        System.out.println("Collecting face data for " + personName + "...");
        System.out.println("Press 'q' to quit or collect 100 samples");
        
        int count = 0;
        int frameCount = 0;
        
        while (count < 100) {
            camera.read(frame);
            if (frame.empty()) break;
            
            Mat grayFrame = new Mat();
            Imgproc.cvtColor(frame, grayFrame, Imgproc.COLOR_BGR2GRAY);
            
            faceDetector.detectMultiScale(grayFrame, faces);
            Rect[] facesArray = faces.toArray();
            
            for (Rect rect : facesArray) {
                Imgproc.rectangle(frame, rect.tl(), rect.br(), new Scalar(0, 255, 0), 2);
            }
            
            if (facesArray.length > 0 && frameCount % 10 == 0) {
                Rect rect = facesArray[0];
                Mat faceROI = new Mat(grayFrame, rect);
                Mat resizedFace = new Mat();
                Imgproc.resize(faceROI, resizedFace, new Size(50, 50));
                
                double[] faceData = new double[2500];
                resizedFace.get(0, 0, faceData);
                
                facesData.add(faceData);
                names.add(personName);
                count++;
                
                System.out.println("Collected sample " + count + "/100");
            }
            
            HighGui.imshow("Face Collection", frame);
            
            if (HighGui.waitKey(1) == 'q') {
                break;
            }
            
            frameCount++;
        }
        
        camera.release();
        HighGui.destroyAllWindows();
        
        saveFaceData(facesData, names);
        System.out.println("Face data for " + personName + " saved successfully!");
    }
    
    private void saveFaceData(List<double[]> newFacesData, List<String> newNames) {
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdirs();
            }
            
            ObjectMapper objectMapper = new ObjectMapper();
            
            List<double[]> allFacesData = new ArrayList<>();
            List<String> allNames = new ArrayList<>();
            
            File facesFile = new File("data/faces_data.json");
            File namesFile = new File("data/names.json");
            
            if (facesFile.exists() && namesFile.exists()) {
                allFacesData = objectMapper.readValue(facesFile, 
                    objectMapper.getTypeFactory().constructCollectionType(List.class, double[].class));
                allNames = objectMapper.readValue(namesFile, 
                    objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
            }
            
            allFacesData.addAll(newFacesData);
            allNames.addAll(newNames);
            
            objectMapper.writeValue(facesFile, allFacesData);
            objectMapper.writeValue(namesFile, allNames);
            
        } catch (IOException e) {
            System.err.println("Error saving face data: " + e.getMessage());
        }
    }
}