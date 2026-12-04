package com.amal.ecommerce.controller;

import com.amal.ecommerce.entity.Category;
import com.amal.ecommerce.exception.GlobalExceptionHandler;
import com.amal.ecommerce.exception.ResourceNotFoundException;
import com.amal.ecommerce.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;



import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import static org.mockito.ArgumentMatchers.any;

import org.junit.jupiter.api.BeforeEach;

import java.util.List;

import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

@ExtendWith(MockitoExtension.class)
public class CategoryControllerTest
{
    @Mock
    private CategoryService categoryService;

    @InjectMocks
   private CategoryController categoryController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(categoryController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createCategory_ShouldReturn201_WhenValidCategoryIsProvided() throws Exception {

        Category category = new Category();
        category.setId(1L);
        category.setName("Mobiles");
        category.setDescription("Smartphones and mobile devices");

        when(categoryService.createCategory(any(Category.class)))
                .thenReturn(category);

        mockMvc.perform(post("/api/categories")
                        .contentType("application/json")
                        .content("""
                            {
                                "name": "Mobiles",
                                "description": "Smartphones and mobile devices"
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Mobiles"))
                .andExpect(jsonPath("$.description")
                        .value("Smartphones and mobile devices"));

        verify(categoryService).createCategory(any(Category.class));
    }

    @Test
    void getAllCategories_ShouldReturnAllCategories() throws Exception {

        Category category1 = new Category();
        category1.setId(1L);
        category1.setName("Mobiles");
        category1.setDescription("Smartphones");

        Category category2 = new Category();
        category2.setId(2L);
        category2.setName("Laptops");
        category2.setDescription("Personal computers");

        when(categoryService.getAllCategories())
                .thenReturn(List.of(category1, category2));

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Mobiles"))
                .andExpect(jsonPath("$[1].name").value("Laptops"));

        verify(categoryService).getAllCategories();
    }

    @Test
    void getCategoryById_ShouldReturnCategory_WhenCategoryExists() throws Exception {

        Category category = new Category();
        category.setId(1L);
        category.setName("Mobiles");
        category.setDescription("Smartphones and mobile devices");

        when(categoryService.getCategoryById(1L))
                .thenReturn(category);

        mockMvc.perform(get("/api/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Mobiles"))
                .andExpect(jsonPath("$.description")
                        .value("Smartphones and mobile devices"));

        verify(categoryService).getCategoryById(1L);
    }

    @Test
    void getCategoryById_ShouldReturn404_WhenCategoryDoesNotExist() throws Exception {

        when(categoryService.getCategoryById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Category Not Found with Id: 999"));

        mockMvc.perform(get("/api/categories/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Category Not Found with Id: 999"));

        verify(categoryService).getCategoryById(999L);
    }

    @Test
    void updateCategory_ShouldReturnUpdatedCategory_WhenCategoryExists() throws Exception {

        Category updatedCategory = new Category();
        updatedCategory.setId(1L);
        updatedCategory.setName("Smartphones");
        updatedCategory.setDescription("Updated smartphone category");

        when(categoryService.updateCategory(
                eq(1L), any(Category.class)))
                .thenReturn(updatedCategory);

        mockMvc.perform(put("/api/categories/1")
                        .contentType("application/json")
                        .content("""
                {
                    "name": "Smartphones",
                    "description": "Updated smartphone category"
                }
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Smartphones"))
                .andExpect(jsonPath("$.description")
                        .value("Updated smartphone category"));

        verify(categoryService).updateCategory(
                eq(1L), any(Category.class));
    }

    @Test
    void deleteCategory_ShouldReturn204_WhenCategoryExists() throws Exception {

        doNothing().when(categoryService).deleteCategory(1L);

        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isNoContent());

        verify(categoryService).deleteCategory(1L);
    }
}
