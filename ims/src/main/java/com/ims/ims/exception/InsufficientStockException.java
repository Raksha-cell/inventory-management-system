package com.ims.ims.exception;


 
/**
 * Exception when there is not enough stock
 * HTTP Status: 400 BAD_REQUEST
 * 
 * Usage:
 * throw new InsufficientStockException(
 *     "Insufficient stock",
 *     5,  // Available quantity
 *     10  // Requested quantity
 * );
 * 
 * Examples:
 * - Trying to sell more than the available quantity
 * - Trying to buy more than the account balance allows
 */
public class InsufficientStockException extends RuntimeException {
    
    private Integer availableStock;
    private Integer requestedStock;
    private Long productId;
    
    /**
     * Constructor with a message only
     * @param message error message
     */
    public InsufficientStockException(String message) {
        super(message);
    }
    
    /**
     * Constructor with a message and quantities
     * @param message error message
     * @param availableStock Available quantity
     * @param requestedStock Requested quantity
     */
    public InsufficientStockException(String message, Integer availableStock, Integer requestedStock) {
        super(String.format("%s. Available: %d, Requested: %d", message, availableStock, requestedStock));
        this.availableStock = availableStock;
        this.requestedStock = requestedStock;
    }
    
    /**
     * Constructor with a message, quantities and product ID
     * @param productId product ID
     * @param availableStock Available quantity
     * @param requestedStock Requested quantity
     */
    public InsufficientStockException(Long productId, Integer availableStock, Integer requestedStock) {
        super(String.format(
            "Insufficient stock for product #%d. Available: %d, Requested: %d",
            productId, availableStock, requestedStock
        ));
        this.productId = productId;
        this.availableStock = availableStock;
        this.requestedStock = requestedStock;
    }
    
    public Integer getAvailableStock() {
        return availableStock;
    }
    
    public Integer getRequestedStock() {
        return requestedStock;
    }
    
    public Long getProductId() {
        return productId;
    }
}
 