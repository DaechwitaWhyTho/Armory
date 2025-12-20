package Armory;

public class ShopProduct {
    private String productId;
    private String productName;
    private int shopQuantity;  // Quantity specific to this shop
    private double sellingPrice;  // Price specific to this shop

    public ShopProduct(String productId, String productName, int shopQuantity, double sellingPrice) {
        this.productId = productId;
        this.productName = productName;
        this.shopQuantity = shopQuantity;
        this.sellingPrice = sellingPrice;
    }

    // Getters
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getShopQuantity() { return shopQuantity; }
    public double getSellingPrice() { return sellingPrice; }
}
