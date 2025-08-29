package com.example.keycloak_user_management.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    private void sendEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }

    public void sendUserCreatedEmail(String to, String firstName, String username, String tempPassword, String orgName) {
        String subject = "Welcome to " + orgName;
        String text = String.format(
                "Hi %s,\n\nYour account has been created in %s.\n\nUsername: %s\nTemporary Password: %s\n\nPlease log in and change your password.",
                firstName, orgName, username, tempPassword
        );
        sendEmail(to, subject, text);
    }

    public void sendUserUpdatedEmail(String to, String firstName) {
        String subject = "Your account has been updated";
        String text = String.format("Hi %s,\n\nYour account details have been updated successfully.", firstName);
        sendEmail(to, subject, text);
    }

    public void sendUserDeletedEmail(String to, String firstName) {
        String subject = "Your account has been removed";
        String text = String.format("Hi %s,\n\nYour account has been deleted from the system.", firstName);
        sendEmail(to, subject, text);
    }

    public void sendUserEnabledEmail(String to, String firstName) {
        String subject = "Your account has been enabled";
        String text = String.format("Hi %s,\n\nYour account is now active. You can log in again.", firstName);
        sendEmail(to, subject, text);
    }

    public void sendUserDisabledEmail(String to, String firstName) {
        String subject = "Your account has been disabled";
        String text = String.format("Hi %s,\n\nYour account has been disabled. Please contact support if you think this is a mistake.", firstName);
        sendEmail(to, subject, text);
    }
}
