package com.ims.ims.exception;

 
/**
 * Exception when trying to perform an invalid or disallowed operation
 * HTTP Status: 400 BAD_REQUEST
 * 
 * Usage:
 * throw new InvalidOperationException("Cannot delete a category that contains products");
 * throw new InvalidOperationException("Cannot delete a supplier used in products");
 * 
 * Examples:
 * - Deleting a category that contains products
 * - Deleting a supplier that is in use
 * - Modifying a completed transaction
 */
public class InvalidOperationException extends RuntimeException {
    
    private String operation;
    private String reason;
    
    /**
     * Constructor with a message only
     * @param message error message
     */
    public InvalidOperationException(String message) {
        super(message);
    }
    
    /**
     * Constructor with a message and the original cause
     * @param message error message
     * @param cause original cause
     */
    public InvalidOperationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Detailed constructor
     * @param operation operation name (delete, edit...)
     * @param reason reason the operation is prevented
     */
    public InvalidOperationException(String operation, String reason) {
        super(String.format("Cannot perform %s: %s", operation, reason));
        this.operation = operation;
        this.reason = reason;
    }
    
    public String getOperation() {
        return operation;
    }
    
    public String getReason() {
        return reason;
    }
}