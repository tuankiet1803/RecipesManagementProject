package com.recipes.recipes_cuisine.Service;

import com.recipes.recipes_cuisine.DTO.RecipeStatsDTO;
import com.recipes.recipes_cuisine.DTO.UserCollectionSearchResultDTO;
import com.recipes.recipes_cuisine.Model.Collection;
import com.recipes.recipes_cuisine.Model.Recipe;
import com.recipes.recipes_cuisine.Repository.CollectionRepository;
import com.recipes.recipes_cuisine.Repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CollectionService {

    @Autowired
    private CollectionRepository collectionRepository;
    @Autowired
    private RecipeRepository recipeRepository;

    public void addCollection(String recipeId, String userId) {
        Optional<Collection> collection = collectionRepository.findByRecipeIdAndUserId(recipeId, userId);
        if (collection.isPresent()) {
            return;
        }
        Collection collection1 = new Collection();
        collection1.setUserId(userId);
        collection1.setRecipeId(recipeId);
        collection1.setCreatedDate(LocalDateTime.now());
        collectionRepository.save(collection1);
    }
    public void deleteCollection(String recipeId, String userId) {
        Optional<Collection> collection = collectionRepository.findByRecipeIdAndUserId(recipeId, userId);
        collection.ifPresent(value -> collectionRepository.delete(value));
    }
    public UserCollectionSearchResultDTO searchUserCollections(String userId, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            keyword = ".*";
        }
        return collectionRepository.searchUserCollectionsByTitle(userId, keyword);
    }

    public long countCollectionsByUser(String userId) {
        return collectionRepository.countByUserId(userId);
    }

    public long countUsersCollectedRecipe(String recipeId) {
        return collectionRepository.countByRecipeId(recipeId);
    }
    public RecipeStatsDTO getRecipeStats(Recipe recipe) {
        long count = collectionRepository.countByRecipeId(recipe.getId());
        return new RecipeStatsDTO(recipe, count);
    }
    public List<RecipeStatsDTO> getTopRecipesByCollections() {
        return collectionRepository.findTopRecipesByCollections().stream()
                .map(r -> new RecipeStatsDTO(r.getRecipe(), r.getCount()))
                .collect(Collectors.toList());
    }
    public boolean existsByUserIdAndRecipeId(String userId, String recipeId) {
        return collectionRepository.findByRecipeIdAndUserId(recipeId, userId).isPresent();
    }

}
