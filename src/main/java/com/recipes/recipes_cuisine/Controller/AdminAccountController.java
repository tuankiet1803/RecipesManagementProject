package com.recipes.recipes_cuisine.Controller;

import com.recipes.recipes_cuisine.Model.User;
import com.recipes.recipes_cuisine.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminAccountController {

    @Autowired
    private UserRepository userRepository;

    // Quản lý + tìm kiếm accounts
    @GetMapping("/accounts")
    public String manageAccounts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(required = false) String searchType,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            Model model) {

        Pageable pageable = PageRequest.of(page - 1, 5);
        Page<User> accountPage;

        if (keyword != null && !keyword.isEmpty()) {
            if ("email".equals(searchType)) {
                accountPage = userRepository.findByEmailContainingIgnoreCase(keyword, pageable);
            } else if ("username".equals(searchType)) {
                accountPage = userRepository.findByUsernameContainingIgnoreCase(keyword, pageable);
            } else {
                accountPage = userRepository.findAll(pageable);
            }
        } else if (role != null && !role.isEmpty()) {
            accountPage = userRepository.findByRolesContaining(role, pageable);
        } else {
            accountPage = userRepository.findAll(pageable);
        }

        int totalPages = accountPage.getTotalPages();
        if (totalPages == 0) totalPages = 1;

        model.addAttribute("accounts", accountPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("searchType", searchType);
        model.addAttribute("keyword", keyword);
        model.addAttribute("role", role);

        return "admin/manage-accounts";
    }

    // Form chỉnh sửa
    @GetMapping("/accounts/edit/{id}")
    public String editAccount(@PathVariable String id, Model model) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            model.addAttribute("user", userOpt.get());
            return "admin/edit-account"; // view chỉnh sửa
        } else {
            model.addAttribute("error", "Không tìm thấy user");
            return "redirect:/admin/accounts";
        }
    }

    // Submit chỉnh sửa
    @PostMapping("/accounts/edit")
    public String updateAccount(@ModelAttribute User user, Model model) {
        try {
            userRepository.save(user);
            model.addAttribute("success", "Cập nhật thành công!");
        } catch (Exception e) {
            model.addAttribute("error", "Cập nhật thất bại: " + e.getMessage());
        }
        return "redirect:/admin/accounts";
    }
    // ✅ Toggle trạng thái Online / Block
    @GetMapping("/accounts/toggle-status/{id}")
    public String toggleStatus(@PathVariable String id, Model model) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if ("Online".equals(user.getStatus())) {
                user.setStatus("Block");
            } else {
                user.setStatus("Online");
            }
            userRepository.save(user);
            model.addAttribute("success", "Cập nhật trạng thái thành công!");
        } else {
            model.addAttribute("error", "Không tìm thấy user!");
        }
        return "redirect:/admin/accounts";
    }

}
