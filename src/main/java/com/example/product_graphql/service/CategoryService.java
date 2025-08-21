package com.example.product_graphql.service;

import com.example.product_graphql.model.Category;
import com.example.product_graphql.model.Product;
import com.example.product_graphql.repository.CategoryRepository;
import com.example.product_graphql.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service layer for Category operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public List<Category> getAllCategories() {
        log.info("Fetching all categories");
        return categoryRepository.findAll();
    }

    public Category getCategoryById(Long id) {
        log.info("Fetching category with id: {}", id);
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
    }

    @Transactional
    public Category addCategory(String name, String description) {
        log.info("Adding new category: {}", name);

        Category category = Category.builder()
                .name(name)
                .description(description)
                .build();

        return categoryRepository.save(category);
    }

    @Transactional
    public Category updateCategory(Long id, String name, String description) {
        log.info("Updating category with id: {}", id);

        Category category = getCategoryById(id);

        if (name != null) category.setName(name);
        if (description != null) category.setDescription(description);

        return categoryRepository.save(category);
    }

    @Transactional
    public Boolean deleteCategory(Long id) {
        log.info("Deleting category with id: {}", id);
        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("Category not found with id: " + id);
        }
        categoryRepository.deleteById(id);
        return true;
    }

    // This method will be called by GraphQL resolver to get products
    public List<Product> getProductsForCategory(Category category) {
        log.info("Getting products for category: {} - This triggers individual query per category", category.getName());
        return productRepository.findByCategoryId(category.getId());
    }
}