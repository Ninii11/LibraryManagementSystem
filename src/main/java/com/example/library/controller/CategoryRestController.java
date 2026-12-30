package com.example.library.controller;

import com.example.library.entity.Category;
import com.example.library.exception.ConflictException;
import com.example.library.security.CurrentUser;
import com.example.library.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@Tag(name = "Categories")
public class CategoryRestController {

    private static final Logger log =
            LoggerFactory.getLogger(CategoryRestController.class);

    private final CategoryService categoryService;

    public CategoryRestController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Operation(summary = "List all categories")
    @GetMapping
    public List<Category> getCategories() {
        log.debug("Listing categories");
        return categoryService.getAllCategories();
    }

    @Operation(summary = "Get a category by id")
    @GetMapping("/{id}")
    public Category getCategory(@PathVariable Long id) {
        log.debug("Getting category id={}", id);
        return categoryService.getCategoryById(id);
    }

    @Operation(summary = "Create a category (requires login)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Category createCategory(@Valid @RequestBody Category category) {
        if (categoryService.isNameTaken(category.getName(), null)) {
            throw new ConflictException("error.category.nameExists");
        }
        category.setId(null);
        Category saved = categoryService.saveCategory(category);
        log.info("User '{}' created category id={}", CurrentUser.name(), saved.getId());
        return saved;
    }

    @Operation(summary = "Update a category (requires login)")
    @PutMapping("/{id}")
    public Category updateCategory(@PathVariable Long id,
                                   @Valid @RequestBody Category category) {
        Category existing = categoryService.getCategoryById(id);

        if (categoryService.isNameTaken(category.getName(), id)) {
            throw new ConflictException("error.category.nameExists");
        }

        existing.setName(category.getName());
        Category saved = categoryService.saveCategory(existing);
        log.info("User '{}' updated category id={}", CurrentUser.name(), id);
        return saved;
    }

    @Operation(summary = "Delete a category (requires login)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {
        categoryService.getCategoryById(id);

        if (categoryService.hasBooks(id)) {
            throw new ConflictException("error.category.hasBooks");
        }
        categoryService.deleteCategory(id);
        log.info("User '{}' deleted category id={}", CurrentUser.name(), id);
    }
}
