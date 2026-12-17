package com.ims.ims.service;

import com.ims.ims.model.Supplier;
import com.ims.ims.repository.SupplierRepository;
import com.ims.ims.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SupplierService {
    
    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private ActivityLogService activityLogService;

    @Transactional(readOnly = true)
    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Supplier getSupplierById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public Supplier getSupplierByName(String name) {
        return supplierRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with name: " + name));
    }

    @Transactional(readOnly = true)
    public List<Supplier> searchSuppliers(String namePattern) {
        return supplierRepository.findByNameContainingIgnoreCase(namePattern);
    }

    public Supplier createSupplier(Supplier supplier) {
        if (supplier.getName() == null || supplier.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Supplier name is required");
        }
        if (supplierRepository.existsByName(supplier.getName())) {
            throw new IllegalArgumentException("A supplier with the same name already exists");
        }
        Supplier saved = supplierRepository.save(supplier);
        activityLogService.logActivity("SUPPLIER", "New Supplier Created", "Supplier #" + saved.getId() + " with the name of " + saved.getName());
        return saved;
    }

    /**
     * Update supplier data
     */
    public Supplier updateSupplier(Long id, Supplier supplierDetails) {
        Supplier supplier = getSupplierById(id);
        
        // Update the name (already present and correct)
        if (supplierDetails.getName() != null && !supplierDetails.getName().trim().isEmpty()) {
            Optional<Supplier> existing = supplierRepository.findByName(supplierDetails.getName());
            if (existing.isPresent() && !existing.get().getId().equals(id)) {
                throw new IllegalArgumentException("Another supplier with this name already exists");
            }
            supplier.setName(supplierDetails.getName());
        }
        
        // Update the new data
        if (supplierDetails.getContactInfo() != null) {
            supplier.setContactInfo(supplierDetails.getContactInfo());
        }
        
        // --- Add these lines here ---
        if (supplierDetails.getPhone() != null) {
            supplier.setPhone(supplierDetails.getPhone());
        }
        
        if (supplierDetails.getEmail() != null) {
            supplier.setEmail(supplierDetails.getEmail());
        }
        
        if (supplierDetails.getAddress() != null) {
            supplier.setAddress(supplierDetails.getAddress());
        }
        // -------------------------
        
        return supplierRepository.save(supplier);
    }

    public void deleteSupplier(Long id) {
        Supplier supplier = getSupplierById(id);
        
        // Prevent deleting the supplier if it is linked to products (Integrity Constraint)
        if (supplier.getProducts() != null && !supplier.getProducts().isEmpty()) {
            throw new IllegalArgumentException("Cannot delete a supplier linked to products in the warehouse. Change the products' supplier first.");
        }
        
        supplierRepository.delete(supplier);
    }
}