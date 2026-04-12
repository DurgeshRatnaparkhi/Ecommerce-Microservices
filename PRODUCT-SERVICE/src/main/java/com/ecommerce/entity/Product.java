    package com.ecommerce.entity;

    import com.fasterxml.jackson.annotation.JsonIgnore;
    import jakarta.persistence.*;
    import lombok.AllArgsConstructor;
    import lombok.Builder;
    import lombok.Data;
    import lombok.NoArgsConstructor;

    import java.math.BigDecimal;
    import java.time.LocalDateTime;

    @Entity
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public class Product {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String name;
        private String description;
        private BigDecimal price;
        private String brand;
        private String category;
        @Column(nullable = false)
        private Integer stock = 0;
        private String sku; // Stock Keeping Unit, e.g., "APL-IP15-256GB"
        private Double rating;
        private String imageUrl; // Main product image (kept for backward compatibility)
        private Boolean isActive;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;




    }