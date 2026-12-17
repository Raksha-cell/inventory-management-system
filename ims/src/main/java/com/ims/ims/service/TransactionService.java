package com.ims.ims.service;

import com.ims.ims.model.Transaction;
import com.ims.ims.model.TransactionType;
import com.ims.ims.model.Product;
import com.ims.ims.repository.TransactionRepository;
import com.ims.ims.repository.ProductRepository;
import com.ims.ims.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private ProductRepository productRepository;

    // Fixed tax rate (10%) as requested
    private static final BigDecimal TAX_RATE = new BigDecimal("0.10");

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 1. Retrieving basic data (Data Retrieval)
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    @Transactional(readOnly = true)
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public long countSales() {
        return transactionRepository.findAll().stream()
                .filter(t -> t.getTransactionType() == TransactionType.SALE).count();
    }

    @Transactional(readOnly = true)
    public long countPurchases() {
        return transactionRepository.findAll().stream()
                .filter(t -> t.getTransactionType() == TransactionType.PURCHASE).count();
    }

    /**
     * Fetch sales data distributed by category (for the Donut Chart)
     */
    @Transactional(readOnly = true)
    public Map<String, BigDecimal> getCategoryRevenueData() {
        return transactionRepository.findAll().stream()
                .filter(t -> t.getTransactionType() == TransactionType.SALE)
                .filter(t -> t.getProduct().getCategory() != null)
                .collect(Collectors.groupingBy(
                    t -> t.getProduct().getCategory().getName(),
                    Collectors.mapping(
                        t -> {
                            BigDecimal price = (t.getProduct().getSellPrice() != null)
                                    ? t.getProduct().getSellPrice() : BigDecimal.ZERO;
                            return price.multiply(new BigDecimal(t.getQuantity()));
                        },
                        Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                    )
                ));
    }

    

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 2. Financial Engine
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * Total revenue = sum of (quantity × selling price) for each sale
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalRevenue() {
        return transactionRepository.findAll().stream()
                .filter(t -> t.getTransactionType() == TransactionType.SALE)
                .map(t -> {
                    BigDecimal price = (t.getProduct().getSellPrice() != null) ? 
                                       t.getProduct().getSellPrice() : BigDecimal.ZERO;
                    return price.multiply(new BigDecimal(t.getQuantity()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calculate the tax due (10% of total revenue)
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateTaxAmount() {
        return calculateTotalRevenue().multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Total purchase costs = sum of (quantity × cost price)
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalCosts() {
        return transactionRepository.findAll().stream()
                .filter(t -> t.getTransactionType() == TransactionType.PURCHASE)
                .map(t -> {
                    BigDecimal cost = (t.getProduct().getCostPrice() != null) ? 
                                      t.getProduct().getCostPrice() : BigDecimal.ZERO;
                    return cost.multiply(new BigDecimal(t.getQuantity()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calculate total net profit (before tax)
     * Formula: Total sales - total purchases
     * Note: The controller deducts the tax only once
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateNetProfit() {
        return calculateTotalRevenue().subtract(calculateTotalCosts());
    }

    /**
     * Calculate the profit margin percentage (Profit Margin %)
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateProfitMargin() {
        BigDecimal revenue = calculateTotalRevenue();
        if (revenue.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;

        return calculateNetProfit().divide(revenue, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal(100))
                .setScale(1, RoundingMode.HALF_UP);
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 3. Search, charts and inventory management
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * Advanced transaction search by product name, SKU, or type
     */
    @Transactional(readOnly = true)
    public List<Transaction> searchTransactions(String search, String type) {
        List<Transaction> transactions;
        if (search != null && !search.trim().isEmpty()) {
            transactions = transactionRepository.findByProduct_NameContainingIgnoreCaseOrProduct_SkuContainingIgnoreCase(search, search);
        } else {
            transactions = transactionRepository.findAll();
        }

        if (type != null && !type.isEmpty() && !type.equalsIgnoreCase("ALL")) {
            try {
                TransactionType filterType = TransactionType.valueOf(type.toUpperCase());
                transactions = transactions.stream()
                        .filter(t -> t.getTransactionType() == filterType)
                        .collect(Collectors.toList());
            } catch (IllegalArgumentException e) {
                // Ignore the filter if the type is invalid
            }
        }

        return transactions.stream()
                .sorted((t1, t2) -> t2.getTransactionDate().compareTo(t1.getTransactionDate()))
                .collect(Collectors.toList());
    }

    /**
     * Fetch sales data filtered by time period (for the Sales Trend Chart)
     */
    @Transactional(readOnly = true)
    public Map<String, BigDecimal> getDailySalesData(String period) {
        LocalDateTime startDate = getStartDateForPeriod(period);
        return transactionRepository.findAll().stream()
                .filter(t -> t.getTransactionType() == TransactionType.SALE)
                .filter(t -> t.getTransactionDate().isAfter(startDate))
                .collect(Collectors.groupingBy(
                    t -> t.getTransactionDate().toLocalDate().toString(),
                    TreeMap::new,
                    Collectors.mapping(
                        t -> {
                            BigDecimal price = (t.getProduct().getSellPrice() != null)
                                    ? t.getProduct().getSellPrice() : BigDecimal.ZERO;
                            return price.multiply(new BigDecimal(t.getQuantity()));
                        },
                        Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                    )
                ));
    }

    /**
     * Fetch sales data for the last 30 days (for the Sales Trend Chart) - default version
     */
    @Transactional(readOnly = true)
    public Map<String, BigDecimal> getDailySalesData() {
        return getDailySalesData("month");
    }

    /**
     * Calculate net profit per category (Category Net Profit)
     * Formula: Σ (sellPrice - costPrice) × quantity for each SALE grouped by category
     */
    @Transactional(readOnly = true)
    public Map<String, BigDecimal> getCategoryNetProfitData() {
        return transactionRepository.findAll().stream()
                .filter(t -> t.getTransactionType() == TransactionType.SALE)
                .filter(t -> t.getProduct().getCategory() != null)
                .collect(Collectors.groupingBy(
                    t -> t.getProduct().getCategory().getName(),
                    Collectors.mapping(
                        t -> {
                            BigDecimal sell = (t.getProduct().getSellPrice() != null)
                                    ? t.getProduct().getSellPrice() : BigDecimal.ZERO;
                            BigDecimal cost = (t.getProduct().getCostPrice() != null)
                                    ? t.getProduct().getCostPrice() : BigDecimal.ZERO;
                            BigDecimal unitProfit = sell.subtract(cost);
                            return unitProfit.multiply(new BigDecimal(t.getQuantity()));
                        },
                        Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                    )
                ));
    }

    /**
     * Determine the start date based on the selected time period
     */
    private LocalDateTime getStartDateForPeriod(String period) {
        if (period == null) period = "month";
        return switch (period.toLowerCase()) {
            case "today" -> LocalDate.now().atStartOfDay();
            case "week" -> LocalDateTime.now().minusDays(7);
            case "year" -> LocalDateTime.now().minusYears(1);
            default -> LocalDateTime.now().minusDays(30); // month
        };
    }

    /**
     * Calculate today's total sales
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateDailySales() {
        LocalDate today = LocalDate.now();
        return transactionRepository.findAll().stream()
                .filter(t -> t.getTransactionType() == TransactionType.SALE)
                .filter(t -> t.getTransactionDate().toLocalDate().equals(today))
                .map(t -> {
                    BigDecimal price = (t.getProduct().getSellPrice() != null)
                            ? t.getProduct().getSellPrice() : BigDecimal.ZERO;
                    return price.multiply(new BigDecimal(t.getQuantity()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
         * Fetch all transactions performed by a given user (staff member)
         * Sorted by date, descending (newest to oldest)
         */
        @Transactional(readOnly = true)
        public List<Transaction> getUserTransactions(Long userId) {
            // Validate the ID, then fetch the list from the repository
            return transactionRepository.findByUserIdOrderByTransactionDateDesc(userId);
        }

    @Transactional(readOnly = true)
        public long countAllTransactions() {
            // Using the count() built into JpaRepository
            return transactionRepository.count(); 
        }

    /**
     * Create a new transaction and update the stock quantity (Core Logic)
     */
    public Transaction createTransaction(Transaction transaction) {
        Product product = productRepository.findById(transaction.getProduct().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        int currentStock = product.getStockQuantity();
        int transactionQty = transaction.getQuantity();

        // Save the quantity before the change (for tracking)
        transaction.setPreviousQuantity(currentStock);

        // Update stock based on the transaction type
        switch (transaction.getTransactionType()) {
            case SALE:
            case WITHDRAWAL:
                if (currentStock < transactionQty) {
                    throw new IllegalArgumentException("Not enough stock! Remaining: " + currentStock);
                }
                product.setStockQuantity(currentStock - transactionQty);
                break;
            case PURCHASE:
            case ADDITION:
            case RETURN:
                product.setStockQuantity(currentStock + transactionQty);
                break;
            case ADJUSTMENT:
                // Adjustment: set the quantity directly
                product.setStockQuantity(transactionQty);
                break;
        }

        // Save the quantity after the change (for tracking)
        transaction.setNewQuantity(product.getStockQuantity());

        productRepository.save(product); // Update the products table
        return transactionRepository.save(transaction); // Save the transaction
    }

    public void deleteTransaction(Long id) {
        transactionRepository.deleteById(id);
    }
}