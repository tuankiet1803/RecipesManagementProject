package com.recipes.recipes_cuisine.Controller;
import com.recipes.recipes_cuisine.DTO.RecipeStatsDTO;
import com.recipes.recipes_cuisine.Model.Recipe;
import com.recipes.recipes_cuisine.Repository.*;
import com.recipes.recipes_cuisine.Service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class DashboardController {

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private CuisineService  cuisineService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private CollectionService collectionService;

    @GetMapping({"/dashboard"})
    public String dashboaed(Model model) {

        long totalRecipes = recipeService.countAllRecipes();

        long totalUsers = userDetailsService.countAllUser();

        long totalCuisines = cuisineService.countAllCuisies();

        // 4. Top 10 công thức nhiều 5 sao
        List<RecipeStatsDTO> topByFiveStars = commentService.getTopRecipesByFiveStars();

        // 5. Top 10 công thức nhiều bình luận
        List<RecipeStatsDTO> topByComments = commentService.getTopRecipesByComments();

        // 6. Top 10 công thức nhiều người lưu
        List<RecipeStatsDTO> topByCollections = collectionService.getTopRecipesByCollections();

        model.addAttribute("totalRecipes", totalRecipes);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalCuisines", totalCuisines);
        model.addAttribute("topRecipesBy5Stars", topByFiveStars);
        model.addAttribute("topRecipesByComments", topByComments);
        model.addAttribute("topRecipesByCollections", topByCollections);

        return "admin/dashboard";
    }
}
