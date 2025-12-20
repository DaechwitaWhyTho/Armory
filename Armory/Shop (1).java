package arm.dealer;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class Shop {
    private String shopId;
    private String name;
    private HashMap<String, Integer> shopStock; // ProductId -> Quantity
    private static final String FILE_NAME = "src/main/resources/arm/dealer/shops.txt";

    public Shop(String shopId, String name, HashMap<String, Integer> shopStock) {
        this.shopId = shopId;
        this.name = name;
        this.shopStock = shopStock;
    }

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public HashMap<String, Integer> getShopStock() {
        return shopStock;
    }

    public void setShopStock(HashMap<String, Integer> shopStock) {
        this.shopStock = shopStock;
    }

    public void purchaseFromOwner(String productId, int quantity) {
        synchronized (this) {
            Product product = ObjectRepository.getObjectById(productId);
            if (product != null && product.getQuantity() >= quantity) {
                // Create order (handled separately in Order class)
                // For now, assume direct purchase
                shopStock.put(productId, shopStock.getOrDefault(productId, 0) + quantity);
                product.reduceStock(quantity);
                ObjectRepository.saveProductsToFile();
                // Record transaction: cost for shop
                List<Transaction> allTransactions = Transaction.getAllTransactions();
                allTransactions.add(new Transaction(
                        UUID.randomUUID().toString().substring(0, 8),
                        "SALE_TO_SHOP",
                        shopId,
                        productId,
                        quantity,
                        product.getPurchasePrice() * quantity));
                Transaction.saveAllTransactions(allTransactions);
                saveStockToFile();
            } else {
                System.out.println("Purchase failed: insufficient stock in owner's inventory.");
            }
        }
    }

    public boolean sellProduct(String productId, int quantity) {
        synchronized (this) {
            Integer currentStock = shopStock.get(productId);
            if (currentStock != null && currentStock >= quantity) {
                shopStock.put(productId, currentStock - quantity);
                Product product = ObjectRepository.getObjectById(productId);
                if (product != null) {
                    double revenue = product.getSellingPrice() * quantity; // Use shop-specific price if available
                    List<Transaction> allTransactions = Transaction.getAllTransactions();
                    allTransactions.add(new Transaction(
                            UUID.randomUUID().toString().substring(0, 8),
                            "SALE_TO_CUSTOMER",
                            shopId,
                            productId,
                            quantity,
                            revenue
                    ));
                    Transaction.saveAllTransactions(allTransactions);
                    saveStockToFile();
                    return true;
                }
            }
            System.out.println("Sale failed: insufficient stock or product not found.");
            return false;
        }
    }

    public void displayStock() {
        System.out.println("Stock for " + name + " (ID: " + shopId + "):");
        for (String productId : shopStock.keySet()) {
            Product p = ObjectRepository.getObjectById(productId);
            if (p != null) {
                System.out.println(p.getName() + ": " + shopStock.get(productId));
            }
        }
    }

    public int getStock(String productId) {
        return shopStock.getOrDefault(productId, 0);
    }

    public void updateStock(String productId, int quantity) {
        synchronized (this) { // Ensure thread safety
            System.out.println("Updating stock for product " + productId + ", quantity " + quantity);
            shopStock.merge(productId, quantity, Integer::sum);
            if (shopStock.get(productId) <= 0) {
                shopStock.remove(productId);
            }
            System.out.println("Shop: Stock after update - " + shopId + ": " + shopStock);
            saveStockToFile();
        }
    }

    private void saveStockToFile() {
        File file = new File(FILE_NAME);
        System.out.println("Saving shop stock to file: " + file.getAbsolutePath()); // Debugging
        long lastModifiedBefore = file.exists() ? file.lastModified() : 0; // Debugging
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (Shop shop : StoreRepository.getAllShops().values()) {
                StringBuilder stockStr = new StringBuilder();
                for (String pid : shop.getShopStock().keySet()) {
                    stockStr.append(pid).append(":").append(shop.getShopStock().get(pid)).append(";");
                }
                if (stockStr.length() > 0)
                    stockStr.deleteCharAt(stockStr.length() - 1);
                bw.write(shop.getShopId() + "," + shop.getName() + "," + stockStr);
                bw.newLine();
            }
            bw.flush();
            System.out.println("Successfully saved shop stock to " + file.getAbsolutePath()); // Debugging
            if (file.exists()) {
                System.out.println("Confirmed: shops.txt exists at " + file.getAbsolutePath() + ", last modified: "
                        + file.lastModified());
                if (lastModifiedBefore != file.lastModified()) {
                    System.out.println("Confirmed: shops.txt was modified");
                } else {
                    System.err.println("Warning: shops.txt not modified (timestamp unchanged)");
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving shop stock to: " + file.getAbsolutePath() + " - " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public String toString() {
        return "Shop [shopId=" + shopId + ", name=" + name + ", shopStock=" + shopStock + "]";
    }
}
