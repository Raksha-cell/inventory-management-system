package com.ims.ims.exception;

/**
 * Exception when you do not have sufficient permissions
 * HTTP Status: 403 FORBIDDEN
 * 
 * Usage:
 * throw new AuthorizationException("You do not have sufficient permissions to delete this user");
 * throw new AuthorizationException("Only an administrator can perform this operation");
 * 
 * Examples:
 * - A regular user tries to delete all data
 * - An employee tries to modify another employee's salary
 * - An unauthorized user tries to access sensitive data
 */
public class AuthorizationException extends RuntimeException {
    
    private String requiredRole;
    private String action;
    
    /**
     * Constructor with a message only
     * @param message error message
     */
    public AuthorizationException(String message) {
        super(message);
    }
    
    /**
     * Constructor with a message and the original cause
     * @param message error message
     * @param cause original cause
     */
    public AuthorizationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Detailed constructor
     * @param action requested operation
     * @param requiredRole required role
     */
    public AuthorizationException(String action, String requiredRole) {
        super(String.format("Insufficient permissions. Operation: %s, required role: %s", action, requiredRole));
        this.action = action;
        this.requiredRole = requiredRole;
    }
    
    public String getRequiredRole() {
        return requiredRole;
    }
    
    public String getAction() {
        return action;
    }
}
 