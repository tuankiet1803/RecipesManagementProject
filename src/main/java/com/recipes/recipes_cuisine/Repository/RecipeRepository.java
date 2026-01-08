package com.recipes.recipes_cuisine.Repository;

import com.recipes.recipes_cuisine.Model.Recipe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface RecipeRepository extends MongoRepository<Recipe, String> {
    // Tìm kiếm theo tiêu đề (không phân biệt hoa thường)
    List<Recipe> findByTitleContainingIgnoreCase(String title);

    //Tìm kiếm recipes theo Cuisine
    List<Recipe> findByCuisine(String cuisine);

    List<Recipe> findByUserNameIgnoreCase(String userName);

    List<Recipe> findByUserId(String userId);

}
