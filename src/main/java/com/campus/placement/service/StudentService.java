package com.campus.placement.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.campus.placement.model.Student;
import com.campus.placement.repository.StudentRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Value("${app.registration.require-email-verification:true}")
    private boolean requireEmailVerification;

    public Student register(Student student) {
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        student.setIsVerified(!requireEmailVerification);
        if (requireEmailVerification) {
            student.setVerificationToken(generateVerificationToken());
            student.setTokenExpiryTime(LocalDateTime.now().plusHours(24));
        } else {
            student.setVerificationToken(null);
            student.setTokenExpiryTime(null);
        }
        
        Student savedStudent = studentRepository.save(student);
        
        if (requireEmailVerification) {
            // Send verification email
            emailService.sendVerificationEmail(student.getEmail(), student.getVerificationToken(), student.getName());
        } else {
            // In local demo mode, email verification can be skipped.
            emailService.sendWelcomeEmail(student.getEmail(), student.getName(), "STUDENT");
        }
        
        return savedStudent;
    }

    public Student login(String email, String password) {
        Student student = studentRepository.findByEmail(email);
        
        // Check if student exists, password matches, and email is verified
        if (student != null && 
            passwordEncoder.matches(password, student.getPassword()) && 
            student.getIsVerified()) {
            return student;
        }
        
        return null;
    }

    public Student findByEmail(String email) {
        return studentRepository.findByEmail(email);
    }

    /**
     * Verify student email using token
     */
    public boolean verifyStudentEmail(String token) {
        Optional<Student> student = studentRepository.findByVerificationToken(token);
        
        if (!student.isPresent()) {
            return false;
        }
        
        Student studentEntity = student.get();
        
        // Check if token has expired
        if (studentEntity.getTokenExpiryTime().isBefore(LocalDateTime.now())) {
            return false;
        }
        
        // Mark email as verified
        studentEntity.setIsVerified(true);
        studentEntity.setVerificationToken(null);
        studentEntity.setTokenExpiryTime(null);
        studentRepository.save(studentEntity);
        
        // Send welcome email
        emailService.sendWelcomeEmail(studentEntity.getEmail(), studentEntity.getName(), "STUDENT");
        
        return true;
    }

    /**
     * Resend verification email
     */
    public void resendVerificationEmail(String email) {
        Student student = studentRepository.findByEmail(email);
        
        if (student == null) {
            throw new RuntimeException("Student not found");
        }
        
        if (student.getIsVerified()) {
            throw new RuntimeException("Email is already verified");
        }
        
        // Generate new verification token
        student.setVerificationToken(generateVerificationToken());
        student.setTokenExpiryTime(LocalDateTime.now().plusHours(24));
        studentRepository.save(student);
        
        // Send verification email
        emailService.sendVerificationEmail(student.getEmail(), student.getVerificationToken(), student.getName());
    }

    private String generateVerificationToken() {
        return UUID.randomUUID().toString();
    }
}
