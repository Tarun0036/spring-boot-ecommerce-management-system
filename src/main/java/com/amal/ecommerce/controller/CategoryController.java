package com.amal.ecommerce.controller;

import com.amal.ecommerce.entity.Category;
import com.amal.ecommerce.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController
{
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService)
    {
        this.categoryService = categoryService;
    }

    //create category
    @PostMapping
    public ResponseEntity<Category> crateCategory(@RequestBody  Category category)
    {
        Category savedCategory = categoryService.createCategory(category);

        return new  ResponseEntity<>(savedCategory,HttpStatus.CREATED);
    }

    //Get all Categories
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories()
    {
        return  ResponseEntity.ok(categoryService.getAllCategories());
    }

    //Get Category By Id
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable Long id)
    {
        return ResponseEntity.ok(categoryService.getCategoryById(id));
    }

    //update Category
    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable Long id, @RequestBody Category category)
    {
        return ResponseEntity.ok(categoryService.updateCategory(id, category));
    }

    //delete category
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id)
    {
        categoryService.deleteCategory(id);

        return ResponseEntity.noContent().build();
    }
}
