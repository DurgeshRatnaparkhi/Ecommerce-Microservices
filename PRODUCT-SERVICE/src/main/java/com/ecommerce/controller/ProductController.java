package com.ecommerce.controller;

import com.ecommerce.dto.ProductDto;
import com.ecommerce.dto.ProductResponseDTO;
import com.ecommerce.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")   // ✅ NEW STANDARD URL
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;

    // ===============================
    // CREATE PRODUCT
    // ===============================
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductResponseDTO> createProduct(
            @RequestPart("product") ProductDto productDto,
            @RequestPart(value = "image", required = false) MultipartFile imageFile) {

        log.info("Creating product: {}", productDto.getName());
        return ResponseEntity.ok(productService.addProduct(productDto, imageFile));
    }

    // ✅ BACKWARD COMPATIBILITY (OLD API STILL WORKS)
    @PostMapping("/addProducts")
    public ResponseEntity<ProductResponseDTO> addProductOld(
            @RequestPart("product") ProductDto productDto,
            @RequestPart(value = "image", required = false) MultipartFile imageFile) {

        return createProduct(productDto, imageFile);
    }

    // ===============================
    // SIMPLE CREATE (NO IMAGE)
    // ===============================
    @PostMapping("/simple")
    public ResponseEntity<ProductResponseDTO> createSimple(@RequestBody ProductDto productDto) {
        return ResponseEntity.ok(productService.addProduct(productDto, null));
    }

    // ===============================
    // UPDATE PRODUCT
    // ===============================
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable Long id,
            @RequestPart("product") ProductDto productDto,
            @RequestPart(value = "image", required = false) MultipartFile imageFile) {

        log.info("Updating product with ID: {}", id);
        return ResponseEntity.ok(productService.updateProduct(id, productDto, imageFile));
    }

    // ===============================
    // GET ALL PRODUCTS
    // ===============================
    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllProducts() {
        log.info("Fetching all products");
        return ResponseEntity.ok(productService.getAllProducts());
    }

    // ✅ BACKWARD COMPATIBILITY
    @GetMapping("/getAllProducts")
    public ResponseEntity<List<ProductDto>> getAllProductsOld() {
        return getAllProducts();
    }

    // ===============================
    // GET PRODUCT BY ID
    // ===============================
    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        log.info("Fetching product with ID: {}", id);
        return ResponseEntity.ok(productService.getProductById(id));
    }

    // ✅ BACKWARD COMPATIBILITY
    @GetMapping("/getProductById/{id}")
    public ResponseEntity<ProductDto> getProductByIdOld(@PathVariable Long id) {
        return getProductById(id);
    }

    // ===============================
    // DELETE PRODUCT
    // ===============================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        log.info("Deleting product with ID: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // ===============================
    // SEARCH PRODUCTS
    // ===============================
    @GetMapping("/search")
    public ResponseEntity<?> searchProducts(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return ResponseEntity.ok(productService.searchProducts(keyword, page, size));
    }

    // ===============================
    // GET IMAGE URL (FIXED)
    // ===============================
    @GetMapping("/image/{id}")
    public ResponseEntity<String> getProductImage(@PathVariable Long id) {
        ProductDto product = productService.getProductById(id);
        return ResponseEntity.ok(product.getImageUrl());
    }
}