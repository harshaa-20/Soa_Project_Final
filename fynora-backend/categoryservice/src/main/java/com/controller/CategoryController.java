package com.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.model.Category;
import com.service.CategoryService;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService CS;

    public CategoryController(CategoryService CS) {
        this.CS = CS;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> addCategory(
            @RequestBody Category category) {

        Map<String, Object> result = CS.addCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllCategories() {

        return ResponseEntity.ok(CS.getAllCategories());
    }

    @GetMapping("/{categoryId}")
    public ResponseEntity<Map<String, Object>> getCategory(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(CS.getCategory(categoryId));
    }

    @PutMapping("/{categoryId}")
    public ResponseEntity<Map<String, Object>> updateCategory(
            @PathVariable Long categoryId,
            @RequestBody Category category) {

        return ResponseEntity.ok(CS.updateCategory(categoryId, category));
    }

    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Map<String, Object>> deleteCategory(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(CS.deleteCategory(categoryId));
    }
}
