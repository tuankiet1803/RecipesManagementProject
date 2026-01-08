package com.recipes.recipes_cuisine.DTO;

import com.recipes.recipes_cuisine.Model.Recipe;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecipeStatsDTO {
    private Recipe recipe;
    private long count;
}
