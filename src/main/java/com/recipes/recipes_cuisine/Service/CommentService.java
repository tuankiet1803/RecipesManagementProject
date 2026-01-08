package com.recipes.recipes_cuisine.Service;

import com.recipes.recipes_cuisine.DTO.RecipeStatsDTO;
import com.recipes.recipes_cuisine.Model.Comment;
import com.recipes.recipes_cuisine.Repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;

    public List<Comment> getCommentsByRecipe(String recipeId) {
        return commentRepository.findByRecipeIdOrderByCreatedAtDesc(recipeId);
    }

    public List<Comment> getCommentsByUser(String userName) {
        return commentRepository.findByUserName(userName);
    }


    public void addComment(Comment comment) {
        commentRepository.save(comment);
    }

    public List<RecipeStatsDTO> getTopRecipesByFiveStars() {
        return commentRepository.findTopRecipesByFiveStar().stream()
                .map(r -> new RecipeStatsDTO(r.getRecipe(), r.getCount()))
                .collect(Collectors.toList());
    }
    public List<RecipeStatsDTO> getTopRecipesByComments() {
        return commentRepository.findTopRecipesByComments().stream()
                .map(r -> new RecipeStatsDTO(r.getRecipe(), r.getCount()))
                .collect(Collectors.toList());
    }
}