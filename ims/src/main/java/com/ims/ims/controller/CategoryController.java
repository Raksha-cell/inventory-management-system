
/*
 * Controllers are the communication layer with the client (Presentation Layer)
 * 
 * Responsibilities:
 * - Receiving requests (HTTP Requests) from the client
 * - Calling Services to process the data
 * - Returning responses (HTTP Responses) to the client
 * - Handling errors
 * 
 * Difference between Repositories, Services and Controllers:
 * 
 * Repository (Data layer):
 * ├─ Communicates with the database
 * └─ Basic CRUD operations
 * 
 * Service (Logic layer):
 * ├─ Complex business logic
 * ├─ Validate the data
 * └─ Relationship management
 * 
 * Controller (Communication layer):
 * ├─ Receiving requests
 * ├─ Calling Services
 * └─ Returning responses
 * 
 */
 
// ================================================================================
// 1️⃣ CATEGORY CONTROLLER
// ================================================================================
 
package com.ims.ims.controller;
 
import com.ims.ims.model.Category;
import com.ims.ims.service.CategoryService;
import com.ims.ims.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
 
/**
 * Controller for managing categories
 * 
 * Endpoints:
 * - GET    /api/categories              → Get all categories
 * - GET    /api/categories/{id}         → Get a category by ID
 * - POST   /api/categories              → Create a new category
 * - PUT    /api/categories/{id}         → Update a category
 * - DELETE /api/categories/{id}         → Delete a category
 */
@RestController
@RequestMapping("/api/categories")
@io.swagger.v3.oas.annotations.tags.Tag(name = "Category Management", description = "REST APIs for product categories")
public class CategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    /**
     * GET /api/categories
     * Get all categories
     */
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }
    
    /**
     * GET /api/categories/{id}
     * Get a category by ID
     * @param id category ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getCategoryById(id);
        return ResponseEntity.ok(category);
    }
    
    /**
     * POST /api/categories
     * Create a new category
     * @param category new category data
     */
    @PostMapping
    public ResponseEntity<Category> createCategory(@RequestBody Category category) {
        Category created = categoryService.createCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    /**
     * PUT /api/categories/{id}
     * Update a category
     * @param id category ID
     * @param categoryDetails the new data
     */
    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(
        @PathVariable Long id,
        @RequestBody Category categoryDetails
    ) {
        Category updated = categoryService.updateCategory(id, categoryDetails);
        return ResponseEntity.ok(updated);
    }
    
    /**
     * DELETE /api/categories/{id}
     * Delete a category
     * @param id category ID
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok("Category deleted successfully");
    }
}