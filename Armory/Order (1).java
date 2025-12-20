package arm.dealer;

import java.io.*;
import java.util.ArrayList;

public class Order implements Serializable {
    private String orderId;
    private String shopId;
    private String productId;
    private int quantity;
    private double totalCost; // purchasePrice * quantity
    private boolean fulfilled;
    private static final String FILE_NAME = "src/main/resources/arm/dealer/order.txt";
    private static final Object fileLock = new Object();

    public Order(String orderId, String shopId, String productId, int quantity, double purchasePrice) {
        this(orderId, shopId, productId, quantity, purchasePrice * quantity, false);
        //saveOrderToFile(); // Only save NEW orders
    }

    public Order(String orderId, String shopId, String productId, int quantity,
            double totalCost, boolean fulfilled) {
        this.orderId = orderId;
        this.shopId = shopId;
        this.productId = productId;
        this.quantity = quantity;
        this.totalCost = totalCost;
        this.fulfilled = fulfilled;
        // DON'T call saveOrderToFile() here
    }

    public String getOrderId() {
        return orderId;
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

    public double getTotalCost() {
        return totalCost;
    }

    public boolean isFulfilled() {
        return fulfilled;
    }

    public void setFulfilled(boolean fulfilled) {
        this.fulfilled = fulfilled;
        // updateOrderFile();
    }

    @Override
    public String toString() {
        return orderId + "," + shopId + "," + productId + "," + quantity + "," + totalCost + "," + fulfilled;
    }

    public void saveOrderToFile() {
        synchronized (fileLock) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
                bw.write(this.toString());
                bw.newLine();
            } catch (IOException e) {
                System.out.println("Error saving order: " + e.getMessage());
            }
        }
    }

    public static boolean cancelOrder(Order order) {
        ArrayList<Order> orders = readAllOrders();
        Order toCancel = null;
        for (Order o : orders) {
            if (o.getOrderId().equals(order.getOrderId()) && !o.isFulfilled()) {
                toCancel = o;
                break;
            }
        }
        if (toCancel == null) {
            System.out.println("Pending order not found or already fulfilled: " + order.getOrderId());
            return false;
        }
        synchronized (fileLock) {
            orders.remove(toCancel);
            updateOrderFile(orders);
        }
        return true;
    }

    public static void updateOrderFile(ArrayList<Order> orders) {
        synchronized (fileLock) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
                for (Order order : orders) {
                    bw.write(order.toString());
                    bw.newLine();
                }
            } catch (IOException e) {
                System.out.println("Error updating order file: " + e.getMessage());
            }
        }
    }

    public static ArrayList<Order> readAllOrders() {
        ArrayList<Order> orders = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 6) {
                    orders.add(
                            new Order(
                                    parts[0],
                                    parts[1],
                                    parts[2],
                                    Integer.parseInt(parts[3]),
                                    Double.parseDouble(parts[4]),
                                    Boolean.parseBoolean(parts[5])));
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading orders: " + e.getMessage());
        }
        return orders;
    }
}