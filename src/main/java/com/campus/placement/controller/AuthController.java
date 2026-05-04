package com.campus.placement.controller;

import com.campus.placement.dto.LoginRequest;
import com.campus.placement.dto.LoginResponse;
import com.campus.placement.model.Company;
import com.campus.placement.model.Student;
import com.campus.placement.security.JwtUtils;
import com.campus.placement.security.UserPrincipal;
import com.campus.placement.service.CompanyService;
import com.campus.placement.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private StudentService studentService;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserPrincipal userDetails = (UserPrincipal) authentication.getPrincipal();

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken(jwt);
        loginResponse.setId(userDetails.getId());
        loginResponse.setEmail(userDetails.getUsername());
        loginResponse.setRole(userDetails.getRole());

        // Get name based on role
        if (userDetails.getRole().name().equals("STUDENT")) {
            Student student = studentService.findByEmail(userDetails.getUsername());
            loginResponse.setName(student.getName());
        } else if (userDetails.getRole().name().equals("COMPANY")) {
            Company company = companyService.findByEmail(userDetails.getUsername());
            loginResponse.setName(company.getName());
        }

        return ResponseEntity.ok(loginResponse);
    }
}