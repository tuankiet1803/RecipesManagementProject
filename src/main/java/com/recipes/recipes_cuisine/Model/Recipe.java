package com.recipes.recipes_cuisine.Model;
import lombok.*;
import org.springframework.data.annotation.*;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "recipes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recipe {
    @Id
    private String id;

    private String title;

    @Field("user_id")
    private String userId;

    @Field("user_name")
    private String userName;

    private String description;
    private String cuisine;
    private Integer serve;
    private String time;
    private List<String> ingredients = new ArrayList<>();
    private List<String> steps = new ArrayList<>();

    @Field("image_url")
    private String imageUrl;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    public boolean hasImage() {
        return imageUrl != null && !imageUrl.trim().isEmpty();
    }

    @Transient
    private boolean isCollection = false;
}
