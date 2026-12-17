package com.ims.ims.model;

/**
 * Defines the different roles in the system
 * 
 * Every user must have exactly one role
 */
public enum Role {
    ADMIN("System Administrator"),           // Full permissions
    STAFF("Staff");                   // Limited permissions
    
    private final String displayName;
    
    Role(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}