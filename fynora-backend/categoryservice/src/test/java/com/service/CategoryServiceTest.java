package com.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.exception.BadRequestException;
import com.exception.DuplicateResourceException;
import com.exception.ResourceNotFoundException;
import com.model.Category;
import com.repo.CategoryRepo;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest {

    @Mock
    private CategoryRepo categoryRepo;

    private CategoryService categoryService;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryService(categoryRepo);
    }

    @Test
    void testAddCategory_Success() {
        Category input = new Category();
        input.setName("Travel");
        input.setDescription("Corporate business trips");

        when(categoryRepo.existsByName("Travel")).thenReturn(false);

        Category saved = new Category();
        saved.setCategoryId(1L);
        saved.setName("Travel");
        saved.setDescription("Corporate business trips");
        saved.setStatus("ACTIVE");

        when(categoryRepo.save(any(Category.class))).thenReturn(saved);

        Map<String, Object> response = categoryService.addCategory(input);

        assertNotNull(response);
        assertEquals(201, response.get("code"));
        assertEquals("Category Added Successfully", response.get("status"));
        assertEquals(1L, response.get("categoryId"));
        assertEquals("Travel", response.get("name"));
    }

    @Test
    void testAddCategory_MissingName_ThrowsBadRequest() {
        Category input = new Category();
        input.setName("");

        assertThrows(BadRequestException.class, () -> categoryService.addCategory(input));
        assertThrows(BadRequestException.class, () -> categoryService.addCategory(null));
    }

    @Test
    void testAddCategory_DuplicateName_ThrowsConflict() {
        Category input = new Category();
        input.setName("Travel");

        when(categoryRepo.existsByName("Travel")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> categoryService.addCategory(input));
    }

    @Test
    void testGetAllCategories_Success() {
        Category c1 = new Category();
        c1.setCategoryId(1L);
        c1.setName("Travel");

        Category c2 = new Category();
        c2.setCategoryId(2L);
        c2.setName("Meals");

        when(categoryRepo.findAll()).thenReturn(List.of(c1, c2));

        Map<String, Object> response = categoryService.getAllCategories();

        assertEquals(200, response.get("code"));
        assertEquals(2, response.get("count"));
    }

    @Test
    void testGetCategoryById_Success() {
        Category c = new Category();
        c.setCategoryId(1L);
        c.setName("Travel");

        when(categoryRepo.findById(1L)).thenReturn(Optional.of(c));

        Map<String, Object> response = categoryService.getCategory(1L);

        assertEquals(200, response.get("code"));
        assertEquals(c, response.get("category"));
    }

    @Test
    void testGetCategoryById_NotFound_Throws404() {
        when(categoryRepo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoryService.getCategory(99L));
    }

    @Test
    void testUpdateCategory_Success() {
        Category existing = new Category();
        existing.setCategoryId(1L);
        existing.setName("Travel");
        existing.setStatus("ACTIVE");

        when(categoryRepo.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryRepo.save(any(Category.class))).thenReturn(existing);

        Category updateData = new Category();
        updateData.setName("International Travel");
        updateData.setStatus("ACTIVE");

        Map<String, Object> response = categoryService.updateCategory(1L, updateData);

        assertEquals(200, response.get("code"));
        assertEquals("Category Updated Successfully", response.get("status"));
        assertEquals("International Travel", existing.getName());
    }

    @Test
    void testDeleteCategory_Success() {
        when(categoryRepo.existsById(1L)).thenReturn(true);

        Map<String, Object> response = categoryService.deleteCategory(1L);

        assertEquals(200, response.get("code"));
        assertEquals("Category Deleted Successfully", response.get("status"));
        verify(categoryRepo, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteCategory_NotFound_Throws404() {
        when(categoryRepo.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> categoryService.deleteCategory(99L));
    }
}
