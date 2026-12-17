package com.ims.ims.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ims.ims.model.Category;
import java.util.List;
import java.util.Optional;



/**
 * Repository for managing category data
 * 
 * JpaRepository<Entity, PrimaryKeyType>
 *   - Entity: data type (Category)
 *   - PrimaryKeyType: primary key type (Long)
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
   

       List<Category> findByNameContainingIgnoreCase(String name);


    
    /**
     * Find a category by ID
     * SELECT * FROM categories WHERE category_id = ?
     */
    // Optional from JpaRepository directly
    // findById(Long id) - inherited
    
    /**
     * Find a category by name
     * SELECT * FROM categories WHERE name = ?
     * 
     * @param name - category name
     * @return Optional containing the category, or empty
     */

    Optional<Category>findByName(String name);

       /**
     * Check whether a category with the given name exists
     * SELECT COUNT(*) FROM categories WHERE name = ?
     * 
     * @param name - category name
     * @return true if the category exists
     */
    boolean existsByName(String name);

    

}
