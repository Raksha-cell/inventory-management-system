
// ================================================================================
// 2️⃣ SUPPLIER CONTROLLER
// ================================================================================
 
package com.ims.ims.controller;
 
import com.ims.ims.model.Supplier;
import com.ims.ims.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
 
/**
 * Controller for managing suppliers
 * 
 * Endpoints:
 * - GET    /api/suppliers                → Get all suppliers
 * - GET    /api/suppliers/{id}           → Get a supplier by ID
 * - GET    /api/suppliers/search?name=   → Search for suppliers
 * - POST   /api/suppliers                → Create a new supplier
 * - PUT    /api/suppliers/{id}           → Update a supplier
 * - DELETE /api/suppliers/{id}           → Delete a supplier
 */
@RestController
@RequestMapping("/api/suppliers")
@io.swagger.v3.oas.annotations.tags.Tag(name = "Supplier Management", description = "REST APIs for suppliers and vendor relations")
public class SupplierController {
    
    @Autowired
    private SupplierService supplierService;
    
    /**
     * GET /api/suppliers
     */
    @GetMapping
    public ResponseEntity<List<Supplier>> getAllSuppliers() {
        List<Supplier> suppliers = supplierService.getAllSuppliers();
        return ResponseEntity.ok(suppliers);
    }
    
    /**
     * GET /api/suppliers/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Supplier> getSupplierById(@PathVariable Long id) {
        Supplier supplier = supplierService.getSupplierById(id);
        return ResponseEntity.ok(supplier);
    }
    
    /**
     * GET /api/suppliers/search?name=Sam
     * Search for suppliers
     */
    @GetMapping("/search")
    public ResponseEntity<List<Supplier>> searchSuppliers(
        @RequestParam(name = "name") String namePattern
    ) {
        List<Supplier> suppliers = supplierService.searchSuppliers(namePattern);
        return ResponseEntity.ok(suppliers);
    }
    
    /**
     * POST /api/suppliers
     */
    @PostMapping
    public ResponseEntity<Supplier> createSupplier(@RequestBody Supplier supplier) {
        Supplier created = supplierService.createSupplier(supplier);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    /**
     * PUT /api/suppliers/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Supplier> updateSupplier(
        @PathVariable Long id,
        @RequestBody Supplier supplierDetails
    ) {
        Supplier updated = supplierService.updateSupplier(id, supplierDetails);
        return ResponseEntity.ok(updated);
    }
    
    /**
     * DELETE /api/suppliers/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSupplier(@PathVariable Long id) {
        supplierService.deleteSupplier(id);
        return ResponseEntity.ok("Supplier deleted successfully");
    }
}
 