package com.recipes.recipes_cuisine.Controller;

import com.recipes.recipes_cuisine.DTO.RecipeStatsDTO;
import com.recipes.recipes_cuisine.DTO.UserCollectionSearchResultDTO;
import com.recipes.recipes_cuisine.Model.Recipe;
import com.recipes.recipes_cuisine.Model.User;
import com.recipes.recipes_cuisine.Repository.RecipeRepository;
import com.recipes.recipes_cuisine.Repository.UserRepository;
import com.recipes.recipes_cuisine.Service.CollectionService;
import com.recipes.recipes_cuisine.Service.RecipeService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/collection")
@RequiredArgsConstructor
public class CollectionControler {

    @Autowired
    private  UserRepository userRepository;
    @Autowired
    private CollectionService collectionService;
    @Autowired
    private RecipeRepository  recipeRepository;
    @PostMapping("/add/{recipeId}")
    public String addToCollection(@AuthenticationPrincipal UserDetails userDetails,
                                  @PathVariable String recipeId, HttpServletRequest request) {

        // Lấy user từ DB dựa vào username trong session
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        collectionService.addCollection(recipeId, user.getId());

        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/");
    }
    @PostMapping("/remove/{recipeId}")
    public String removeFromCollection(@AuthenticationPrincipal UserDetails userDetails,
                                       @PathVariable String recipeId, HttpServletRequest request) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        collectionService.deleteCollection(recipeId, user.getId());

        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/");
    }
    @GetMapping
    public String viewCollection(@AuthenticationPrincipal UserDetails userDetails, Model model,
                                 @RequestParam(value = "keyword", required = false) String keyword) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        long collectionCount = collectionService.countCollectionsByUser(user.getId());

        // Lấy danh sách recipe đã lưu
        UserCollectionSearchResultDTO collections = collectionService.searchUserCollections(user.getId(), keyword);

        List<Recipe> collectionRecipes = (collections != null && collections.getRecipes() != null)
                ? collections.getRecipes()
                : Collections.emptyList();
        long totalAuthors = collections != null ? collections.getTotalAuthors() : 0;
        long totalCuisines = collections != null ? collections.getTotalCuisines() : 0;
        long totalRecipes = collections != null ? collections.getTotalRecipes() : 0;
        List<RecipeStatsDTO> recipeStatsDTOList = new ArrayList<>();
        for (Recipe recipe : collectionRecipes) {
            recipe.setCollection(true);
            RecipeStatsDTO recipeStatsDTO = collectionService.getRecipeStats(recipe);
            recipeStatsDTOList.add(recipeStatsDTO);
        }
        // Gắn vào model để Thymeleaf render
        model.addAttribute("recipes", recipeStatsDTOList);
        model.addAttribute("totalAuthors", totalAuthors);
        model.addAttribute("totalCuisines", totalCuisines);
        model.addAttribute("totalRecipes", totalRecipes);
        model.addAttribute("collectionCount", collectionCount);
        return "/user/collection"; // -> templates/collection.html
    }
}
