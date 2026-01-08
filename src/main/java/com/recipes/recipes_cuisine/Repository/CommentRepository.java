package com.recipes.recipes_cuisine.Repository;

import com.recipes.recipes_cuisine.DTO.RecipeStatsDTO;
import com.recipes.recipes_cuisine.Model.Comment;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Map;

public interface CommentRepository extends MongoRepository<Comment, String> {
    List<Comment> findByRecipeIdOrderByCreatedAtDesc(String recipeId);

    // Đổi từ userId sang userName
    List<Comment> findByUserName(String userName);

    // Gom nhóm theo recipeId, chỉ lấy rating = 5, đếm số lượng
    @Aggregation(pipeline = {
            "{ $match: { rating: 5 } }",
            "{ $group: { _id: '$recipeId', count: { $sum: 1 } } }",
            "{ $sort: { count: -1 } }",
            "{ $limit: 10 }",
            "{ $addFields: { recipeObjId: { $toObjectId: '$_id' } } }",
            "{ $lookup: { from: 'recipes', localField: 'recipeObjId', foreignField: '_id', as: 'recipe' } }",
            "{ $unwind: '$recipe' }",
            "{ $project: { _id: 0, recipe: '$recipe', count: 1 } }"
    })
    List<RecipeStatsDTO> findTopRecipesByFiveStar();

    @Aggregation(pipeline = {
            "{ $group: { _id: '$recipeId', count: { $sum: 1 } } }",
            "{ $sort: { count: -1 } }",
            "{ $limit: 10 }",
            "{ $addFields: { recipeObjId: { $toObjectId: '$_id' } } }",
            "{ $lookup: { from: 'recipes', localField: 'recipeObjId', foreignField: '_id', as: 'recipe' } }",
            "{ $unwind: '$recipe' }",
            "{ $project: { _id: 0, recipe: '$recipe', count: 1 } }"
    })
    List<RecipeStatsDTO> findTopRecipesByComments();
}