package com.example.library.controller;

import com.example.library.entity.Category;
import com.example.library.exception.ConflictException;
import com.example.library.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@Tag(name = "Categories")
public class CategoryRestController {

    private final CategoryService categoryService;

    public CategoryRestController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Operation(summary = "List all categories")
    @GetMapping
    public List<Category> getCategories() {
        return categoryService.getAllCategories();
    }

    @Operation(summary = "Get a category by id")
    @GetMapping("/{id}")
    public Category getCategory(@PathVariable Long id) {
        return categoryService.getCategoryById(id);
    }

    @Operation(summary = "Create a category (requires login)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Category createCategory(@Valid @RequestBody Category category) {
        if (categoryService.isNameTaken(category.getName(), null)) {
            throw new ConflictException("A category with this name already exists");
        }
        category.setId(null);
        return categoryService.saveCategory(category);
    }

    @Operation(summary = "Update a category (requires login)")
    @PutMapping("/{id}")
    public Category updateCategory(@PathVariable Long id,
                                   @Valid @RequestBody Category category) {
        Category existing = categoryService.getCategoryById(id);

        if (categoryService.isNameTaken(category.getName(), id)) {
            throw new ConflictException("A category with this name already exists");
        }

        existing.setName(category.getName());
        return categoryService.saveCategory(existing);
    }

    @Operation(summary = "Delete a category (requires login)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {
        categoryService.getCategoryById(id);

        if (categoryService.hasBooks(id)) {
            throw new ConflictException(
                    "Cannot delete category. This category is assigned to one or more books.");
        }
        categoryService.deleteCategory(id);
    }
}
