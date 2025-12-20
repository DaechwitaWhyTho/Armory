package Armory.Network;

import java.io.IOException;
import java.util.HashMap;

import Armory.ChatController;
import Armory.Order;
import Armory.OrderFulfillmentNotification;
import Armory.ShopChatController;
import Armory.ShopDisplayController;
import Armory.util.SocketWrapper;

import static Armory.Order.cancelOrder;

public class ReadThread implements Runnable {
    private Thread thr;
    private SocketWrapper socketWrapper;
    private String clientName;
    private ChatController chatController;
    private boolean isServer;
    private HashMap<String, SocketWrapper> clientMap;
    private ShopDisplayController shopController; // Add reference to ShopDisplayController
    private ShopChatController shopChatController; // Add reference to ShopChatController

    public ReadThread(SocketWrapper socketWrapper, String clientName, ChatController chatController,
            boolean isServer, HashMap<String, SocketWrapper> clientMap, ShopDisplayController shopController,
            ShopChatController shopChatController) {
        this.socketWrapper = socketWrapper;
        this.clientName = clientName;
        this.chatController = chatController;
        this.isServer = isServer;
        this.clientMap = clientMap;
        this.shopController = shopController;
        this.shopChatController = shopChatController;
        this.thr = new Thread(this);
        System.out.println("ReadThread initialized for client: " + clientName + ", isServer: " + isServer
                + ", shopChatController: " + shopChatController); // Debugging
        // output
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
                    String[] parts = message.split(":", 2);
                    // if (!isServer && shopController != null) {
                    if (parts.length < 2) {
                        System.out.println("Invalid message format: " + message);
                        continue;
                    }
                    String sender = parts[0];
                    String msg = parts[1];
                    System.out.println("Processing message from " + sender + ": " + msg); // Debugging output
                    System.out.println("isServer: " + isServer + ", chatController: " + chatController
                            + ", shopChatController: " + shopChatController); // Debugging output
                    if (isServer && chatController != null) {
                        // Server displays shop messages in owner's chat interface
                        if (!sender.equals("owner")) {
                            javafx.application.Platform.runLater(() -> {
                                System.out.println("Displaying message from shop " + sender + ": " + msg);
                                chatController.displayReceivedMessage(sender, msg);
                            });
                        }
                    } else if (!isServer && shopChatController != null) {
                        // Client-side: Display owner messages in ShopChatController
                        if (sender.equals("owner")) {
                            javafx.application.Platform.runLater(() -> {
                                System.out.println("Displaying message from owner: " + msg);
                                shopChatController.displayReceivedMessageFromOwner(msg);
                            });
                        } else {
                            System.out.println("Ignoring message from non-owner sender: " + sender);
                        }
                    } else {
                        System.out.println("No controller available to display message: " + message);
                    }
                } else if (obj instanceof Order && isServer) {
                    Order order = (Order) obj;
                    if (!cancelOrder(order)) {
                        order.saveOrderToFile();
                        socketWrapper.write("Order received: " + order.getOrderId());
                    }
                } else if (obj instanceof OrderFulfillmentNotification && !isServer) {
                    OrderFulfillmentNotification notification = (OrderFulfillmentNotification) obj;
                    System.out.println("Received OrderFulfillmentNotification for shop " + notification.getShopId()
                            + ", product " + notification.getProductId() + ", quantity " + notification.getQuantity()); // Debugging
                    if (shopController != null) {
                        javafx.application.Platform.runLater(() -> {
                            System.out.println(
                                    "Calling updateStock on shopController for product " + notification.getProductId());
                            shopController.updateStock(notification.getProductId(),
                                    notification.getQuantity());
                        });
                    } else {
                        System.out.println("shopController is null, cannot update stock for product "
                                + notification.getProductId());
                    }
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("ReadThread error for " + clientName + ": " + e.getMessage());
            if (e.getMessage().contains("Connection reset")) {
                System.out.println("Connection reset for client: " + clientName);
            } else {
                e.printStackTrace();
            }
        } finally {
            try {
                socketWrapper.closeConnection();
                if (isServer && clientMap != null) {
                    clientMap.remove(clientName);
                    System.out.println("Removed client from clientMap: " + clientName);
                }
            } catch (IOException e) {
                System.out.println("Error closing connection for " + clientName + ": " + e.getMessage());
            }
        }
    }
}