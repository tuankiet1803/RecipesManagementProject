package com.recipes.recipes_cuisine.Repository;

import com.recipes.recipes_cuisine.Model.Recipe;
import com.recipes.recipes_cuisine.Model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    Page<User> findAll(Pageable pageable);

    Optional<User> findByUsername(String username);  // tìm user theo username
    Optional<User> findByEmail(String email);        // tìm user theo email

    Page<User> findByEmailContainingIgnoreCase(String keyword, Pageable pageable);

    Page<User> findByUsernameContainingIgnoreCase(String keyword, Pageable pageable);

    Page<User> findByRolesContaining(String role, Pageable pageable);


}
