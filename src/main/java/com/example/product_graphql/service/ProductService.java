package com.example.product_graphql.service;

import com.example.product_graphql.model.Category;
import com.example.product_graphql.model.Product;
import com.example.product_graphql.repository.CategoryRepository;
import com.example.product_graphql.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service layer for Product operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public List<Product> getAllProducts() {
        log.info("Fetching all products - this will demonstrate N+1 query problem");
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        log.info("Fetching product with id: {}", id);
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    @Transactional
    public Product addProduct(String name, String description, BigDecimal price, Long categoryId) {
        log.info("Adding new product: {} in category: {}", name, categoryId);

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + categoryId));

        Product product = Product.builder()
                .name(name)
                .description(description)
                .price(price)
                .category(category)
                .build();

        return productRepository.save(product);
    }

    @Transactional
    public Product updateProduct(Long id, String name, String description, BigDecimal price, Long categoryId) {
        log.info("Updating product with id: {}", id);

        Product product = getProductById(id);

        if (name != null) product.setName(name);
        if (description != null) product.setDescription(description);
        if (price != null) product.setPrice(price);

        if (categoryId != null) {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new RuntimeException("Category not found with id: " + categoryId));
            product.setCategory(category);
        }

        return productRepository.save(product);
    }

    @Transactional
    public Boolean deleteProduct(Long id) {
        log.info("Deleting product with id: {}", id);
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
        return true;
    }

    // This method will be called by GraphQL resolver to get category name
    public String getCategoryName(Product product) {
        log.info("Getting category name for product: {} - This triggers individual query", product.getName());
        return product.getCategory().getName();
    }
}