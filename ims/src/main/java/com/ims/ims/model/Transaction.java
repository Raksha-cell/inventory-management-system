
package com.ims.ims.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
/**
 * Transaction model (inventory operations)
 * 
 * Every inventory operation (add, withdraw, sell, etc.) is recorded here
 * to track the full history of the inventory
 */
@Entity
@Table(name = "transactions")

public class Transaction {
    
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // Fields
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private Long id;
    
    // Relationship with the product
    // Each transaction relates to one product
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnoreProperties("transactions") // Prevents the product from trying to open the transactions list again
    private Product product;
    
    // Relationship with the user
    // Each transaction must be performed by a specific user
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"transactions", "password"}) // Prevents the user from re-opening the transactions and hides the password for security
    private User user;
    
    // Transaction type (add, withdraw, sell, etc.)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Transaction type is required")
    @Column(name = "transaction_type", length = 20)
    private TransactionType transactionType;
    
    // Affected quantity
    @Min(value = 1, message = "Quantity must be greater than zero")
    @Column(nullable = false)
    private Integer quantity;
    
    // Notes about the transaction
    @Column(columnDefinition = "TEXT")
    private String notes;
    
    // Transaction date and time
    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate = LocalDateTime.now();
    
    // Quantity before the transaction (for tracking)
    @Column(name = "previous_quantity")
    private Integer previousQuantity;
    
    // Quantity after the transaction (for tracking)
    @Column(name = "new_quantity")
    private Integer newQuantity;
    
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // Constructors
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    
    public Transaction() {}
    
    public Transaction(Product product, User user, TransactionType transactionType,
                      Integer quantity, String notes, Integer previousQuantity, 
                      Integer newQuantity) {
        this.product = product;
        this.user = user;
        this.transactionType = transactionType;
        this.quantity = quantity;
        this.notes = notes;
        this.previousQuantity = previousQuantity;
        this.newQuantity = newQuantity;
    }
    
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // Getters and Setters
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Product getProduct() {
        return product;
    }
    
    public void setProduct(Product product) {
        this.product = product;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public TransactionType getTransactionType() {
        return transactionType;
    }
    
    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }
    
    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }
    
    public Integer getPreviousQuantity() {
        return previousQuantity;
    }
    
    public void setPreviousQuantity(Integer previousQuantity) {
        this.previousQuantity = previousQuantity;
    }
    
    public Integer getNewQuantity() {
        return newQuantity;
    }
    
    public void setNewQuantity(Integer newQuantity) {
        this.newQuantity = newQuantity;
    }
    
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // Helper Methods
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    
    // Calculate the change in quantity
    public Integer getQuantityChange() {
        if (previousQuantity == null || newQuantity == null) {
            return null;
        }
        return newQuantity - previousQuantity;
    }
    
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // Override Methods
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    
    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", product=" + (product != null ? product.getName() : null) +
                ", user=" + (user != null ? user.getUsername() : null) +
                ", transactionType=" + transactionType +
                ", quantity=" + quantity +
                ", transactionDate=" + transactionDate +
                ", previousQuantity=" + previousQuantity +
                ", newQuantity=" + newQuantity +
                '}';
    }
}
