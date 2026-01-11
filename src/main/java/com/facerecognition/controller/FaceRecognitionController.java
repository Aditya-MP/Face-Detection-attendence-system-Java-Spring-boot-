package com.facerecognition.controller;

import com.facerecognition.service.AttendanceService;
import com.facerecognition.service.FaceRecognitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Controller
public class FaceRecognitionController {
    
    @Autowired
    private FaceRecognitionService faceRecognitionService;
    
    @Autowired
    private AttendanceService attendanceService;
    
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("hasTrainingData", faceRecognitionService.hasTrainingData());
        return "index";
    }
    
    @GetMapping("/add-faces")
    public String addFacesPage() {
        return "add-faces";
    }
    
    @PostMapping("/add-faces")
    @ResponseBody
    public Map<String, Object> addFaces(@RequestParam String name) {
        boolean success = faceRecognitionService.addFaces(name);
        return Map.of("success", success, "message", 
            success ? "Face data added successfully!" : "Failed to add face data");
    }
    
    @GetMapping("/take-attendance")
    public String takeAttendancePage(Model model) {
        model.addAttribute("hasTrainingData", faceRecognitionService.hasTrainingData());
        return "take-attendance";
    }
    
    @PostMapping("/save-attendance")
    @ResponseBody
    public Map<String, Object> saveAttendance(@RequestParam String name) {
        attendanceService.saveAttendance(name);
        return Map.of("success", true, "message", "Attendance saved successfully!");
    }
    
    @PostMapping("/recognize-face")
    @ResponseBody
    public Map<String, Object> recognizeFace() {
        String recognizedName = faceRecognitionService.recognizeFace();
        return Map.of("success", true, "name", recognizedName);
    }
    
    @GetMapping("/view-attendance")
    public String viewAttendancePage(Model model) {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        List<String> availableDates = attendanceService.getAvailableDates();
        List<Map<String, String>> todayAttendance = attendanceService.getAttendance(today);
        
        model.addAttribute("availableDates", availableDates);
        model.addAttribute("selectedDate", today);
        model.addAttribute("attendanceRecords", todayAttendance);
        
        return "view-attendance";
    }
    
    @GetMapping("/view-attendance/{date}")
    public String viewAttendanceByDate(@PathVariable String date, Model model) {
        List<String> availableDates = attendanceService.getAvailableDates();
        List<Map<String, String>> attendanceRecords = attendanceService.getAttendance(date);
        
        model.addAttribute("availableDates", availableDates);
        model.addAttribute("selectedDate", date);
        model.addAttribute("attendanceRecords", attendanceRecords);
        
        return "view-attendance";
    }
}