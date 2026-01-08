package com.recipes.recipes_cuisine.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/img/**")
                .addResourceLocations("classpath:/static/img/");
        // Cho phép load ảnh từ thư mục ngoài (E:/aNam4/CSDLNC/cky/uploads)
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:E:/aNam4/CSDLNC/cky/uploads");
    }

}
