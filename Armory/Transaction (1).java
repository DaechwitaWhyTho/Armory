package arm.dealer;

import javafx.event.ActionEvent;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Transaction {
    private String id;
    private String type; // PRODUCTION, SALE_TO_SHOP, SALE_TO_CUSTOMER
    private String shopId; // null for PRODUCTION, shopId for shop transactions
    private String productId;
    private int quantity;
    private double amount; // Positive for revenue, negative for costs
    private LocalDateTime time;

    private static final String FILE_NAME = "src/main/resources/arm/dealer/transactions.txt";
    private static final Object fileLock = new Object(); // For thread safety

    public Transaction(String id, String type, String shopId, String productId, int quantity, double amount) {
        this.id = id;
        this.type = type;
        this.shopId = shopId;
        this.productId = productId;
        this.quantity = quantity;
        this.amount = amount;
        this.time = LocalDateTime.now();
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return id + "," + type + "," + (shopId != null ? shopId : "null") + "," + productId + "," + quantity + "," + amount + "," + time.format(formatter);
    }

    // Static method to read all transactions without creating Transaction objects
    public static List<String> readTransactionLines() {
        List<String> lines = new ArrayList<>();
        synchronized (fileLock) {
            try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
                String line;
                while ((line = br.readLine()) != null) {
                    lines.add(line);
                }
            } catch (IOException e) {
                System.out.println("Error reading transactions: " + e.getMessage());
            }
        }
        return lines;
    }

    // Static method to parse a transaction line into a Transaction object
    public static Transaction parseTransaction(String line) {
        String[] parts = line.split(",");
        if (parts.length == 7) {
            String id = parts[0];
            String type = parts[1];
            String shopId = parts[2].equals("null") ? null : parts[2];
            String productId = parts[3];
            int qty = Integer.parseInt(parts[4]);
            double amount = Double.parseDouble(parts[5]);
            LocalDateTime time = LocalDateTime.parse(parts[6], DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            Transaction t = new Transaction(id, type, shopId, productId, qty, amount);
            t.time = time; // Set time to avoid overwriting with current time
            return t;
        }
        return null;
    }

    // Static method to save all transactions to file
    public static void saveAllTransactions(List<Transaction> transactions) {
        synchronized (fileLock) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
                for (Transaction t : transactions) {
                    bw.write(t.toString());
                    bw.newLine();
                }
                bw.flush();
            } catch (IOException e) {
                System.out.println("Error writing transactions to file: " + e.getMessage());
            }
        }
    }

    // Static method to get all transactions
    public static List<Transaction> getAllTransactions() {
        List<String> lines = readTransactionLines();
        List<Transaction> transactions = new ArrayList<>();
        for (String line : lines) {
            Transaction t = parseTransaction(line);
            if (t != null) {
                transactions.add(t);
            }
        }
        return transactions;
    }

    public static boolean deleteTransaction(String transactionId) {
        List<Transaction> transactions = getAllTransactions();
        Transaction toDelete = null;
        for (Transaction t : transactions) {
            if (t.getId().equals(transactionId)) {
                toDelete = t;
                break;
            }
        }
        if (toDelete == null) {
            System.out.println("Transaction not found: " + transactionId);
            return false;
        }

        Product product = ObjectRepository.getObjectById(toDelete.getProductId()); // Assume this method exists
        Shop shop = StoreRepository.getShopById(toDelete.getShopId()); // Assume this method exists

        synchronized (Transaction.class) {
            if (toDelete.getType().equals("SALE_TO_SHOP")) {
                product.restock(toDelete.getQuantity()); // Dealer stock increases
                shop.updateStock(toDelete.getProductId(), -toDelete.getQuantity()); // Shop stock decreases
            }
            else if (toDelete.getType().equals("PRODUCTION")) {
                product.restock(-toDelete.getQuantity()); // Dealer stock decreases
            }
            else if (toDelete.getType().equals("SALE_TO_CUSTOMER")){
                shop.updateStock(toDelete.getProductId(), toDelete.getQuantity()); // Shop stock increases
            }
            transactions.remove(toDelete);
            saveAllTransactions(transactions);
        }
        return true;
    }


    // Getters
    public String getId() { return id; }

    public String getType() { return type; }

    public String getShopId() { return shopId; }

    public String getProductId() { return productId; }

    public int getQuantity() { return quantity; }

    public double getAmount() { return amount; }

    public LocalDateTime getTime() { return time; }
}