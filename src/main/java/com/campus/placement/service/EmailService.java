package com.campus.placement.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${mail.from}")
    private String mailFrom;

    @Value("${app.name}")
    private String appName;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Value("${mail.required:true}")
    private boolean mailRequired;

    /**
     * Send email verification link
     */
    public void sendVerificationEmail(String recipientEmail, String verificationToken, String userName) {
        try {
            String verificationLink = frontendUrl + "/verify?token=" + verificationToken;
            
            String subject = "Email Verification - " + appName;
            String body = buildVerificationEmailBody(userName, verificationLink);

            sendEmail(recipientEmail, subject, body);
            logger.info("Verification email sent to: " + recipientEmail);
        } catch (Exception e) {
            logger.error("Error sending verification email: " + e.getMessage());
            if (mailRequired) {
                throw new RuntimeException("Failed to send verification email");
            }
            logger.warn("Continuing without verification email because mail.required=false");
        }
    }

    /**
     * Send password reset email
     */
    public void sendPasswordResetEmail(String recipientEmail, String resetToken, String userName) {
        try {
            String resetLink = frontendUrl + "/reset-password?token=" + resetToken;
            
            String subject = "Password Reset - " + appName;
            String body = buildPasswordResetEmailBody(userName, resetLink);

            sendEmail(recipientEmail, subject, body);
            logger.info("Password reset email sent to: " + recipientEmail);
        } catch (Exception e) {
            logger.error("Error sending password reset email: " + e.getMessage());
            if (mailRequired) {
                throw new RuntimeException("Failed to send password reset email");
            }
            logger.warn("Continuing without password reset email because mail.required=false");
        }
    }

    /**
     * Send welcome email after successful registration
     */
    public void sendWelcomeEmail(String recipientEmail, String userName, String userRole) {
        try {
            String subject = "Welcome to " + appName;
            String body = buildWelcomeEmailBody(userName, userRole);

            sendEmail(recipientEmail, subject, body);
            logger.info("Welcome email sent to: " + recipientEmail);
        } catch (Exception e) {
            logger.error("Error sending welcome email: " + e.getMessage());
        }
    }

    /**
     * Send notification email for job application
     */
    public void sendJobApplicationNotification(String recipientEmail, String jobTitle, String companyName, String userName) {
        try {
            String subject = "Application Submitted - " + jobTitle + " at " + companyName;
            String body = buildJobApplicationEmailBody(userName, jobTitle, companyName);

            sendEmail(recipientEmail, subject, body);
            logger.info("Job application notification sent to: " + recipientEmail);
        } catch (Exception e) {
            logger.error("Error sending job application notification: " + e.getMessage());
        }
    }

    /**
     * Generic email sending method
     */
    private void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailFrom);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);

            mailSender.send(message);
            logger.info("Email sent successfully to: " + to);
        } catch (Exception e) {
            logger.error("Error sending email to " + to + ": " + e.getMessage());
            if (mailRequired) {
                throw new RuntimeException("Failed to send email");
            }
            logger.warn("Mail sending skipped/failure tolerated because mail.required=false");
        }
    }

    /**
     * Build verification email body
     */
    private String buildVerificationEmailBody(String userName, String verificationLink) {
        return "Dear " + userName + ",\n\n" +
                "Thank you for registering with " + appName + ".\n\n" +
                "Please verify your email by clicking the link below:\n" +
                verificationLink + "\n\n" +
                "This link will expire in 24 hours.\n\n" +
                "If you did not register, please ignore this email.\n\n" +
                "Best regards,\n" +
                appName + " Team";
    }

    /**
     * Build password reset email body
     */
    private String buildPasswordResetEmailBody(String userName, String resetLink) {
        return "Dear " + userName + ",\n\n" +
                "We received a request to reset your password.\n\n" +
                "Click the link below to reset your password:\n" +
                resetLink + "\n\n" +
                "This link will expire in 1 hour.\n\n" +
                "If you did not request this, please ignore this email.\n\n" +
                "Best regards,\n" +
                appName + " Team";
    }

    /**
     * Build welcome email body
     */
    private String buildWelcomeEmailBody(String userName, String userRole) {
        return "Dear " + userName + ",\n\n" +
                "Welcome to " + appName + "!\n\n" +
                "Your account has been successfully verified.\n" +
                "Role: " + userRole + "\n\n" +
                "You can now log in and start using the platform.\n\n" +
                "Best regards,\n" +
                appName + " Team";
    }

    /**
     * Build job application email body
     */
    private String buildJobApplicationEmailBody(String userName, String jobTitle, String companyName) {
        return "Dear " + userName + ",\n\n" +
                "Your application for the position of " + jobTitle + " at " + companyName + " has been submitted successfully.\n\n" +
                "You will receive an email notification once the company reviews your application.\n\n" +
                "Best regards,\n" +
                appName + " Team";
    }
}
