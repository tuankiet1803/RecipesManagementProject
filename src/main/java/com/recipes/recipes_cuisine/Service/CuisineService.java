package com.recipes.recipes_cuisine.Service;

import com.recipes.recipes_cuisine.Model.Cuisine;
import com.recipes.recipes_cuisine.Model.IconOption;
import com.recipes.recipes_cuisine.Repository.CuisineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CuisineService {

    @Autowired
    private CuisineRepository cuisineRepository;

    public List<Cuisine> getAllCuisines() {
        return cuisineRepository.findAll();
    }

    public List<Cuisine> getActiveCuisines() {
        return cuisineRepository.findByActive(true);
    }

    public List<Cuisine> getInactiveCuisines() {
        return cuisineRepository.findByActive(false);
    }

    public Cuisine getCuisineById(String id) {
        return cuisineRepository.findById(id).orElse(null);
    }

    public void saveCuisine(Cuisine cuisine) {
        cuisineRepository.save(cuisine);
    }

    public boolean isNameExists(String name) {
        return cuisineRepository.findByName(name) != null;
    }

    public boolean isNameExists(String name, String excludeId) {
        Cuisine cuisine = cuisineRepository.findByName(name);
        return cuisine != null && !cuisine.getId().equals(excludeId);
    }
    public long countAllCuisies() {
        return cuisineRepository.count();
    }

    public void moveToActive(Cuisine cuisine) {
        cuisine.setActive(true);
        cuisineRepository.save(cuisine);
    }

    public List<IconOption> getIconOptions() {
        try {
            ClassPathResource resource = new ClassPathResource("static/img/icons/");
            File folder = resource.getFile();
            return Arrays.stream(folder.listFiles())
                    .filter(file -> !file.isDirectory() && (file.getName().endsWith(".png") || file.getName().endsWith(".jpg")))
                    .map(file -> new IconOption(file.getName(), "Icon " + file.getName(), "/img/icons/" + file.getName()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }
}