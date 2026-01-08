package com.recipes.recipes_cuisine.Service;
import com.recipes.recipes_cuisine.Model.Collection;
import com.recipes.recipes_cuisine.Model.Recipe;
import com.recipes.recipes_cuisine.Repository.CollectionRepository;
import com.recipes.recipes_cuisine.Repository.RecipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RecipeService{
    private final RecipeRepository recipeRepository;

    @Autowired
    private RecipeService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }
    @Autowired
    private CollectionRepository collectionRepository;
    // Lấy tất cả recipes (sắp xếp theo ngày tạo mới nhất)
    public List<Recipe> getAllRecipes() {
        return recipeRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    //Lấy recipes của 1 user
    public List<Recipe> findRecipesByUserId(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return recipeRepository.findByUserId(userId.trim());
    }


    // Lấy recipe theo ID
    public Optional<Recipe> getRecipeById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }
        return recipeRepository.findById(id);
    }

    // Tạo recipe mới và lưu MongoDB
    public Recipe createRecipe(Recipe recipe) {
        // Validate input
        validateRecipe(recipe);

        // Set timestamps
        recipe.setCreatedAt(LocalDateTime.now());
        recipe.setUpdatedAt(LocalDateTime.now());

        // Set default values if needed
        if (recipe.getUserName() == null || recipe.getUserName().trim().isEmpty()) {
            recipe.setUserName("Anonymous Chef");
        }

        if (recipe.getUserId() == null || recipe.getUserId().trim().isEmpty()) {
            recipe.setUserId("user_" + System.currentTimeMillis());
        }

        // Lưu vào MongoDB
        return recipeRepository.save(recipe);
    }

    // Cập nhật recipe
    public Recipe updateRecipe(String id, Recipe recipe) {
        // Kiểm tra recipe có tồn tại không
        Optional<Recipe> existingRecipeOpt = getRecipeById(id);
        if (existingRecipeOpt.isEmpty()) {
            throw new RuntimeException("Không tìm thấy công thức với ID: " + id);
        }

        Recipe existingRecipe = existingRecipeOpt.get();

        // Validate input
        validateRecipe(recipe);

        // Cập nhật các field
        recipe.setId(id);
        recipe.setCreatedAt(existingRecipe.getCreatedAt()); // Giữ nguyên ngày tạo
        recipe.setUpdatedAt(LocalDateTime.now()); // Cập nhật ngày sửa

        // Giữ lại thông tin user nếu không được cập nhật
        if (recipe.getUserName() == null || recipe.getUserName().trim().isEmpty()) {
            recipe.setUserName(existingRecipe.getUserName());
        }

        if (recipe.getUserId() == null || recipe.getUserId().trim().isEmpty()) {
            recipe.setUserId(existingRecipe.getUserId());
        }
        collectionRepository.deleteByRecipeId(id);
        return recipeRepository.save(recipe);
    }

    // Xóa recipe
    public void deleteRecipe(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID không được để trống");
        }

        // Kiểm tra recipe có tồn tại không
        if (!recipeRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy công thức với ID: " + id);
        }

        recipeRepository.deleteById(id);
    }

    // Tìm kiếm recipe theo tiêu đề (không phân biệt hoa thường)
    public List<Recipe> searchRecipesByTitle(String userId,String title) {
        List<Recipe> recipes = new ArrayList<>();
        if (title == null || title.trim().isEmpty()) {
            recipes = getAllRecipes();
        }
        else {
            recipes = recipeRepository.findByTitleContainingIgnoreCase(title.trim());
        }
        for (Recipe recipe : recipes) {
            Optional<Collection> collection = collectionRepository.findByRecipeIdAndUserId(recipe.getId(), userId);
            if (collection.isPresent()) {
                recipe.setCollection(true);
            }
        }
        return recipes;
    }
    public long countAllRecipes() {
        return recipeRepository.count();
    }
    // Private method: Validate recipe data
    private void validateRecipe(Recipe recipe) {
        if (recipe == null) {
            throw new IllegalArgumentException("Recipe không được null");
        }

        if (recipe.getTitle() == null || recipe.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Tiêu đề công thức không được để trống");
        }

        if (recipe.getDescription() == null || recipe.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Mô tả công thức không được để trống");
        }

        if (recipe.getCuisine() == null || recipe.getCuisine().trim().isEmpty()) {
            throw new IllegalArgumentException("Loại món ăn không được để trống");
        }

        if (recipe.getServe() == null || recipe.getServe() <= 0) {
            throw new IllegalArgumentException("Số người phục vụ phải lớn hơn 0");
        }

        if (recipe.getTime() == null || recipe.getTime().trim().isEmpty()) {
            throw new IllegalArgumentException("Thời gian nấu không được để trống");
        }

        if (recipe.getIngredients() == null || recipe.getIngredients().isEmpty()) {
            throw new IllegalArgumentException("Danh sách nguyên liệu không được để trống");
        }

        if (recipe.getSteps() == null || recipe.getSteps().isEmpty()) {
            throw new IllegalArgumentException("Các bước làm không được để trống");
        }

        // Kiểm tra độ dài tối đa
        if (recipe.getTitle().length() > 200) {
            throw new IllegalArgumentException("Tiêu đề không được vượt quá 200 ký tự");
        }

        if (recipe.getDescription().length() > 1000) {
            throw new IllegalArgumentException("Mô tả không được vượt quá 1000 ký tự");
        }

        // Giới hạn số lượng nguyên liệu và bước làm
        if (recipe.getIngredients().size() > 50) {
            throw new IllegalArgumentException("Không được vượt quá 50 nguyên liệu");
        }

        if (recipe.getSteps().size() > 20) {
            throw new IllegalArgumentException("Không được vượt quá 20 bước làm");
        }
    }

    //Tìm kiếm recipes theo cuisineName
    public List<Recipe> getRecipesByCuisine(String userId,String cuisine) {
        List<Recipe> recipes = recipeRepository.findByCuisine(cuisine);
        for (Recipe recipe : recipes) {
            Optional<Collection> collection = collectionRepository.findByRecipeIdAndUserId(recipe.getId(), userId);
            if (collection.isPresent()) {
                recipe.setCollection(true);
            }
        }
        return recipes;
    }

    public List<Recipe> getRecipesInCollectionUser(String userId){
        List<Recipe> recipes = recipeRepository.findAll();
        for (Recipe recipe : recipes) {
            Optional<Collection> collection = collectionRepository.findByRecipeIdAndUserId(recipe.getId(), userId);
            if (collection.isPresent()) {
                recipe.setCollection(true);
            }
        }
        return recipes;
    }
}
