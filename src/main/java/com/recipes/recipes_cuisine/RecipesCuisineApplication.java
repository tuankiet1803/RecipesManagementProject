package com.recipes.recipes_cuisine;

import com.recipes.recipes_cuisine.Model.User;
import com.recipes.recipes_cuisine.Repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@SpringBootApplication
public class RecipesCuisineApplication {

	public static void main(String[] args) {
		SpringApplication.run(RecipesCuisineApplication.class, args);
	}
	@Bean
	CommandLineRunner initDatabase(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		return args -> {
			// Kiểm tra nếu chưa có user admin thì tạo
			if (userRepository.findByUsername("admin").isEmpty()) {
				User admin = new User();
				admin.setUsername("admin");
				admin.setPassword(passwordEncoder.encode("admin")); // Mật khẩu mã hóa
				admin.setRoles(Set.of("ADMIN"));
				admin.setEmail("ngochan@gmail.com");
				userRepository.save(admin);
				System.out.println("✅ Default admin account created: admin/admin");
			}
		};
	}
}
