package com.campus.placement.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.campus.placement.model.Company;
import com.campus.placement.repository.CompanyRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class CompanyService {

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Value("${app.registration.require-email-verification:true}")
    private boolean requireEmailVerification;

    public Company register(Company company) {
        company.setPassword(passwordEncoder.encode(company.getPassword()));
        company.setIsVerified(!requireEmailVerification);
        if (requireEmailVerification) {
            company.setVerificationToken(generateVerificationToken());
            company.setTokenExpiryTime(LocalDateTime.now().plusHours(24));
        } else {
            company.setVerificationToken(null);
            company.setTokenExpiryTime(null);
        }
        
        Company savedCompany = companyRepository.save(company);
        
        if (requireEmailVerification) {
            // Send verification email
            emailService.sendVerificationEmail(company.getEmail(), company.getVerificationToken(), company.getName());
        } else {
            // In local demo mode, email verification can be skipped.
            emailService.sendWelcomeEmail(company.getEmail(), company.getName(), "COMPANY");
        }
        
        return savedCompany;
    }

    public Company login(String email, String password) {
        Company company = companyRepository.findByEmail(email);
        
        // Check if company exists, password matches, and email is verified
        if (company != null && 
            passwordEncoder.matches(password, company.getPassword()) && 
            company.getIsVerified()) {
            return company;
        }
        
        return null;
    }

    public Company findByEmail(String email) {
        return companyRepository.findByEmail(email);
    }

    /**
     * Verify company email using token
     */
    public boolean verifyCompanyEmail(String token) {
        Optional<Company> company = companyRepository.findByVerificationToken(token);
        
        if (!company.isPresent()) {
            return false;
        }
        
        Company companyEntity = company.get();
        
        // Check if token has expired
        if (companyEntity.getTokenExpiryTime().isBefore(LocalDateTime.now())) {
            return false;
        }
        
        // Mark email as verified
        companyEntity.setIsVerified(true);
        companyEntity.setVerificationToken(null);
        companyEntity.setTokenExpiryTime(null);
        companyRepository.save(companyEntity);
        
        // Send welcome email
        emailService.sendWelcomeEmail(companyEntity.getEmail(), companyEntity.getName(), "COMPANY");
        
        return true;
    }

    /**
     * Resend verification email
     */
    public void resendVerificationEmail(String email) {
        Company company = companyRepository.findByEmail(email);
        
        if (company == null) {
            throw new RuntimeException("Company not found");
        }
        
        if (company.getIsVerified()) {
            throw new RuntimeException("Email is already verified");
        }
        
        // Generate new verification token
        company.setVerificationToken(generateVerificationToken());
        company.setTokenExpiryTime(LocalDateTime.now().plusHours(24));
        companyRepository.save(company);
        
        // Send verification email
        emailService.sendVerificationEmail(company.getEmail(), company.getVerificationToken(), company.getName());
    }

    private String generateVerificationToken() {
        return UUID.randomUUID().toString();
    }
}
