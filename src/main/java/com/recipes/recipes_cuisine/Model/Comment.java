package com.recipes.recipes_cuisine.Model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "comments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Comment {
    @Id
    private String id;

    private String recipeId;   // 1 recipe có nhiều comment
    private String userName;   // username người bình luận
    private String avatar;     // ký tự đầu hoặc ảnh

    private String content;
    private int rating;        // 1–5 sao

    @CreatedDate
    private LocalDateTime createdAt;
}
