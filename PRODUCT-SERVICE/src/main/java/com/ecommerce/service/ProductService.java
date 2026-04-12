package com.ecommerce.service;

import com.ecommerce.dto.ProductDto;
import com.ecommerce.dto.ProductResponseDTO;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.ProductNotFoundException;
import com.ecommerce.repo.ProductRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;
    private final CloudinaryService cloudinaryService;

    @Value("${file.upload-dir:uploads/images}")
    private String uploadDir;

    // ===============================
    // ADD PRODUCT
    // ===============================

    @Transactional
    public ProductResponseDTO addProduct(ProductDto productDto, MultipartFile imageFile) {

        logger.info("Adding product: {}", productDto.getName());

//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//
//        String email = authentication.getName();
//
//        User user = userRepository.findByEmail(email)
//                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = modelMapper.map(productDto, Product.class);

        if(productDto.getStock() != null){
            product.setStock(productDto.getStock());
        }else{
            product.setStock(0);
        }
//        product.setUser(user);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        product.setIsActive(Boolean.TRUE.equals(productDto.getIsActive()));



        if (imageFile != null && !imageFile.isEmpty()) {
            try {

                // ✅ Cloudinary Upload
                String imageUrl = cloudinaryService.uploadImage(imageFile);
                product.setImageUrl(imageUrl);

                // ❌ OLD CODE (comment for now, do not delete immediately)
        /*
        product.setImageData(imageFile.getBytes());

        String fileName = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();

        Path uploadPath = Paths.get(uploadDir);
        Files.createDirectories(uploadPath);

        Path filePath = uploadPath.resolve(fileName);
        imageFile.transferTo(filePath.toFile());

        product.setImageUrl("/images/" + fileName);
        */

            } catch (Exception e) {
                throw new RuntimeException("Image upload failed");
            }
        }


        Product saved = productRepository.save(product);

        return modelMapper.map(saved, ProductResponseDTO.class);
    }

    // ===============================
    // UPDATE PRODUCT
    // ===============================


    @Transactional
    public ProductDto updateProduct(Long id, ProductDto productDto, MultipartFile imageFile) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        modelMapper.map(productDto, product);

        // ✅ Update stock properly
        if(productDto.getStock() != null){
            product.setStock(productDto.getStock());
        }

        product.setUpdatedAt(LocalDateTime.now());

        if (imageFile != null && !imageFile.isEmpty()) {
            try {

                // ✅ Cloudinary Upload
                String imageUrl = cloudinaryService.uploadImage(imageFile);
                product.setImageUrl(imageUrl);

                // ❌ OLD CODE (comment for now, do not delete immediately)
        /*
        product.setImageData(imageFile.getBytes());

        String fileName = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();

        Path uploadPath = Paths.get(uploadDir);
        Files.createDirectories(uploadPath);

        Path filePath = uploadPath.resolve(fileName);
        imageFile.transferTo(filePath.toFile());

        product.setImageUrl("/images/" + fileName);
        */

            } catch (Exception e) {
                throw new RuntimeException("Image upload failed");
            }
        }

        Product updated = productRepository.save(product);

        return modelMapper.map(updated, ProductDto.class);
    }

    // ===============================
    // GET ALL PRODUCTS
    // ===============================


    @Transactional(readOnly = true)
    public List<ProductDto> getAllProducts() {

        logger.info("fetching all products from database");

        return productRepository.findAll()
                .stream()
                .map(product -> {
                    ProductDto dto = modelMapper.map(product, ProductDto.class);
                    dto.setStock(product.getStock());
                    return dto;
                })
                .toList();
    }

    // ===============================
    // GET PRODUCT BY ID
    // ===============================


    @Transactional(readOnly = true)
    public ProductDto getProductById(Long id) {

        logger.info("fetching product with id {} from database", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        return modelMapper.map(product, ProductDto.class);
    }

    // ===============================
    // DELETE PRODUCT
    // ===============================


    @Transactional
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        productRepository.delete(product);
    }

    // ===============================
    // PRODUCT IMAGE
    // ===============================

    @Transactional(readOnly = true)
    public String getProductImage(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        return product.getImageUrl();
    }

    // ===============================
    // SEARCH PRODUCTS
    // ===============================
    public Page<ProductDto> searchProducts(String keyword, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Product> products = productRepository.search(keyword.toLowerCase(), pageable);

        return products.map(product -> {

            ProductDto dto = modelMapper.map(product, ProductDto.class);

            dto.setStock(product.getStock());        // VERY IMPORTANT


            return dto;
        });
    }

    // ===============================
    // MODEL MAPPER CONFIG
    // ===============================

    @PostConstruct
    public void configureMapper() {

        modelMapper.typeMap(Product.class, ProductDto.class)
                .addMappings(mapper ->
                        mapper.skip(ProductDto::setStock)       // VERY IMPORTANT
                );
    }
}