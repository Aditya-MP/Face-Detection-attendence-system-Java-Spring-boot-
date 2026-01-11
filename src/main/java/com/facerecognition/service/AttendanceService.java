package com.facerecognition.service;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class AttendanceService {
    
    private static final String ATTENDANCE_DIR = "Attendance";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    
    public AttendanceService() {
        File dir = new File(ATTENDANCE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
    
    public void saveAttendance(String name) {
        String date = LocalDate.now().format(DATE_FORMATTER);
        String time = LocalTime.now().format(TIME_FORMATTER);
        String fileName = ATTENDANCE_DIR + "/Attendance_" + date + ".csv";
        
        try {
            File file = new File(fileName);
            boolean fileExists = file.exists();
            
            FileWriter fileWriter = new FileWriter(file, true);
            CSVWriter csvWriter = new CSVWriter(fileWriter);
            
            if (!fileExists) {
                csvWriter.writeNext(new String[]{"Name", "Time"});
            }
            
            csvWriter.writeNext(new String[]{name, time});
            csvWriter.close();
            fileWriter.close();
            
        } catch (IOException e) {
            System.err.println("Error saving attendance: " + e.getMessage());
        }
    }
    
    public List<Map<String, String>> getAttendance(String date) {
        List<Map<String, String>> attendanceList = new ArrayList<>();
        String fileName = ATTENDANCE_DIR + "/Attendance_" + date + ".csv";
        
        try {
            File file = new File(fileName);
            if (!file.exists()) {
                return attendanceList;
            }
            
            FileReader fileReader = new FileReader(file);
            CSVReader csvReader = new CSVReader(fileReader);
            
            String[] headers = csvReader.readNext(); // Skip header
            String[] record;
            
            while ((record = csvReader.readNext()) != null) {
                Map<String, String> attendanceRecord = new HashMap<>();
                attendanceRecord.put("Name", record[0]);
                attendanceRecord.put("Time", record[1]);
                attendanceList.add(attendanceRecord);
            }
            
            csvReader.close();
            fileReader.close();
            
        } catch (IOException | com.opencsv.exceptions.CsvValidationException e) {
            System.err.println("Error reading attendance: " + e.getMessage());
        }
        
        return attendanceList;
    }
    
    public List<String> getAvailableDates() {
        List<String> dates = new ArrayList<>();
        File dir = new File(ATTENDANCE_DIR);
        
        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles((d, name) -> name.startsWith("Attendance_") && name.endsWith(".csv"));
            if (files != null) {
                for (File file : files) {
                    String fileName = file.getName();
                    String date = fileName.substring(11, fileName.length() - 4); // Remove "Attendance_" and ".csv"
                    dates.add(date);
                }
            }
        }
        
        dates.sort(Collections.reverseOrder());
        return dates;
    }
}