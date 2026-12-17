package com.ims.ims.exception;

/**
 * Exception when authentication fails
 * HTTP Status: 401 UNAUTHORIZED
 * 
 * Usage:
 * throw new AuthenticationException("Incorrect username or password");
 * throw new AuthenticationException("User account is disabled");
 * 
 * Examples:
 * - Incorrect username
 * - Incorrect password
 * - Disabled account
 * - Session expired
 */
public class AuthenticationException extends RuntimeException {
    
    private String username;
    
    /**
     * Constructor with a message only
     * @param message error message
     */
    public AuthenticationException(String message) {
        super(message);
    }
    
    /**
     * Constructor with a message and the original cause
     * @param message error message
     * @param cause original cause
     */
    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Constructor with a message and username
     * @param username username that failed
     * @param message error message
     */
    public AuthenticationException(String username, String message) {
        super(String.format("Authentication failed for user '%s': %s", username, message));
        this.username = username;
    }
    
    public String getUsername() {
        return username;
    }
}