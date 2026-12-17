package com.ims.ims.exception;

/**
 * Exception when the submitted data is invalid
 * HTTP Status: 400 BAD_REQUEST
 * 
 * Usage:
 * throw new InvalidDataException("Product price must be positive");
 * throw new InvalidDataException("Password is too weak");
 * 
 * Examples:
 * - Negative price
 * - Negative quantity
 * - Invalid email
 * - Empty password
 */
public class InvalidDataException extends RuntimeException {
    
    private String fieldName;
    
    /**
     * Constructor with a message only
     * @param message error message
     */
    public InvalidDataException(String message) {
        super(message);
    }
    
    /**
     * Constructor with a message and the original cause
     * @param message error message
     * @param cause original cause
     */
    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Detailed constructor
     * @param fieldName name of the field with the error
     * @param message detailed message
     */
    public InvalidDataException(String fieldName, String message) {
        super(String.format("Field '%s' is invalid: %s", fieldName, message));
        this.fieldName = fieldName;
    }
    
    public String getFieldName() {
        return fieldName;
    }
}