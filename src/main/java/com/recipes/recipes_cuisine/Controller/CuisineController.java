package com.recipes.recipes_cuisine.Controller;

import com.recipes.recipes_cuisine.Model.Cuisine;
import com.recipes.recipes_cuisine.Service.CuisineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class CuisineController {

    @Autowired
    private CuisineService cuisineService;

    @GetMapping("/cuisine")
    public String adminDashboard(Model model) {
        model.addAttribute("cuisines", cuisineService.getActiveCuisines());
        model.addAttribute("inactiveCuisines", cuisineService.getInactiveCuisines());
        model.addAttribute("cuisine", new Cuisine());
        model.addAttribute("iconOptions", cuisineService.getIconOptions()); // Thay iconFiles bằng iconOptions
        return "/admin/admin_cuisine";
    }

    @PostMapping("/cuisine/add")
    public String addCuisine(@ModelAttribute Cuisine cuisine, RedirectAttributes redirectAttributes) {
        try {
            if (cuisineService.isNameExists(cuisine.getName())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Tên danh mục này đã có");
                return "redirect:/admin/cuisine#addModal";
            }
            cuisine.setActive(true); // Default to active
            cuisine.setHidden(false); // Default to not hidden
            cuisineService.saveCuisine(cuisine);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm danh mục thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi khi thêm danh mục");
            e.printStackTrace();
            return "redirect:/admin/cuisine#addModal";
        }
        return "redirect:/admin/cuisine";
    }

    @PostMapping("/cuisine/update")
    public String updateCuisine(@ModelAttribute Cuisine cuisine, RedirectAttributes redirectAttributes) {
        try {
            if (cuisineService.isNameExists(cuisine.getName(), cuisine.getId())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Tên danh mục này đã có");
                return "redirect:/admin/cuisine#editModal";
            }
            cuisineService.saveCuisine(cuisine);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật danh mục thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi khi cập nhật danh mục");
            e.printStackTrace();
            return "redirect:/admin/cuisine#editModal";
        }
        return "redirect:/admin/cuisine";
    }

    @GetMapping("/api/cuisine/{id}")
    @ResponseBody
    public Cuisine getCuisine(@PathVariable String id) {
        Cuisine cuisine = cuisineService.getCuisineById(id);
        if (cuisine == null) {
            throw new RuntimeException("Cuisine not found with id: " + id);
        }
        return cuisine;
    }

    @GetMapping("/api/cuisines/active")
    @ResponseBody
    public List<Cuisine> getActiveCuisines() {
        return cuisineService.getActiveCuisines();
    }

    @GetMapping("/api/cuisines/inactive")
    @ResponseBody
    public List<Cuisine> getInactiveCuisines() {
        return cuisineService.getInactiveCuisines();
    }

    @GetMapping("/move-to-active/{id}")
    public String moveToActive(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            Cuisine cuisine = cuisineService.getCuisineById(id);
            if (cuisine != null) {
                cuisineService.moveToActive(cuisine);
                redirectAttributes.addFlashAttribute("successMessage", "Hiển thị lại ẩm thực thành công");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Ẩm thực không tồn tại");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi khi hiển thị lại ẩm thực");
            e.printStackTrace();
        }
        return "redirect:/admin/cuisine";
    }
}