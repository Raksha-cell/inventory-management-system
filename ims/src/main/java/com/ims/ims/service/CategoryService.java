// ================================================================================
// 1️⃣ CATEGORY SERVICE
// ================================================================================
 
package com.ims.ims.service;
 
import com.ims.ims.model.Category;
import com.ims.ims.repository.CategoryRepository;
import com.ims.ims.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
 
/**
 * Service for managing categories
 * 
 * Provides create, update, delete and search operations
 */
@Service
@Transactional
public class CategoryService {
    
    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ActivityLogService activityLogService;
    
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // Read operations
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    
    /**
     * Get all categories
     * @return list of all categories
     */
    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }
    
    /**
     * Get a category by ID
     * @param id category ID
     * @return the category
     * @throws ResourceNotFoundException if the category is not found
     */
    @Transactional(readOnly = true)
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
    }
    
    /**
     * Find a category by name
     * @param name category name
     * @return the category
     * @throws ResourceNotFoundException if the category is not found
     */
    @Transactional(readOnly = true)
    public Category getCategoryByName(String name) {
        return categoryRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + name));
    }
    
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // Write operations
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    
    /**
     * Create a new category
     * @param category the new category
     * @return the saved category
     * @throws IllegalArgumentException if the name is empty or already exists
     */
    public Category createCategory(Category category) {
        // Verify the name is not empty
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required");
        }
        
        // Verify no category with the same name exists
        if (categoryRepository.existsByName(category.getName())) {
            throw new IllegalArgumentException("A category with the same name already exists: " + category.getName());
        }
        
        Category saved = categoryRepository.save(category);
        activityLogService.logActivity("CATEGORY", "New Category Created", "Category #" + saved.getId() + " with the name of " + saved.getName());
        return saved;
    }
    
    /**
     * Update an existing category
     * @param id category ID
     * @param categoryDetails new category data
     * @return the updated category
     */
   public Category updateCategory(Long id, Category categoryDetails) {
        Category category = getCategoryById(id);
        
        if (categoryDetails.getName() != null && !categoryDetails.getName().trim().isEmpty()) {
            Optional<Category> existingCategory = categoryRepository.findByName(categoryDetails.getName());
            
            // Change here: use getId() instead of getCategoryId()
            if (existingCategory.isPresent() && !existingCategory.get().getId().equals(id)) {
                throw new IllegalArgumentException("A category with the same name already exists");
            }
            category.setName(categoryDetails.getName());
        }
        
        return categoryRepository.save(category);
    }
    
    /**
     * Delete a category
     * @param id category ID
     */
    public void deleteCategory(Long id) {
        Category category = getCategoryById(id);
        
        // Verify there are no products in this category
        if (!category.getProducts().isEmpty()) {
            throw new IllegalArgumentException("Cannot delete a category that contains products. Please delete the products first.");
        }
        
        categoryRepository.delete(category);
    }
    
    /**
     * Check whether a category exists
     * @param id category ID
     * @return true if the category exists
     */
    @Transactional(readOnly = true)
    public boolean categoryExists(Long id) {
        return categoryRepository.existsById(id);
    }

    @Transactional(readOnly = true)
public List<Category> searchCategories(String name) {
    if (name != null && !name.trim().isEmpty()) {
        // If there is a search term, search the database
        return categoryRepository.findByNameContainingIgnoreCase(name.trim());
    }
    // If the search is empty, return all categories
    return categoryRepository.findAll();
}


}
