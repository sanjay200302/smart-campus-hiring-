package com.campus.placement.controller;

import com.campus.placement.dto.RegisterRequest;
import com.campus.placement.model.Student;
import com.campus.placement.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @PostMapping("/register")
    public ResponseEntity<Student> register(@Valid @RequestBody RegisterRequest registerRequest) {
        Student student = new Student();
        student.setName(registerRequest.getName());
        student.setEmail(registerRequest.getEmail());
        student.setPassword(registerRequest.getPassword());
        return ResponseEntity.ok(studentService.register(student));
    }

    @PostMapping("/login")
    public ResponseEntity<Student> login(@RequestBody Student loginRequest) {
        Student student = studentService.login(loginRequest.getEmail(), loginRequest.getPassword());
        if (student != null) {
            return ResponseEntity.ok(student);
        }
        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/upload-resume")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<String> uploadResume(@RequestParam("file") MultipartFile file) {
        try {
            String uploadDir = "uploads/resumes/";
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath);

            // Update student's resume path (assuming user is authenticated)
            // For simplicity, we'll assume the user ID is passed or retrieved from security context
            return ResponseEntity.ok("Resume uploaded successfully: " + fileName);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Failed to upload resume");
        }
    }
}
