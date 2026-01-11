package com.facerecognition.service;

import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.*;
import java.util.*;
import java.util.List;

@Service
public class FaceRecognitionService {
    
    private List<double[]> facesData;
    private List<String> names;
    private ObjectMapper objectMapper;
    
    public FaceRecognitionService() {
        try {
            facesData = new ArrayList<>();
            names = new ArrayList<>();
            objectMapper = new ObjectMapper();
            loadTrainingData();
        } catch (Exception e) {
            System.err.println("Error initializing face recognition service: " + e.getMessage());
        }
    }
    
    public boolean addFaces(String personName) {
        // Simulate face data collection for now
        // In a real implementation, this would use OpenCV to capture face data
        
        try {
            // Generate 100 simulated face data points
            Random random = new Random();
            for (int i = 0; i < 100; i++) {
                double[] faceData = new double[2500]; // 50x50 pixels
                for (int j = 0; j < 2500; j++) {
                    faceData[j] = random.nextDouble() * 255; // Random pixel values
                }
                facesData.add(faceData);
                names.add(personName);
            }
            
            saveTrainingData();
            return true;
        } catch (Exception e) {
            System.err.println("Error adding faces: " + e.getMessage());
            return false;
        }
    }
    
    public String recognizeFace() {
        if (facesData.isEmpty()) {
            return "Unknown";
        }
        
        // Simulate face recognition - return a random known person
        Set<String> uniqueNames = new HashSet<>(names);
        List<String> nameList = new ArrayList<>(uniqueNames);
        
        if (!nameList.isEmpty()) {
            Random random = new Random();
            return nameList.get(random.nextInt(nameList.size()));
        }
        
        return "Unknown";
    }
    
    private void saveTrainingData() {
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdirs();
            }
            
            objectMapper.writeValue(new File("data/faces_data.json"), facesData);
            objectMapper.writeValue(new File("data/names.json"), names);
        } catch (IOException e) {
            System.err.println("Error saving training data: " + e.getMessage());
        }
    }
    
    private void loadTrainingData() {
        try {
            File facesFile = new File("data/faces_data.json");
            File namesFile = new File("data/names.json");
            
            if (facesFile.exists() && namesFile.exists()) {
                facesData = objectMapper.readValue(facesFile, new TypeReference<List<double[]>>() {});
                names = objectMapper.readValue(namesFile, new TypeReference<List<String>>() {});
            }
        } catch (IOException e) {
            System.err.println("Error loading training data: " + e.getMessage());
        }
    }
    
    public boolean hasTrainingData() {
        return !facesData.isEmpty();
    }
    
    public List<String> getRegisteredNames() {
        return new ArrayList<>(new HashSet<>(names));
    }
}