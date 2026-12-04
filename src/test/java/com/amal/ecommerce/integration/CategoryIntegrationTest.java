
package com.amal.ecommerce.integration;

import com.amal.ecommerce.entity.Category;
import com.amal.ecommerce.repository.CategoryRepository;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class CategoryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void createCategory_ShouldReturn201_WhenValidCategoryIsProvided() throws Exception {

        mockMvc.perform(post("/api/categories")
                        .with(user("admin@example.com").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                {
                    "name": "Integration Test Category",
                    "description": "Category created during integration testing"
                }
                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Integration Test Category"))
                .andExpect(jsonPath("$.description")
                        .value("Category created during integration testing"));
    }

    @Test
    void getAllCategories_ShouldReturnCategories() throws Exception {

        Category category1 = new Category();
        category1.setName("Integration Mobiles");
        category1.setDescription("Mobile devices");

        Category category2 = new Category();
        category2.setName("Integration Laptops");
        category2.setDescription("Laptop devices");

        categoryRepository.save(category1);
        categoryRepository.save(category2);

        mockMvc.perform(get("/api/categories")
                        .with(user("test@example.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name == 'Integration Mobiles')]").exists())
                .andExpect(jsonPath("$[?(@.name == 'Integration Laptops')]").exists());
    }

    @Test
    void getCategoryById_ShouldReturnCategory_WhenCategoryExists() throws Exception {

        Category category = new Category();
        category.setName("Integration Accessories");
        category.setDescription("Mobile accessories");

        Category savedCategory = categoryRepository.save(category);

        mockMvc.perform(get("/api/categories/" + savedCategory.getId())
                        .with(user("test@example.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedCategory.getId()))
                .andExpect(jsonPath("$.name").value("Integration Accessories"))
                .andExpect(jsonPath("$.description").value("Mobile accessories"));
    }

    @Test
    void updateCategory_ShouldUpdateCategory_WhenCategoryExists() throws Exception {

        Category category = new Category();
        category.setName("Old Category");
        category.setDescription("Old Description");

        Category savedCategory = categoryRepository.save(category);

        String requestBody = """
            {
                "name": "Updated Category",
                "description": "Updated Description"
            }
            """;

        mockMvc.perform(put("/api/categories/" + savedCategory.getId())
                        .with(user("admin@example.com").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Category"))
                .andExpect(jsonPath("$.description").value("Updated Description"));
    }

    @Test
    void deleteCategory_ShouldDeleteCategory_WhenCategoryExists() throws Exception {

        Category category = new Category();
        category.setName("Delete Test Category");
        category.setDescription("Category for delete testing");

        Category savedCategory = categoryRepository.save(category);

        mockMvc.perform(delete("/api/categories/" + savedCategory.getId())
                        .with(user("admin@example.com").roles("ADMIN")))
                .andExpect(status().isNoContent());

        assertFalse(categoryRepository.existsById(savedCategory.getId()));
    }

    @Test
    void deleteCategory_ShouldReturn404_WhenCategoryDoesNotExist() throws Exception {

        mockMvc.perform(delete("/api/categories/99999")
                        .with(user("admin@example.com").roles("ADMIN")))
                .andExpect(status().isNotFound());
    }

    @Test
    void createCategory_ShouldReturn403_WhenUserRoleIsUsed() throws Exception {

        mockMvc.perform(post("/api/categories")
                        .with(user("test@example.com").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
            {
                "name": "Unauthorized Category",
                "description": "This category should not be created"
            }
            """))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateCategory_ShouldReturn403_WhenUserRoleIsUsed() throws Exception {

        mockMvc.perform(put("/api/categories/1")
                        .with(user("test@example.com").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
            {
                "name": "Unauthorized Update",
                "description": "This update should be rejected"
            }
            """))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteCategory_ShouldReturn403_WhenUserRoleIsUsed() throws Exception {

        mockMvc.perform(delete("/api/categories/1")
                        .with(user("test@example.com").roles("USER")))
                .andExpect(status().isForbidden());
    }
}
