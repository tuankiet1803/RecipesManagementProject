package com.recipes.recipes_cuisine.DTO;


import com.recipes.recipes_cuisine.Model.Recipe;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserCollectionSearchResultDTO {
    private List<Recipe> recipes;
    private long totalAuthors;
    private long totalCuisines;
    private long totalRecipes;
}
