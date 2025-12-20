package Armory;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ObjectRepository {
    private static final Map<String, Product> map = new HashMap<>();

    static {
        loadFromFile("src/Armory/product.txt");
    }

    private static void loadFromFile(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 7) { // Updated for productionCost
                    String id = parts[0];
                    String name = parts[1];
                    String category = parts[2];
                    double productionCost = Double.parseDouble(parts[3]);
                    double purchasePrice = Double.parseDouble(parts[4]);
                    double sellingPrice = Double.parseDouble(parts[5]);
                    int quantity = Integer.parseInt(parts[6]);
                    Product p = new Product(id, name, category, productionCost, purchasePrice, sellingPrice, quantity);
                    map.put(name.toLowerCase(), p);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Product getObjectByName(String name) {
        return map.getOrDefault(name.toLowerCase(), null);
    }

    public static String[] getAllProductNames() {
        return map.keySet().toArray(new String[0]);
    }

    public static Product getObjectById(String productId) {
        return map.values().stream()
                .filter(p -> p.getProductId().equals(productId))
                .findFirst()
                .orElse(null);
    }

    public static void recordProductionCost(String productId, int quantity) {
        Product product = ObjectRepository.getObjectById(productId);
        if (product != null) {
            double cost = product.getProductionCost() * quantity;
            List<Transaction> allTransactions = Transaction.getAllTransactions();
            allTransactions.add(new Transaction(UUID.randomUUID().toString().substring(0, 8), "PRODUCTION", null,
                    productId, quantity, cost));
            Transaction.saveAllTransactions(allTransactions);
        }
    }

    public static void addProduct(String Id, int quantity) {
        Product weSell = getObjectById(Id);
        if (weSell != null) {
            weSell.restock(quantity);
            recordProductionCost(Id, quantity);
            saveProductsToFile();
        } else {
            System.out.println("Couldn't find the product");
        }
    }

    public static void saveProductsToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("src/main/resources/arm/dealer/product.txt"))) {
            for (Product p : map.values()) {
                bw.write(String.format("%s,%s,%s,%.2f,%.2f,%.2f,%d",
                        p.getProductId(), p.getName(), p.getCategory(), p.getProductionCost(),
                        p.getPurchasePrice(), p.getSellingPrice(), p.getQuantity()));
                bw.newLine();
                bw.flush();
            }
        } catch (IOException e) {
            System.out.println("Error saving products: " + e.getMessage());
        }
    }
}
