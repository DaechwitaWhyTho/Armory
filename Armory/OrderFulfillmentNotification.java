package arm.dealer;

import java.io.Serializable;

public class OrderFulfillmentNotification implements Serializable {
    private String shopId;
    private String productId;
    private int quantity;

    public OrderFulfillmentNotification(String shopId, String productId, int quantity) {
        this.shopId = shopId;
        this.productId = productId;
        this.quantity = quantity;
    }

    public String getShopId() {
        return shopId;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }
}