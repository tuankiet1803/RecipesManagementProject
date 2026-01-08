package com.recipes.recipes_cuisine.Repository;

import com.recipes.recipes_cuisine.Model.Cuisine;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CuisineRepository extends MongoRepository<Cuisine, String> {
    Cuisine findByName(String name);
    List<Cuisine> findByActive(boolean active);
}