package com.ims.ims.controller;

import com.ims.ims.model.Transaction;
import com.ims.ims.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for managing the transaction log (Transactions)
 * Connects the Dashboard and the real financial data
 */
@RestController
@RequestMapping("/api/transactions")
@io.swagger.v3.oas.annotations.tags.Tag(name = "Transaction Management", description = "REST APIs for inventory stock movements and audit trails")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 1. Read operations (Read Operations)
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

@GetMapping("/count")
    public ResponseEntity<Long> getTransactionCount() {
        long count = transactionService.countAllTransactions();
        return ResponseEntity.ok(count);
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 2. Financial engine for the charts (Financial Analytics)
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * Get a complete financial summary (revenue, costs, net profit)
     * Very useful for updating the data of the Charts via JavaScript
     */
    @GetMapping("/stats/summary")
    public ResponseEntity<Map<String, BigDecimal>> getFinancialSummary() {
        return ResponseEntity.ok(Map.of(
            "totalRevenue", transactionService.calculateTotalRevenue(),
            "totalCosts", transactionService.calculateTotalCosts(),
            "netProfit", transactionService.calculateNetProfit()
        ));
    }

    @GetMapping("/stats/revenue")
    public ResponseEntity<BigDecimal> getTotalRevenue() {
        return ResponseEntity.ok(transactionService.calculateTotalRevenue());
    }

    @GetMapping("/stats/profit")
    public ResponseEntity<BigDecimal> getNetProfit() {
        return ResponseEntity.ok(transactionService.calculateNetProfit());
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 3. Write operations
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * Create a new transaction (sale, purchase, return)
     * Note: this operation automatically updates the product quantity in stock
     */
    @PostMapping
    public ResponseEntity<?> createTransaction(@RequestBody Transaction transaction) {
        try {
            Transaction created = transactionService.createTransaction(transaction);
            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            // If the stock is insufficient (for sales)
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error executing the operation");
        }
    }

    /**
     * Delete a transaction record (use with caution)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.ok("Record deleted successfully");
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 4. Operation type breakdown (Operation Breakdown)
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    @GetMapping("/stats/sales-count")
    public ResponseEntity<Long> getSalesCount() {
        return ResponseEntity.ok(transactionService.countSales());
    }

    @GetMapping("/stats/purchases-count")
    public ResponseEntity<Long> getPurchasesCount() {
        return ResponseEntity.ok(transactionService.countPurchases());
    }
}