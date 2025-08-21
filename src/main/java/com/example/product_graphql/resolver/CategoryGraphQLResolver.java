package com.example.product_graphql.resolver;

import com.example.product_graphql.model.Category;
import com.example.product_graphql.model.Product;
import com.example.product_graphql.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
@Slf4j
public class CategoryGraphQLResolver {

    private final CategoryService categoryService;

    @QueryMapping
    public List<Category> getAllCategories() {
        log.info("GraphQL Query: getAllCategories");
        return categoryService.getAllCategories();
    }

    @QueryMapping
    public Category getCategoryById(@Argument Long id) {
        log.info("GraphQL Query: getCategoryById with id: {}", id);
        return categoryService.getCategoryById(id);
    }

    @MutationMapping
    public Category addCategory(
            @Argument String name,
            @Argument String description) {
        log.info("GraphQL Mutation: addCategory");
        return categoryService.addCategory(name, description);
    }

    @MutationMapping
    public Category updateCategory(
            @Argument Long id,
            @Argument String name,
            @Argument String description) {
        log.info("GraphQL Mutation: updateCategory");
        return categoryService.updateCategory(id, name, description);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Long id) {
        log.info("GraphQL Mutation: deleteCategory");
        return categoryService.deleteCategory(id);
    }

    // Field resolver for products - this will trigger individual queries per category
    @SchemaMapping(typeName = "Category", field = "products")
    public List<Product> products(Category category) {
        log.info("GraphQL Field Resolver: Getting products for category: {}", category.getName());
        return categoryService.getProductsForCategory(category);
    }
}
