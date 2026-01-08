package com.recipes.recipes_cuisine.Model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Date;

@Document(collection = "collections")
@Data
@AllArgsConstructor
@NoArgsConstructor

public class Collection {
    @Id
    private String id;
    private String userId;
    private String recipeId;
    @CreatedDate
    private LocalDateTime createdDate;
}
