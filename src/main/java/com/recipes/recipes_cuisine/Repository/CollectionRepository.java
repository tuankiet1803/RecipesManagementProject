package com.recipes.recipes_cuisine.Repository;

import com.recipes.recipes_cuisine.DTO.RecipeStatsDTO;
import com.recipes.recipes_cuisine.DTO.UserCollectionSearchResultDTO;
import com.recipes.recipes_cuisine.Model.Collection;
import com.recipes.recipes_cuisine.Model.Recipe;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface CollectionRepository extends MongoRepository<Collection, String> {
    List<Collection> findByRecipeId(String recipeId);

    List<Collection> findByUserId(String userId);

    Optional<Collection> findByRecipeIdAndUserId(String recipeId, String userId);

    void deleteByRecipeId(String recipeId);

    @Aggregation(pipeline = {
            "{ $match: { userId: ?0 } }",
            "{ $addFields: { recipeObjId: { $toObjectId: '$recipeId' } } }",
            "{ $lookup: { from: 'recipes', localField: 'recipeObjId', foreignField: '_id', as: 'recipe' } }",
            "{ $unwind: '$recipe' }",
            "{ $match: { 'recipe.title': { $regex: ?1, $options: 'i' } } }",
            "{ $group: { " +
                    "_id: null, " +
                    "recipes: { $push: '$recipe' }, " +
                    "totalRecipes: { $sum: 1 }, " +
                    "authors: { $addToSet: '$recipe.user_id' }, " +
                    "cuisines: { $addToSet: '$recipe.cuisine' } " +
                    "} }",
            "{ $project: { " +
                    "_id: 0, " +
                    "recipes: 1, " +
                    "totalRecipes: 1, " +
                    "totalAuthors: { $size: '$authors' }, " +
                    "totalCuisines: { $size: '$cuisines' } " +
                    "} }"
    })
    UserCollectionSearchResultDTO searchUserCollectionsByTitle(String userId, String keyword);
    @Query(value = "{ 'userId': ?0 }", count = true)
    long countByUserId(String userId);
    @Query(value = "{ 'recipeId': ?0 }", count = true)
    long countByRecipeId(String recipeId);
    @Aggregation(pipeline = {
            "{ $group: { _id: '$recipeId', count: { $sum: 1 } } }",
            "{ $sort: { count: -1 } }",
            "{ $limit: 10 }",
            "{ $addFields: { recipeObjId: { $toObjectId: '$_id' } } }",
            "{ $lookup: { from: 'recipes', localField: 'recipeObjId', foreignField: '_id', as: 'recipe' } }",
            "{ $unwind: '$recipe' }",
            "{ $project: { _id: 0, recipe: '$recipe', count: 1 } }"
    })
    List<RecipeStatsDTO> findTopRecipesByCollections();
}
