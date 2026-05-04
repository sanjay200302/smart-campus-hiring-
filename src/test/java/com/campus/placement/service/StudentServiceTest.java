package com.campus.placement.service;

import com.campus.placement.model.Student;
import com.campus.placement.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("Student Service Unit Tests")
@SuppressWarnings("null")
public class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private StudentService studentService;

    private Student testStudent;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        testStudent = new Student();
        testStudent.setId(1L);
        testStudent.setName("John Doe");
        testStudent.setEmail("john@example.com");
        testStudent.setPassword("password123");
        testStudent.setIsVerified(false);
    }

    @Test
    @DisplayName("Should register a student successfully")
    void testRegisterStudent() {
        when(passwordEncoder.encode("password123")).thenReturn("encoded_password");
        when(studentRepository.save(any(Student.class))).thenReturn(testStudent);

        Student result = studentService.register(testStudent);

        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals("john@example.com", result.getEmail());
        assertFalse(result.getIsVerified());
        assertNotNull(result.getVerificationToken());
        
        verify(studentRepository, times(1)).save(any(Student.class));
        verify(emailService, times(1)).sendVerificationEmail(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Should login student if password matches and email is verified")
    void testLoginStudentSuccess() {
        testStudent.setIsVerified(true);
        testStudent.setPassword("encoded_password");
        
        when(studentRepository.findByEmail("john@example.com")).thenReturn(testStudent);
        when(passwordEncoder.matches("password123", "encoded_password")).thenReturn(true);

        Student result = studentService.login("john@example.com", "password123");

        assertNotNull(result);
        assertEquals("john@example.com", result.getEmail());
    }

    @Test
    @DisplayName("Should fail login if email not verified")
    void testLoginStudentUnverifiedEmail() {
        testStudent.setPassword("encoded_password");
        testStudent.setIsVerified(false);
        
        when(studentRepository.findByEmail("john@example.com")).thenReturn(testStudent);
        when(passwordEncoder.matches("password123", "encoded_password")).thenReturn(true);

        Student result = studentService.login("john@example.com", "password123");

        assertNull(result);
    }

    @Test
    @DisplayName("Should find student by email")
    void testFindByEmail() {
        when(studentRepository.findByEmail("john@example.com")).thenReturn(testStudent);

        Student result = studentService.findByEmail("john@example.com");

        assertNotNull(result);
        assertEquals("john@example.com", result.getEmail());
    }
}
