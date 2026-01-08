package com.recipes.recipes_cuisine.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@RestController
public class TestMailController{

    private final JavaMailSender mailSender;

    public TestMailController(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @GetMapping("/test-email")
    public String testEmail() {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo("test@example.com"); // nhập email test (Mailtrap sandbox sẽ nhận)
            message.setSubject("Test Mailtrap Email");
            message.setText("Hello, this is a test email from Spring Boot!");

            mailSender.send(message);
            return "Email sent successfully!";
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to send email: " + e.getMessage();
        }
    }
}
