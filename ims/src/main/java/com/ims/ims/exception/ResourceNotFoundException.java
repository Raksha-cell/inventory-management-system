package com.ims.ims.exception;

/**
 * Exception when the requested data is not found
 * HTTP Status: 404 NOT_FOUND
 * 
 * Usage:
 * throw new ResourceNotFoundException("Product not found with ID: " + id);
 * throw new ResourceNotFoundException("User not found: " + username);
 * 
 * Examples:
 * - Product not found
 * - Category not found
 * - Supplier not found
 * - User not found
 */
public class ResourceNotFoundException extends RuntimeException {
    
    private String resourceName;
    private String fieldName;
    private Object fieldValue;
    
    /**
     * Constructor with a message only
     * @param message error message
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    /**
     * Constructor with a message and the original cause
     * @param message error message
     * @param cause original cause
     */
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Detailed constructor with resource data
     * @param resourceName resource name (Product, User, Category...)
     * @param fieldName field name (id, username, sku...)
     * @param fieldValue field value
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found: %s = %s", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }
    
    public String getResourceName() {
        return resourceName;
    }
    
    public String getFieldName() {
        return fieldName;
    }
    
    public Object getFieldValue() {
        return fieldValue;
    }
}