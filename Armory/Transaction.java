package Armory;

import java.io.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private String id;
    private String type; // PRODUCTION, SALE_TO_SHOP, SALE_TO_CUSTOMER
    private String shopId; // null for PRODUCTION
    private String productId;
    private int quantity;
    private double amount; // Positive for revenue, negative for costs
    private LocalDateTime time;

    private static final String FILE_NAME = "transactions.txt";

    public Transaction(String id, String type, String shopId, String productId, int quantity, double amount) {
        this.id = id;
        this.type = type;
        this.shopId = shopId;
        this.productId = productId;
        this.quantity = quantity;
        this.amount = amount;
        this.time = LocalDateTime.now();
        saveTransactionToFile();
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return id + "," + type + "," + (shopId != null ? shopId : "null") + "," + productId + "," + quantity + "," + amount + "," + time.format(formatter);
    }

   private void saveTransactionToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            bw.write(this.toString());
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error writing transaction to file: " + e.getMessage());
        }
    }

    public static ArrayList<Transaction> readAllTransactions() {
        ArrayList<Transaction> transactions = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader("src/Armory/transactions.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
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
                    t.time = time;
                    transactions.add(t);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading transactions: " + e.getMessage());
        }
        return transactions;
    }

     public static void displayTransactionHistory() {
        ArrayList<Transaction> transactions = readAllTransactions();
        for (Transaction t : transactions) {
            System.out.println(t);
        }
    }

    public String getId() { return id; }

    public String getType() { return type; }

    public String getShopId() { return shopId; }

    public String getProductId() { return productId; }

    public int getQuantity() { return quantity; }

    public double getAmount() { return amount; }

    public LocalDateTime getTime() { return time; }
}
