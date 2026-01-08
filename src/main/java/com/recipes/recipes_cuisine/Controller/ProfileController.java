package com.recipes.recipes_cuisine.Controller;

import org.springframework.ui.Model;
import com.recipes.recipes_cuisine.Model.User;
import com.recipes.recipes_cuisine.Repository.UserRepository;
import com.recipes.recipes_cuisine.DTO.UserProfileDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

@Controller
@RequestMapping("/user/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserRepository userRepository;
    @GetMapping("/profile")
    public String getProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("user", user);
        return "user/profile";
    }
    @GetMapping("/update")
    public String updateProfilePage(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("user", user); // giờ compile được
        return "user/update-profile"; // trả về tên template Thymeleaf
    }


    // Lấy thông tin profile
    @GetMapping
    public ResponseEntity<UserProfileDTO> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserProfileDTO dto = UserProfileDTO.builder()
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .address(user.getAddress())
                .avatarUrl(user.getAvatarUrl())
                .bio(user.getBio())
                .build();

        return ResponseEntity.ok(dto);
    }

    // Cập nhật profile (không thay avatar)
    @PostMapping("/update")
    public String updateProfileSubmit(@AuthenticationPrincipal UserDetails userDetails,
                                      @RequestParam String fullName,
                                      @RequestParam String phoneNumber,
                                      @RequestParam String address,
                                      @RequestParam String bio,
                                      @RequestParam(value = "avatar", required = false) MultipartFile avatar) throws IOException {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setFullName(fullName);
        user.setPhoneNumber(phoneNumber);
        user.setAddress(address);
        user.setBio(bio);

        if (avatar != null && !avatar.isEmpty()) {
            String filename = user.getUsername() + "_" + System.currentTimeMillis() +
                    Objects.requireNonNull(avatar.getOriginalFilename())
                            .substring(avatar.getOriginalFilename().lastIndexOf("."));
            Path uploadPath = Paths.get("E:/aNam4/CSDLNC/cky/uploads/" + filename);
            Files.createDirectories(uploadPath.getParent());
            Files.write(uploadPath, avatar.getBytes());
            user.setAvatarUrl("/uploads/" + filename);
        }

        userRepository.save(user);

        return "redirect:/home";
    }


    // Upload avatar
    @PostMapping("/avatar")
    public ResponseEntity<String> uploadAvatar(@AuthenticationPrincipal UserDetails userDetails,
                                               @RequestParam("file") MultipartFile file) throws IOException {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Tạo tên file: username_timestamp.extension
        String filename = user.getUsername() + "_" + System.currentTimeMillis() +
                Objects.requireNonNull(file.getOriginalFilename())
                        .substring(file.getOriginalFilename().lastIndexOf("."));

        // Đường dẫn lưu file
        Path uploadPath = Paths.get("src/main/resources/static/img/avt/" + filename);

        // Tạo thư mục nếu chưa tồn tại
        Files.createDirectories(uploadPath.getParent());

        // Lưu file
        Files.write(uploadPath, file.getBytes());

        // Lưu URL vào user
        user.setAvatarUrl("/img/avt/" + filename);
        userRepository.save(user);

        return ResponseEntity.ok(user.getAvatarUrl());
    }
}
