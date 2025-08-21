package com.example.product_graphql.resolver;

import com.example.product_graphql.model.Product;
import com.example.product_graphql.service.CategoryService;
import com.example.product_graphql.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;
import java.util.List;

/**
 * GraphQL Resolver for handling queries and mutations
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class ProductGraphQLResolver {

    private final ProductService productService;
    private final CategoryService categoryService;

    @QueryMapping
    public List<Product> getAllProducts() {
        log.info("GraphQL Query: getAllProducts");
        return productService.getAllProducts();
    }

    @QueryMapping
    public Product getProductById(@Argument Long id) {
        log.info("GraphQL Query: getProductById with id: {}", id);
        return productService.getProductById(id);
    }

    @MutationMapping
    public Product addProduct(
            @Argument String name,
            @Argument String description,
            @Argument BigDecimal price,
            @Argument Long categoryId) {
        log.info("GraphQL Mutation: addProduct");
        return productService.addProduct(name, description, price, categoryId);
    }

    @MutationMapping
    public Product updateProduct(
            @Argument Long id,
            @Argument String name,
            @Argument String description,
            @Argument BigDecimal price,
            @Argument Long categoryId) {
        log.info("GraphQL Mutation: updateProduct");
        return productService.updateProduct(id, name, description, price, categoryId);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        log.info("GraphQL Mutation: deleteProduct");
        return productService.deleteProduct(id);
    }

    // Field resolver for categoryName - this will trigger individual queries
    @SchemaMapping(typeName = "Product", field = "categoryName")
    public String categoryName(Product product) {
        log.info("GraphQL Field Resolver: Getting categoryName for product: {}", product.getName());
        return productService.getCategoryName(product);
    }
}