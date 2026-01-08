package com.recipes.recipes_cuisine.Controller;

import com.recipes.recipes_cuisine.Model.Comment;
import com.recipes.recipes_cuisine.Service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // ✅ Thêm comment mới
    @PostMapping("/add/{recipeId}")
    public String addComment(@PathVariable String recipeId,
                             @RequestParam("content") String content,
                             @RequestParam("rating") int rating,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        try {
            // Lấy thông tin user đăng nhập
            String username = authentication != null ? authentication.getName() : "Ẩn danh";

            Comment comment = Comment.builder()
                    .recipeId(recipeId)
                    .userName(username)
                    .avatar(username.substring(0, 1).toUpperCase())
                    .content(content)
                    .rating(rating)
                    .createdAt(LocalDateTime.now())
                    .build();

            commentService.addComment(comment);
            redirectAttributes.addFlashAttribute("successMessage", "Bình luận đã được thêm!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi khi thêm bình luận: " + e.getMessage());
        }

        // Quay lại trang recipe-detail
        return "redirect:/recipes/view/" + recipeId;
    }
}
