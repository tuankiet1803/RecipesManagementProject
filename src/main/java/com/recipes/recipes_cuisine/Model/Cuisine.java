package com.recipes.recipes_cuisine.Model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "cuisines")
public class Cuisine {
    @Id
    private String id;

    @Indexed(unique = true)
    private String name;

    private boolean active;
    private String icon;
    private boolean hidden; // Thêm trường hidden

    public Cuisine(String name, boolean active, String icon, boolean hidden) {
        this.name = name;
        this.active = active;
        this.icon = icon;
        this.hidden = hidden;
    }
}