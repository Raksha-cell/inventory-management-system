package com.ims.ims.exception;

/**
 * General exception for any business logic error
 * HTTP Status: 422 UNPROCESSABLE_ENTITY
 * 
 * Usage:
 * throw new BusinessLogicException("Cannot delete this record because it is linked to other data");
 * throw new BusinessLogicException("The operation conflicts with system rules");
 * 
 * Examples:
 * - Trying to transfer more than the balance
 * - Trying to delete linked data
 * - Trying to perform an operation that conflicts with the current state
 */
public class BusinessLogicException extends RuntimeException {
    
    private String businessRule;
    
    /**
     * Constructor with a message only
     * @param message error message
     */
    public BusinessLogicException(String message) {
        super(message);
    }
    
    /**
     * Constructor with a message and the original cause
     * @param message error message
     * @param cause original cause
     */
    public BusinessLogicException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Constructor with a message and the violated business rule
     * @param message error message
     * @param businessRule violated rule
     */
    public BusinessLogicException(String message, String businessRule) {
        super(String.format("%s (violated rule: %s)", message, businessRule));
        this.businessRule = businessRule;
    }
    
    public String getBusinessRule() {
        return businessRule;
    }
}
 