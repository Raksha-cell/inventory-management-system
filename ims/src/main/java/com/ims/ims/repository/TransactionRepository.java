package com.ims.ims.repository;
 
import com.ims.ims.model.Transaction;
import com.ims.ims.model.TransactionType;
import com.ims.ims.model.Product;
import com.ims.ims.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.time.LocalDateTime;
 
/**
 * Repository for managing transaction data
 * 
 * This Repository is very important for tracking all inventory operations
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    /**
     * Get all transactions for a given product
     * SELECT * FROM transactions WHERE product_id = ?
     * 
     * @param product - the product
     * @return list of all of the product's transactions
     */
    List<Transaction> findByProduct(Product product);

    List<Transaction> findByUserIdOrderByTransactionDateDesc(Long userId);
    
    /**
     * Get all transactions for a given user
     * SELECT * FROM transactions WHERE user_id = ?
     * 
     * @param user - the user
     * @return list of all of the user's transactions
     */
    List<Transaction> findByUser(User user);
    
    /**
     * Get all transactions of a given type
     * SELECT * FROM transactions WHERE transaction_type = ?
     * 
     * @param transactionType - transaction type (PURCHASE, SALE, etc.)
     * @return list of all transactions of this type
     */
    List<Transaction> findByTransactionType(TransactionType transactionType);
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // JPQL queries (path updated from .productId to .id)
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    @Query("SELECT t FROM Transaction t WHERE t.transactionDate BETWEEN :startDate AND :endDate ORDER BY t.transactionDate DESC")
    List<Transaction> findByTransactionDateBetween(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    /**
     * Path update: t.product.id
     */
    @Query("SELECT t FROM Transaction t WHERE t.product.id = :productId AND " +
           "t.transactionDate BETWEEN :startDate AND :endDate ORDER BY t.transactionDate DESC")
    List<Transaction> findProductTransactionsByDateRange(
        @Param("productId") Long productId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    /**
     * Path update: t.product.id
     */
    @Query("SELECT t FROM Transaction t WHERE t.product.id = :productId " +
           "ORDER BY t.transactionDate DESC LIMIT 1")
    List<Transaction> findLatestTransactionForProduct(@Param("productId") Long productId);
    
    long countByTransactionType(TransactionType transactionType);
    
    List<Transaction> findByNotesContainingIgnoreCase(String notes);
    
    /**
     * Path update: t.product.id for aggregation (SALE)
     */
    @Query("SELECT COALESCE(SUM(t.quantity), 0) FROM Transaction t " +
           "WHERE t.product.id = :productId AND t.transactionType = 'SALE'")
    Integer getTotalSalesQuantity(@Param("productId") Long productId);
    
    /**
     * Path update: t.product.id for aggregation (PURCHASE)
     */
    @Query("SELECT COALESCE(SUM(t.quantity), 0) FROM Transaction t " +
           "WHERE t.product.id = :productId AND t.transactionType = 'PURCHASE'")
    Integer getTotalPurchaseQuantity(@Param("productId") Long productId);

    // This is the line that connects the controller to the database
    List<Transaction> findByProduct_NameContainingIgnoreCaseOrProduct_SkuContainingIgnoreCase(String name, String sku);

}