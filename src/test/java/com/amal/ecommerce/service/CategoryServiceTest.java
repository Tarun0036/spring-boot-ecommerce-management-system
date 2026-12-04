package com.amal.ecommerce.service;

import com.amal.ecommerce.entity.Category;
import com.amal.ecommerce.exception.ResourceNotFoundException;
import com.amal.ecommerce.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest
{
    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;


    @Test
    void createCategory_ShouldReturnCategory_WhenValidCategoryIsProvided()
    {
        Category category = new Category();
        category.setName("Mobiles");
        category.setDescription("SmartPhones and mobile devices");


        when(categoryRepository.save(category)).thenReturn(category);

        Category response  = categoryService.createCategory(category);

        assertNotNull(response);
        assertEquals("Mobiles", response.getName());
        assertEquals("SmartPhones and mobile devices", response.getDescription());

        verify(categoryRepository).save(category);
    }

    @Test
    void getAllCategories_ShouldReturnAllCategories() {

        Category category1 = new Category();
        category1.setName("Mobiles");

        Category category2 = new Category();
        category2.setName("Laptops");

        when(categoryRepository.findAll())
                .thenReturn(List.of(category1, category2));

        List<Category> response = categoryService.getAllCategories();

        assertNotNull(response);
        assertEquals(2, response.size());
        assertEquals("Mobiles", response.get(0).getName());
        assertEquals("Laptops", response.get(1).getName());

        verify(categoryRepository).findAll();
    }

    @Test
    void getCategoryById_ShouldReturnCategory_WhenCategoryExists() {

        Category category = new Category();
        category.setId(1L);
        category.setName("Mobiles");

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        Category response = categoryService.getCategoryById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Mobiles", response.getName());

        verify(categoryRepository).findById(1L);
    }

    @Test
    void getCategoryById_ShouldThrowException_WhenCategoryDoesNotExist() {

        when(categoryRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.getCategoryById(999L)
        );

        verify(categoryRepository).findById(999L);
    }

    @Test
    void updateCategory_ShouldReturnUpdatedCategory_WhenCategoryExists() {

        Category existingCategory = new Category();
        existingCategory.setId(1L);
        existingCategory.setName("Mobile");
        existingCategory.setDescription("Old description");

        Category updatedCategory = new Category();
        updatedCategory.setName("Smartphones");
        updatedCategory.setDescription("Updated description");

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(existingCategory));

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Category response = categoryService.updateCategory(1L, updatedCategory);

        assertEquals("Smartphones", response.getName());
        assertEquals("Updated description", response.getDescription());

        verify(categoryRepository).findById(1L);
        verify(categoryRepository).save(existingCategory);
    }

    @Test
    void updateCategory_ShouldThrowException_WhenCategoryDoesNotExist() {

        Category updatedCategory = new Category();
        updatedCategory.setName("Smartphones");
        updatedCategory.setDescription("Updated description");

        when(categoryRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.updateCategory(999L, updatedCategory)
        );

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void deleteCategory_ShouldDeleteCategory_WhenCategoryExists() {

        Category category = new Category();
        category.setId(1L);
        category.setName("Mobiles");

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        categoryService.deleteCategory(1L);

        verify(categoryRepository).findById(1L);
        verify(categoryRepository).delete(category);
    }

    @Test
    void deleteCategory_ShouldThrowException_WhenCategoryDoesNotExist() {

        when(categoryRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.deleteCategory(999L)
        );

        verify(categoryRepository, never()).delete(any(Category.class));
    }
}
