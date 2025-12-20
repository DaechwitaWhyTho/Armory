package Armory.Network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import Armory.ChatController;
import Armory.OrderFulfillmentNotification;
import Armory.Shop;
import Armory.ShopChatController;
import Armory.util.SocketWrapper;

public class Server {
    private ServerSocket serverSocket;
    public HashMap<String, SocketWrapper> clientMap;
    private ChatController chatController;
    private ShopChatController shopChatController;

    public void setShopChatController(ShopChatController shopChatController) {
        this.shopChatController = shopChatController;
        System.out.println("ShopChatController set in Server: " + shopChatController); // Debugging output
    }

    public void setChatController(ChatController chatController) {
        this.chatController = chatController;
    }

    public Server() {
        clientMap = new HashMap<>();
        try {
            serverSocket = new ServerSocket(44444);
            System.out.println("Server started on port 44444"); // Debugging output
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    serverSocket.close();
                    System.out.println("Server shutdown gracefully");
                } catch (IOException e) {
                    System.err.println("Error shutting down server: " + e);
                }
            }));
            // Start the WriteThreadServer
            new Thread(() -> {
                new WriteThreadServer(clientMap, "Server");
            }).start();
            System.out.println("Server started on port 44444"); // Debugging output
            new Thread(() -> {
                try {
                    System.out.println("Server started, waiting for clients...");
                    while (true) {
                        Socket clientSocket = serverSocket.accept();
                        System.out.println("Client connected: " + clientSocket.getInetAddress()); // Debugging output
                        serve(clientSocket);
                    }
                } catch (Exception e) {
                    System.out.println("Error accepting client connection: " + e);
                    e.printStackTrace();
                }
            }).start(); 
        } catch (Exception e) {
            System.out.println("Server starts:" + e);
            e.printStackTrace();
        }
    }

    public void serve(Socket clientSocket) throws IOException, ClassNotFoundException {
        SocketWrapper socketWrapper = new SocketWrapper(clientSocket);
        String clientName = (String) socketWrapper.read();
        clientMap.put(clientName, socketWrapper);
        System.out.println("Client " + clientName + " connected"); // Debugging output
        ReadThread readThread = new ReadThread(socketWrapper, clientName, chatController, true, clientMap, null, shopChatController);
        readThread.start();
    }

    // Notify a specific shop of an order fulfillment
    public void notifyShopOrderFulfilled(String shopId, String productId, int quantity) {
        SocketWrapper shopSocket = clientMap.get(shopId);
        if (shopSocket != null) {
            try {
                System.out.println(
                        "Notifying shop " + shopId + " for product " + productId + " with quantity " + quantity); // Debugging
                                                                                                                  // output
                shopSocket.write(new OrderFulfillmentNotification(shopId, productId, quantity));
                System.out.println("Notification sent successfully to shop " + shopId); // Debugging output
            } catch (IOException e) {
                System.out.println("Error notifying shop " + shopId + ": " + e);
            }
        } else {
            System.out.println("Shop not found in clientMap: " + shopId + ". Available clients: " + clientMap.keySet()); // Debugging
                                                                                                                         // output
        }
    }
}
