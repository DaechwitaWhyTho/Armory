package arm.dealer.Network;

import java.io.IOException;
import java.util.HashMap;

import arm.dealer.ChatController;
import arm.dealer.Order;
import arm.dealer.OrderFulfillmentNotification;
import arm.dealer.ShopDisplayController;
import arm.dealer.util.SocketWrapper;

import static arm.dealer.Order.cancelOrder;

public class ReadThread implements Runnable {
    private Thread thr;
    private SocketWrapper socketWrapper;
    private String clientName;
    private ChatController chatController;
    private boolean isServer;
    private HashMap<String, SocketWrapper> clientMap;
    private ShopDisplayController shopController; // Add reference to ShopDisplayController

    public ReadThread(SocketWrapper socketWrapper, String clientName, ChatController chatController,
            boolean isServer, HashMap<String, SocketWrapper> clientMap, ShopDisplayController shopController) {
        this.socketWrapper = socketWrapper;
        this.clientName = clientName;
        this.chatController = chatController;
        this.isServer = isServer;
        this.clientMap = clientMap;
        this.shopController = shopController;
        this.thr = new Thread(this);
        System.out.println("ReadThread initialized for client: " + clientName + ", isServer: " + isServer); // Debugging output
    }

    public void start() {
        thr.start();
    }

    public void run() {
        try {
            while (true) {
                Object obj = socketWrapper.read();
                System.out.println("ReadThread received: " + obj + " from " + clientName); // Debugging output
                if (obj instanceof String) {
                    String message = (String) obj;
                    if (isServer && clientMap != null) {
                        // Server forwards messages
                        if (message.startsWith("Shop")) {
                            SocketWrapper ownerSocket = clientMap.get("Owner");
                            if (ownerSocket != null) {
                                ownerSocket.write(clientName + ":" + message);
                            }
                        } else if (message.startsWith("Owner")) {
                            String[] parts = message.split(":");
                            if (parts.length > 1) {
                                String shopName = parts[0].replace("Owner->", "");
                                String msg = parts[1];
                                SocketWrapper shopSocket = clientMap.get(shopName);
                                if (shopSocket != null) {
                                    shopSocket.write("Owner:" + msg);
                                }
                            }
                        }
                    } else if (chatController != null) {
                        // Client displays messages
                        javafx.application.Platform.runLater(() -> {
                            String[] parts = message.split(":");
                            if (parts.length > 1) {
                                String sender = parts[0];
                                String msg = parts[1];
                                chatController.displayReceivedMessage(sender, msg);
                            }
                        });
                    }
                } else if (obj instanceof Order && isServer) {
                    Order order = (Order) obj;
                    if (!cancelOrder(order)){
                        order.saveOrderToFile();
                        socketWrapper.write("Order received: " + order.getOrderId());
                    }
                } else if (obj instanceof OrderFulfillmentNotification && !isServer) {
                    OrderFulfillmentNotification notification = (OrderFulfillmentNotification) obj;
                    System.out.println("Received OrderFulfillmentNotification for shop " + notification.getShopId() + ", product " + notification.getProductId() + ", quantity " + notification.getQuantity());
                    if (shopController != null) {
                        javafx.application.Platform.runLater(() -> {
                            System.out.println("Calling updateStock on shopController for product " + notification.getProductId());
                            shopController.updateStock(notification.getProductId(),
                                    notification.getQuantity());
                        });
                    }
                    else {
                        System.out.println("shopController is null, cannot update stock for product " + notification.getProductId());
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("ReadThread error " + e);
        } finally {
            try {
                socketWrapper.closeConnection();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
