package com.ecommerce.config;

import com.cloudinary.Cloudinary;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class CloudinaryConfig {

    @Bean
    public Cloudinary cloudinary() {
        return new Cloudinary(Map.of(
                "cloud_name", "Root",
                "api_key", "539735963931153",
                "api_secret", "Pcorzccy815eqvrujP79OX_6M9M"
        ));
    }
}