package com.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.exception.BadRequestException;
import com.exception.DuplicateResourceException;
import com.exception.ResourceNotFoundException;
import com.model.Category;
import com.repo.CategoryRepo;

@Service
public class CategoryService {

    private final CategoryRepo CR;

    public CategoryService(CategoryRepo CR) {
        this.CR = CR;
    }

    // Add Category
    public Map<String, Object> addCategory(Category category) {

        if (category == null || category.getName() == null ||
            category.getName().isBlank()) {
            throw new BadRequestException("Category Name Missing");
        }

        if (CR.existsByName(category.getName())) {
            throw new DuplicateResourceException("Category Already Exists: " + category.getName());
        }

        if (category.getStatus() == null ||
            category.getStatus().isBlank()) {
            category.setStatus("ACTIVE");
        }

        Category savedCategory = CR.save(category);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 201);
        response.put("status", "Category Added Successfully");
        response.put("categoryId", savedCategory.getCategoryId());
        response.put("name", savedCategory.getName());

        return response;
    }

    // Get All Categories
    public Map<String, Object> getAllCategories() {

        Map<String, Object> response = new HashMap<>();
        List<Category> categories = CR.findAll();

        response.put("code", 200);
        response.put("status", "Success");
        response.put("count", categories.size());
        response.put("categories", categories);

        return response;
    }

    // Get Category by ID
    public Map<String, Object> getCategory(Long categoryId) {

        Category category = CR.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category Not Found with id: " + categoryId));

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "Success");
        response.put("category", category);

        return response;
    }

    // Update Category
    public Map<String, Object> updateCategory(
            Long categoryId,
            Category category) {

        Category existingCategory = CR.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category Not Found with id: " + categoryId));

        if (category.getName() != null &&
            !category.getName().isBlank()) {
            existingCategory.setName(category.getName());
        }

        if (category.getDescription() != null) {
            existingCategory.setDescription(
                    category.getDescription()
            );
        }

        if (category.getStatus() != null &&
            !category.getStatus().isBlank()) {
            existingCategory.setStatus(
                    category.getStatus()
            );
        }

        Category updatedCategory = CR.save(existingCategory);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "Category Updated Successfully");
        response.put("category", updatedCategory);

        return response;
    }

    // Delete Category
    public Map<String, Object> deleteCategory(Long categoryId) {

        if (!CR.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category Not Found with id: " + categoryId);
        }

        CR.deleteById(categoryId);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "Category Deleted Successfully");

        return response;
    }
}
