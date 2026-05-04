package com.campus.placement.controller;

import com.campus.placement.model.Application;
import com.campus.placement.model.Job;
import com.campus.placement.model.Student;
import com.campus.placement.service.ApplicationService;
import com.campus.placement.service.JobService;
import com.campus.placement.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "*")
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private JobService jobService;

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Application> apply(@RequestParam Long jobId, Authentication authentication) {
        Student student = studentService.findByEmail(authentication.getName());
        Job job = jobService.getAllJobs().stream().filter(j -> j.getId().equals(jobId)).findFirst().orElse(null);
        if (job == null) {
            return ResponseEntity.badRequest().build();
        }
        Application application = new Application();
        application.setStudent(student);
        application.setJob(job);
        application.setStatus("APPLIED");
        return ResponseEntity.ok(applicationService.applyForJob(application));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Application>> getAllApplications() {
        return ResponseEntity.ok(applicationService.getAllApplications());
    }

    @GetMapping("/student")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<Application>> getByStudent(Authentication authentication) {
        Student student = studentService.findByEmail(authentication.getName());
        return ResponseEntity.ok(applicationService.getApplicationsByStudent(student.getId()));
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public ResponseEntity<List<Application>> getByJob(@PathVariable Long jobId) {
        return ResponseEntity.ok(applicationService.getApplicationsByJob(jobId));
    }
}