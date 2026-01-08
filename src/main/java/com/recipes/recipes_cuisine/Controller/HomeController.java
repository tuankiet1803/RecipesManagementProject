package com.recipes.recipes_cuisine.Controller;

import com.recipes.recipes_cuisine.DTO.RecipeStatsDTO;
import com.recipes.recipes_cuisine.Model.Collection;
import com.recipes.recipes_cuisine.Model.Cuisine;
import com.recipes.recipes_cuisine.Model.Recipe;
import com.recipes.recipes_cuisine.Model.User;
import com.recipes.recipes_cuisine.Repository.UserRepository;
import com.recipes.recipes_cuisine.Service.CollectionService;
import com.recipes.recipes_cuisine.Service.CuisineService;
import com.recipes.recipes_cuisine.Service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private CuisineService cuisineService;
    @Autowired
    private RecipeService recipeService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CollectionService collectionService;
    @GetMapping({"/", "/home"})
    public String home(@AuthenticationPrincipal UserDetails userDetails, Model model) {

        List<Cuisine> cuisines = cuisineService.getActiveCuisines(); // chỉ lấy active
        model.addAttribute("cuisines", cuisines);
        List<Recipe> recipes;
        long collectionCount = 0;
        if (userDetails != null) {
            User user = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            recipes = recipeService.getRecipesInCollectionUser(user.getId());
            collectionCount = collectionService.countCollectionsByUser(user.getId());
        }
        else {
            recipes = recipeService.getAllRecipes();
        }
        List<RecipeStatsDTO> recipeStatsDTOList = new ArrayList<>();
        for (Recipe recipe : recipes) {
            RecipeStatsDTO recipeStatsDTO = collectionService.getRecipeStats(recipe);
            recipeStatsDTOList.add(recipeStatsDTO);
        }

        model.addAttribute("recipes", recipeStatsDTOList);
        model.addAttribute("collectionCount", collectionCount);
        return "home"; // trả về file home.html trong templates
    }

}
