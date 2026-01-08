package com.recipes.recipes_cuisine.Controller;

import com.recipes.recipes_cuisine.Model.User;
import com.recipes.recipes_cuisine.Repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.Set;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    // Constructor inject đầy đủ các bean
    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JavaMailSender mailSender) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
    }
    @GetMapping("/current-user")
    @ResponseBody
    public String getCurrentUser(Authentication authentication) {
//        return userRepository.findByUsername(authentication.getName())
//                .orElse(null);
        return authentication.getName();
    }


    // ------------------- LOGIN -------------------
    @GetMapping("/login")
    public String login() {
        return "login"; // login.html
    }

    // ------------------- REGISTER -------------------
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "register"; // register.html
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("user") User user, Model model) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            model.addAttribute("error", "Username already exists!");
            return "register";
        }
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            model.addAttribute("error", "Email already exists!");
            return "register";
        }

        // Mã hóa password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Gán role mặc định
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            user.setRoles(Set.of("USER"));
        }
        user.setStatus("Online");

        userRepository.save(user);
        return "redirect:/login?success";
    }

    // ------------------- FORGOT PASSWORD -------------------
    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "forgot-password"; // forgot-password.html
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam("email") String email, Model model) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            model.addAttribute("error", "Email not found!");
            return "forgot-password";
        }

        User user = optionalUser.get();

        // Tạo password mới ngẫu nhiên
        String newPassword = generateRandomPassword(8);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Gửi email
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Your new password");
        message.setText("Your new password is: " + newPassword);
        mailSender.send(message);

        model.addAttribute("success", "A new password has been sent to your email!");
        return "forgot-password";
    }

    // ------------------- HELPER -------------------
    private String generateRandomPassword(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$%";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int idx = (int) (Math.random() * chars.length());
            sb.append(chars.charAt(idx));
        }
        return sb.toString();
    }
}
