package com.recipes.recipes_cuisine.DTO;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data  // Tạo getter/setter tự động
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserProfileDTO {
    private String email;
    private String fullName;
    private String phoneNumber;
    private String address;
    private String avatarUrl;
    private String bio;
}
