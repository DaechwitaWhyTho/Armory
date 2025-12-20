package Armory;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class financeManager {
    /**
     * Calculates the total profit for the owner.
     * Profit = Revenue from shops (SALE_TO_SHOP) - Production costs (PRODUCTION)
     */
    public static double calculateOwnerProfit() {
        double productionCosts = 0.0;
        double salesToShops = 0.0;
        List<Transaction> allTransactions = Transaction.getAllTransactions();
        for (Transaction t : allTransactions) {
            if (t.getType().equals("PRODUCTION")) {
                productionCosts -= t.getAmount(); // Negative
            } else if (t.getType().equals("SALE_TO_SHOP")) {
                salesToShops += t.getAmount(); // Positive
            }
        }
        return salesToShops + productionCosts; // Costs are negative, so this subtracts
    }

    /**
     * Calculates the profit for a specific shop.
     * Profit = Revenue from customers (SALE_TO_CUSTOMER) - Cost of buying from owner (SALE_TO_SHOP)
     */
    public static double calculateShopProfit(String shopId) {
        double costsFromOwner = 0.0;
        double salesToCustomers = 0.0;
        List<Transaction> allTransactions = Transaction.getAllTransactions();
        for (Transaction t : allTransactions) {
            if (t.getShopId() != null && t.getShopId().equals(shopId)) {
                if (t.getType().equals("SALE_TO_SHOP")) {
                    costsFromOwner -= t.getAmount(); // Negative
                } else if (t.getType().equals("SALE_TO_CUSTOMER")) {
                    salesToCustomers += t.getAmount(); // Positive
                }
            }
        }
        return salesToCustomers + costsFromOwner; // Costs are negative
    }

    // /**
    //  * Records production cost when owner procures products.
    //  */
    // public static void recordProductionCost(String productId, int quantity) {
    //     Product product = ObjectRepository.getObjectById(productId);
    //     if (product != null) {
    //         double cost = -product.getProductionCost() * quantity;
    //         new Transaction(UUID.randomUUID().toString().substring(0, 8), "PRODUCTION", null, productId, quantity, cost);
    //     }
    // }
}