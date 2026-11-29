package com.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.exception.BadRequestException;
import com.exception.DuplicateResourceException;
import com.exception.GlobalExceptionHandler;
import com.exception.ResourceNotFoundException;
import com.model.Category;
import com.service.CategoryService;

@ExtendWith(MockitoExtension.class)
public class CategoryControllerTest {

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private CategoryController categoryController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(categoryController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void testAddCategory_Success_Returns201() throws Exception {
        when(categoryService.addCategory(any(Category.class)))
                .thenReturn(Map.of("code", 201, "status", "Category Added Successfully", "categoryId", 1L));

        String json = "{\"name\":\"Travel\",\"description\":\"Trips\"}";

        mockMvc.perform(post("/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(201))
                .andExpect(jsonPath("$.categoryId").value(1));
    }

    @Test
    void testAddCategory_MissingName_Returns400() throws Exception {
        when(categoryService.addCategory(any(Category.class)))
                .thenThrow(new BadRequestException("Category Name Missing"));

        mockMvc.perform(post("/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"description\":\"Trips\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Category Name Missing"));
    }

    @Test
    void testAddCategory_Duplicate_Returns409() throws Exception {
        when(categoryService.addCategory(any(Category.class)))
                .thenThrow(new DuplicateResourceException("Category Already Exists: Travel"));

        mockMvc.perform(post("/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Travel\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void testGetCategory_NotFound_Returns404() throws Exception {
        when(categoryService.getCategory(99L))
                .thenThrow(new ResourceNotFoundException("Category Not Found with id: 99"));

        mockMvc.perform(get("/categories/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void testGetAllCategories_Returns200() throws Exception {
        when(categoryService.getAllCategories())
                .thenReturn(Map.of("code", 200, "status", "Success", "count", 0, "categories", List.of()));

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testDeleteCategory_Returns200() throws Exception {
        when(categoryService.deleteCategory(1L))
                .thenReturn(Map.of("code", 200, "status", "Category Deleted Successfully"));

        mockMvc.perform(delete("/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Category Deleted Successfully"));
    }
}
