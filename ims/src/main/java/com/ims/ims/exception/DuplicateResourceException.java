package com.ims.ims.exception;


 
/**
 * Exception when trying to create duplicate data
 * HTTP Status: 409 CONFLICT
 * 
 * Usage:
 * throw new DuplicateResourceException("A product with SKU: P001 already exists");
 * throw new DuplicateResourceException("A user named: ahmed already exists");
 * 
 * Examples:
 * - Duplicate SKU
 * - Duplicate username
 * - Duplicate email
 * - Duplicate category name
 */
public class DuplicateResourceException extends RuntimeException {
    
    private String fieldName;
    private Object fieldValue;
    
    /**
     * Constructor with a message only
     * @param message error message
     */
    public DuplicateResourceException(String message) {
        super(message);
    }
    
    /**
     * Constructor with a message and the original cause
     * @param message error message
     * @param cause original cause
     */
    public DuplicateResourceException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Detailed constructor
     * @param fieldName field name (sku, username, email...)
     * @param fieldValue field value
     */
    public DuplicateResourceException(String fieldName, Object fieldValue) {
        super(String.format("The value '%s' already exists for field: %s", fieldValue, fieldName));
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }
    
    public String getFieldName() {
        return fieldName;
    }
    
    public Object getFieldValue() {
        return fieldValue;
    }
}