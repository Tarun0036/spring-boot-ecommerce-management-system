
package com.amal.ecommerce.integration;

import com.amal.ecommerce.entity.Category;
import com.amal.ecommerce.entity.Product;
import com.amal.ecommerce.repository.CategoryRepository;
import com.amal.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ProductIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void createProduct_ShouldReturn201_WhenValidProductIsProvided() throws Exception {

        Category category = new Category();
        category.setName("Integration Test Category");
        category.setDescription("Category for integration testing");

        Category savedCategory = categoryRepository.save(category);

        mockMvc.perform(post("/api/products")
                        .with(user("admin@example.com").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                {
                    "name": "Integration Test Product",
                    "description": "Testing product creation",
                    "price": 999.99,
                    "quantity": 10,
                    "categoryId": %d,
                    "active": true
                }
                """.formatted(savedCategory.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name")
                        .value("Integration Test Product"))
                .andExpect(jsonPath("$.price")
                        .value(999.99))
                .andExpect(jsonPath("$.quantity")
                        .value(10));
    }

    @Test
    void getProductById_ShouldReturnProduct_WhenProductExists() throws Exception {

        Category category = new Category();
        category.setName("Mobile Test Category");
        category.setDescription("Testing category");

        Category savedCategory = categoryRepository.save(category);

        Product product = new Product();
        product.setName("Integration Test Mobile");
        product.setDescription("Testing product retrieval");
        product.setPrice(new BigDecimal("49999.00"));
        product.setQuantity(5);
        product.setCategory(savedCategory);
        product.setActive(true);

        Product savedProduct = productRepository.save(product);

        mockMvc.perform(get("/api/products/" + savedProduct.getId())
                        .with(user("test@example.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedProduct.getId()))
                .andExpect(jsonPath("$.name").value("Integration Test Mobile"))
                .andExpect(jsonPath("$.categoryName").value("Mobile Test Category"));
    }

    @Test
    void updateProduct_ShouldReturnUpdatedProduct_WhenProductExists() throws Exception {

        Category category = new Category();
        category.setName("Update Test Category");
        category.setDescription("Testing category update");

        Category savedCategory = categoryRepository.save(category);

        Product product = new Product();
        product.setName("Old Product Name");
        product.setDescription("Old description");
        product.setPrice(new BigDecimal("1000.00"));
        product.setQuantity(5);
        product.setCategory(savedCategory);
        product.setActive(true);

        Product savedProduct = productRepository.save(product);

        mockMvc.perform(put("/api/products/" + savedProduct.getId())
                        .with(user("admin@example.com").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                {
                    "name": "Updated Product Name",
                    "description": "Updated description",
                    "price": 1500.00,
                    "quantity": 10,
                    "categoryId": %d,
                    "active": true
                }
                """.formatted(savedCategory.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Product Name"))
                .andExpect(jsonPath("$.price").value(1500.00))
                .andExpect(jsonPath("$.quantity").value(10));
    }

    @Test
    void deleteProduct_ShouldReturn204_WhenProductExists() throws Exception {

        Category category = new Category();
        category.setName("Delete Test Category");
        category.setDescription("Testing category deletion");

        Category savedCategory = categoryRepository.save(category);

        Product product = new Product();
        product.setName("Product To Delete");
        product.setDescription("Testing deletion");
        product.setPrice(new BigDecimal("2000.00"));
        product.setQuantity(3);
        product.setCategory(savedCategory);
        product.setActive(true);

        Product savedProduct = productRepository.save(product);

        mockMvc.perform(delete("/api/products/" + savedProduct.getId())
                        .with(user("admin@example.com").roles("ADMIN")))
                .andExpect(status().isNoContent());

        assertFalse(productRepository.existsById(savedProduct.getId()));
    }

    @Test
    void createProduct_ShouldReturn403_WhenUserRoleIsUsed() throws Exception {

        mockMvc.perform(post("/api/products")
                        .with(user("test@example.com").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
            {
                "name": "Unauthorized Product",
                "description": "This should not be created",
                "price": 1000.00,
                "quantity": 5,
                "categoryId": 1,
                "active": true
            }
            """))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateProduct_ShouldReturn403_WhenUserRoleIsUsed() throws Exception {

        mockMvc.perform(put("/api/products/1")
                        .with(user("test@example.com").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
            {
                "name": "Unauthorized Update",
                "description": "This update should be rejected",
                "price": 2000.00,
                "quantity": 10,
                "categoryId": 1,
                "active": true
            }
            """))
                .andExpect(status().isForbidden());
    }


    @Test
    void deleteProduct_ShouldReturn403_WhenUserRoleIsUsed() throws Exception {

        mockMvc.perform(delete("/api/products/1")
                        .with(user("test@example.com").roles("USER")))
                .andExpect(status().isForbidden());
    }
}
