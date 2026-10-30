package com.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.model.Category;
import com.repo.CategoryRepo;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {
    @Mock
    private CategoryRepo categoryRepo;
    private CategoryService categoryService;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryService(categoryRepo);
    }

    @Test
    void createsCategoryAndDefaultsStatusToActive() {
        Category category = new Category();
        category.setName("Food");
        category.setDescription("Food expenses");
        when(categoryRepo.existsByName("Food")).thenReturn(false);
        when(categoryRepo.save(category)).thenAnswer(invocation -> {
            Category saved = invocation.getArgument(0);
            saved.setCategoryId(1L);
            return saved;
        });

        Object result = categoryService.addCategory(category);

        assertTrue(result.toString().contains("Category Added Successfully"));
        assertEquals("ACTIVE", category.getStatus());
        verify(categoryRepo).save(category);
    }

    @Test
    void doesNotSaveDuplicateCategory() {
        Category category = new Category();
        category.setName("Food");
        when(categoryRepo.existsByName("Food")).thenReturn(true);

        Object result = categoryService.addCategory(category);

        assertTrue(result.toString().contains("Category Already Exists"));
        verify(categoryRepo, never()).save(any(Category.class));
    }
}
