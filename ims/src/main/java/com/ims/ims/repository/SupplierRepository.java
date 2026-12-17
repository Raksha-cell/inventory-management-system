package com.ims.ims.repository;

import com.ims.ims.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

/**
 * Repository for managing supplier data
 * * Thanks to inheriting JpaRepository, you now have ready-made methods such as:
 * - findById(Long id) -> will work automatically with the new field id
 * - save(Supplier s)
 * - deleteById(Long id)
 */
@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    
    /**
     * Find a supplier by its full name
     */
    Optional<Supplier> findByName(String name);
    
    /**
     * Find suppliers whose name contains the given text (ignoring letter case)
     * Very useful for the search bar in the user interface
     */
    List<Supplier> findByNameContainingIgnoreCase(String name);
    
    /**
     * Check whether a supplier with the given name exists, to prevent duplicates
     */
    boolean existsByName(String name);
}