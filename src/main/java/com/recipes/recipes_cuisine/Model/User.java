package com.recipes.recipes_cuisine.Model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Document(collection = "users")
public class User {
    @Id
    private String id;

    @Indexed(unique = true)
    private String username;

    private String password;

    @Indexed(unique = true)
    private String email;

    private Set<String> roles;

    private String fullName;
    private String phoneNumber;
    private String address;
    private String avatarUrl; // Lưu link hình đại diện
    private String bio;       // Giới thiệu bản thân

    // ✅ Trường mới: trạng thái tài khoản
    private String status; // "Online" | "Block"
}
