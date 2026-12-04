package com.amal.ecommerce.service;

import com.amal.ecommerce.entity.Category;
import com.amal.ecommerce.exception.ResourceNotFoundException;
import com.amal.ecommerce.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository)
    {
        this.categoryRepository = categoryRepository;
    }

    //Create Category
    public Category createCategory(Category category)
    {
       return categoryRepository.save(category);
    }

    //get all Categories
    public List<Category> getAllCategories()
    {
        return categoryRepository.findAll();
    }

    //Get category By id
    public Category getCategoryById(Long id)
    {
        return categoryRepository.findById(id).orElseThrow(()
        -> new ResourceNotFoundException("Category Not Found with Id: "+id));
    }


    //Update Category
    public Category updateCategory(Long id, Category category)
    {
        Category existingCategory = getCategoryById(id);

        existingCategory.setName(category.getName());
        existingCategory.setDescription(category.getDescription());

        return categoryRepository.save(existingCategory);
    }

    //Delete Category
    public void deleteCategory(Long id)
    {
        categoryRepository.delete(getCategoryById(id));
    }
}
