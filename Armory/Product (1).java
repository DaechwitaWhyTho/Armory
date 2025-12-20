package arm.dealer;

import static arm.dealer.ObjectRepository.saveProductsToFile;

public class Product {
    private String productId;
    private String name;
    private String category;
    private double productionCost; // Cost to owner for producing/procuring
    private double purchasePrice; // Wholesale price shops pay
    private double sellingPrice; // Price shops sell to customers
    private int quantity; // Quantity in owner's inventory

    public Product(String productId, String name, String category, double productionCost, double purchasePrice,
            double sellingPrice, int quantity) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.productionCost = productionCost;
        this.purchasePrice = purchasePrice;
        this.sellingPrice = sellingPrice;
        this.quantity = quantity;
    }

    // Getters and Setters

    public double getProductionCost() {
        return productionCost;
    }

    public void setProductionCost(double productionCost) {
        this.productionCost = productionCost;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(double purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void restock(int amount) {
        if (amount > 0) {
            this.quantity += amount;
            saveProductsToFile();
        }
    }

    public void reduceStock(int amount) {
        if (amount > 0 && this.quantity >= amount) {
            this.quantity -= amount;
        } else {
            System.out.println("Cannot reduce stock: insufficient quantity or invalid amount.");
        }
    }

    @Override
    public String toString() {
        return "Product [productId=" + productId + ", name=" + name + ", category=" + category +
                ", productionCost=" + productionCost + ", purchasePrice=" + purchasePrice +
                ", sellingPrice=" + sellingPrice + ", quantity=" + quantity + "]";
    }

    public void printed() {
        System.out.println(this);
    }
}
