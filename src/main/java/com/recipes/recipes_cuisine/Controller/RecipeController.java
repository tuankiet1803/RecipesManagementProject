package com.recipes.recipes_cuisine.Controller;

import com.recipes.recipes_cuisine.DTO.RecipeStatsDTO;
import com.recipes.recipes_cuisine.Model.Comment;
import com.recipes.recipes_cuisine.Model.User;
import com.recipes.recipes_cuisine.Repository.UserRepository;
import com.recipes.recipes_cuisine.Service.CollectionService;
import com.recipes.recipes_cuisine.Service.CommentService;
import org.springframework.security.core.Authentication;
import com.recipes.recipes_cuisine.Model.Cuisine;
import com.recipes.recipes_cuisine.Service.CuisineService;
import com.recipes.recipes_cuisine.Model.Recipe;
import com.recipes.recipes_cuisine.Service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
@RequestMapping("/recipes")
public class RecipeController {
    private static final Logger logger = LoggerFactory.getLogger(RecipeController.class);
    private final RecipeService recipeService;
    private final CuisineService cuisineService;
    // Thư mục lưu ảnh upload tuyệt đối (cùng cấp với pom.xml)
    private final CommentService commentService;
    private final UserRepository userRepository;
    private final CollectionService collectionService;
    private static final String UPLOAD_DIR = "C:/Users/tuankiet/git/Uploads";
    //Thư mục của Phúc : D:/N4/DBAdvanced/EndPro/uploads

    @Autowired
    public RecipeController(RecipeService recipeService, CuisineService cuisineService, CommentService commentService, UserRepository userRepository, CollectionService collectionService) {
        this.recipeService = recipeService;
        this.cuisineService = cuisineService;
        this.commentService = commentService;
        this.userRepository = userRepository;
        this.collectionService = collectionService;
        // Tạo thư mục uploads nếu chưa tồn tại
        createUploadDirIfNotExists();
    }
    /*
    // Trang danh sách recipes
    @GetMapping
    public String listRecipes(Model model) {
        List<Recipe> recipes = recipeService.getAllRecipes();

        // Map cuisineId -> cuisineName
        List<Cuisine> cuisines = cuisineService.getActiveCuisines();
        Map<String, String> cuisineMap = cuisines.stream()
                .collect(Collectors.toMap(Cuisine::getId, Cuisine::getName));

        // Gán name vào recipe
        recipes.forEach(r -> r.setCuisine(cuisineMap.getOrDefault(r.getCuisine(), r.getCuisine())));

        model.addAttribute("recipes", recipes);
        return "user/recipes-list";
    }*/

    //Trang danh sách recipes của user
    @GetMapping
    public String listRecipes(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        List<Recipe> recipes;
        long collectionCount = 0;
        if (userDetails != null) {
            User user = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            // Chỉ lấy recipes của user hiện tại
            recipes = recipeService.findRecipesByUserId(user.getId());
            collectionCount = collectionService.countCollectionsByUser(user.getId());
        } else {
            recipes = new ArrayList<>();
        }

        // Map cuisineId -> cuisineName
        List<Cuisine> cuisines = cuisineService.getActiveCuisines();
        Map<String, String> cuisineMap = cuisines.stream()
                .collect(Collectors.toMap(Cuisine::getId, Cuisine::getName));

        // Gán name vào recipe
        recipes.forEach(r -> r.setCuisine(cuisineMap.getOrDefault(r.getCuisine(), r.getCuisine())));

        model.addAttribute("recipes", recipes);
        model.addAttribute("collectionCount", collectionCount);
        return "user/recipes-list";
    }

    // Trang tạo recipe mới
    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("recipe", new Recipe());
        model.addAttribute("cuisines", cuisineService.getActiveCuisines());
        model.addAttribute("isEdit", false);

        return "user/recipe-form";
    }
    // Xử lý tạo recipe mới
    @PostMapping("/create")
    public String addRecipe(@ModelAttribute Recipe recipe,
                            @RequestParam("imageFile") MultipartFile imageFile,
                            RedirectAttributes redirectAttributes, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User user = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            recipe.setUserName(user.getUsername());
            recipe.setUserId(user.getId());
            // Xử lý upload ảnh
            if (!imageFile.isEmpty()) {
                String imageUrl = saveUploadedFile(imageFile);
                recipe.setImageUrl(imageUrl);
            }

            Recipe savedRecipe = recipeService.createRecipe(recipe);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Công thức '" + savedRecipe.getTitle() + "' đã được tạo thành công!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Có lỗi xảy ra: " + e.getMessage());
        }

        return "redirect:/recipes";
    }


    // Trang chỉnh sửa recipe
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        Recipe recipe = recipeService.getRecipeById(id).orElse(null);
        if (recipe == null) {
            return "redirect:/recipes";
        }

        model.addAttribute("recipe", recipe);
        model.addAttribute("cuisines", cuisineService.getActiveCuisines());
        model.addAttribute("isEdit", true);
        return "user/recipe-form";
    }

    // Xử lý cập nhật recipe
    @PostMapping("/update/{id}")
    public String updateRecipe(@PathVariable String id,
                               @ModelAttribute Recipe recipe,
                               @RequestParam(value = "imageFile", required = false) MultipartFile imageFile, // Thêm required = false
                               RedirectAttributes redirectAttributes) {
        try {
            // Validate ID
            if (id == null || id.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "ID không hợp lệ");
                return "redirect:/recipes";
            }

            Recipe existingRecipe = recipeService.getRecipeById(id).orElse(null);
            if (existingRecipe == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy công thức");
                return "redirect:/recipes";
            }

            recipe.setId(id);

            // Xử lý upload ảnh
            if (imageFile != null && !imageFile.isEmpty()) {
                String imageUrl = saveUploadedFile(imageFile);
                recipe.setImageUrl(imageUrl);
            } else {
                recipe.setImageUrl(existingRecipe.getImageUrl());
            }

            Recipe updatedRecipe = recipeService.updateRecipe(id, recipe);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Công thức '" + updatedRecipe.getTitle() + "' đã được cập nhật thành công!");

        } catch (Exception e) {
            e.printStackTrace(); // Log lỗi chi tiết
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Có lỗi xảy ra: " + e.getMessage());
        }

        return "redirect:/recipes";
    }

    // Xóa recipe
    @GetMapping("/delete/{id}")
    public String deleteRecipe(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            Recipe recipe = recipeService.getRecipeById(id).orElse(null);
            if (recipe != null) {
                recipeService.deleteRecipe(id);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Công thức '" + recipe.getTitle() + "' đã được xóa thành công!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Có lỗi xảy ra khi xóa: " + e.getMessage());
        }

        return "redirect:/recipes";
    }

    @GetMapping("/view/{id}")
    public String viewRecipe(@PathVariable String id, Model model, @AuthenticationPrincipal UserDetails userDetails) {
        long collectionCount = 0;
        boolean isInCollection = false;
        if (userDetails != null) {
            User user = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            collectionCount = collectionService.countCollectionsByUser(user.getId());
            isInCollection = collectionService.existsByUserIdAndRecipeId(user.getId(), id);
        }
        Recipe recipe = recipeService.getRecipeById(id).orElse(null);
        if(isInCollection) {
            assert recipe != null;
            recipe.setCollection(true);
        }
        if (recipe == null) {
            return "redirect:/recipes";
        }

        // ✅ Lấy trực tiếp cuisineName từ Recipe
        String cuisineName = "Không xác định";
        if (recipe.getCuisine() != null && !recipe.getCuisine().trim().isEmpty()) {
            cuisineName = recipe.getCuisine();
        }

        // ✅ Lấy comment theo recipeId
        List<Comment> comments = commentService.getCommentsByRecipe(id);

        model.addAttribute("recipe", recipe);
        model.addAttribute("cuisineName", cuisineName);
        model.addAttribute("comments", comments);
        model.addAttribute("collectionCount", collectionCount);
        return "user/recipe-detail";
    }


    //Lấy thông tin cuisine
    @GetMapping("/recipe/add")
    public String showAddRecipeForm(Model model) {
        model.addAttribute("recipe", new Recipe());
        model.addAttribute("cuisines", cuisineService.getActiveCuisines()); // danh sách cuisine
        return "user/recipe-form";
    }

    //Lấy thông tin username
    @GetMapping("/current-user")
    @ResponseBody
    public String getCurrentUser(Authentication authentication) {
        return authentication.getName();
    }


    // Helper method: Lưu file upload
    private String saveUploadedFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        // Tạo thư mục nếu chưa tồn tại
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // Tạo tên file unique
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String filename = UUID.randomUUID().toString() + extension;
        Path filePath = Paths.get(UPLOAD_DIR, filename).toAbsolutePath();

        // Lưu file (thay thế nếu trùng, mặc dù UUID gần như không trùng)
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Trả về URL để truy cập file từ trình duyệt
        return "/uploads/" + filename;
    }

    // Helper method: Tạo thư mục uploads
    private void createUploadDirIfNotExists() {
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
        } catch (IOException e) {
            System.err.println("Không thể tạo thư mục uploads: " + e.getMessage());
        }
    }

    //Tìm kiếm recipe theo title
    @GetMapping("/search")
    public String searchRecipes(@RequestParam("keyword") String keyword, Model model, @AuthenticationPrincipal UserDetails userDetails) {
        List<Recipe> recipes;
        if (userDetails != null) {
            User user = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            recipes = recipeService.searchRecipesByTitle(user.getId(), keyword);
        }
        else {
            recipes = recipeService.searchRecipesByTitle("", keyword);
        }
        List<RecipeStatsDTO> recipeStatsDTOList = new ArrayList<>();
        for (Recipe recipe : recipes) {
            RecipeStatsDTO recipeStatsDTO = collectionService.getRecipeStats(recipe);
            recipeStatsDTOList.add(recipeStatsDTO);
        }

        model.addAttribute("recipes", recipeStatsDTOList);
        List<Cuisine> cuisines = cuisineService.getActiveCuisines();
        model.addAttribute("recipes", recipeStatsDTOList);
        model.addAttribute("cuisines", cuisines);
        return "home"; // hoặc trang bạn muốn render
    }

    //Tìm kiếm recipes theo cuisinename
    @GetMapping("/cuisine/{name}")
    public String getRecipesByCuisine(@PathVariable("name") String cuisineName, Model model, @AuthenticationPrincipal UserDetails userDetails) {
        List<Recipe> recipes;
        if (userDetails != null) {
            User user = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            recipes = recipeService.getRecipesByCuisine(user.getId(), cuisineName);
        }
        else {
            recipes = recipeService.getRecipesByCuisine("", cuisineName);
        }
        List<RecipeStatsDTO> recipeStatsDTOList = new ArrayList<>();
        for (Recipe recipe : recipes) {
            RecipeStatsDTO recipeStatsDTO = collectionService.getRecipeStats(recipe);
            recipeStatsDTOList.add(recipeStatsDTO);
        }
        List<Cuisine> cuisines = cuisineService.getActiveCuisines();
        model.addAttribute("cuisines", cuisines);
        model.addAttribute("recipes", recipeStatsDTOList);
        model.addAttribute("cuisineName", cuisineName);
        return "home";
    }

}