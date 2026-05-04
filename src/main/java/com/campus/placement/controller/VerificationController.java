package com.campus.placement.controller;

import com.campus.placement.service.StudentService;
import com.campus.placement.service.CompanyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/verify")
@CrossOrigin(origins = "*")
public class VerificationController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private CompanyService companyService;

    /**
     * Verify student email
     */
    @GetMapping("/student")
    public ResponseEntity<String> verifyStudentEmail(@RequestParam String token) {
        try {
            boolean verified = studentService.verifyStudentEmail(token);
            if (verified) {
                return ResponseEntity.ok("Email verified successfully! You can now login.");
            } else {
                return ResponseEntity.badRequest().body("Invalid or expired verification token");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Verification failed: " + e.getMessage());
        }
    }

    /**
     * Verify company email
     */
    @GetMapping("/company")
    public ResponseEntity<String> verifyCompanyEmail(@RequestParam String token) {
        try {
            boolean verified = companyService.verifyCompanyEmail(token);
            if (verified) {
                return ResponseEntity.ok("Email verified successfully! You can now login.");
            } else {
                return ResponseEntity.badRequest().body("Invalid or expired verification token");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Verification failed: " + e.getMessage());
        }
    }

    /**
     * Resend verification email
     */
    @PostMapping("/resend")
    public ResponseEntity<String> resendVerificationEmail(@RequestParam String email, @RequestParam String type) {
        try {
            if ("student".equalsIgnoreCase(type)) {
                studentService.resendVerificationEmail(email);
            } else if ("company".equalsIgnoreCase(type)) {
                companyService.resendVerificationEmail(email);
            }
            return ResponseEntity.ok("Verification email sent. Please check your inbox.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to resend verification email: " + e.getMessage());
        }
    }
}
