package Armory;

import java.util.ArrayList;

public class Inventory {
    private ArrayList<Product> products;

    public Inventory() {
        products = new ArrayList<>();
    }

    public void addProduct(Product p) {
        Product weSell = getProduct(p.getProductId());
        if(weSell != null) {
            weSell.restock(p.getQuantity());
        }
        else {
            products.add(p);
            // Record production cost
            financeManager.recordProductionCost(p.getProductId(), p.getQuantity());
        }
    }

    public boolean sellProduct(String productId, int qty) {
        Product p = getProduct(productId);
        if(p != null && p.getQuantity() >= qty) {
            p.reduceStock(qty);
            return true;
        }
        System.out.println("Sale failed: insufficient stock.");
        return false;
    }

    public Product getProduct(String productId) {
        for(Product p : products) {
            if(p.getProductId().equals(productId)) {
                return p;
            }
        }
        return null;
    }

    public void displayInventory() {
        System.out.println("Owner's Inventory:");
        for (Product p : products) {
            p.printed();
        }
    }
}

