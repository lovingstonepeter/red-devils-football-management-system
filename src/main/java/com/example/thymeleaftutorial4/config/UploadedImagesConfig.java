package com.example.thymeleaftutorial4.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class UploadedImagesConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        // ADDED: Resolve the uploads directory to an absolute file URL.
        String uploadDirectory = Paths.get("uploads")
                .toAbsolutePath()
                .normalize()
                .toUri()
                .toString();

        // ADDED: Map browser requests to files stored on disk.
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadDirectory);
    }
}