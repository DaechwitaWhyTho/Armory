package Armory.Network;

import java.util.Scanner;

import Armory.ChatController;
import Armory.Order;
import Armory.ShopChatController;
import Armory.ShopDisplayController;
import Armory.util.SocketWrapper;

public class Client {
    private ChatController chatController;
    private WriteThreadClient writeThread;
    private ShopChatController shopChatController;

    // public Client(String serverAddress, int serverPort, String userName, 
    //               ChatController chatController, ShopDisplayController shopController) {
    //     this.chatController = chatController;
    //     try {
    //         SocketWrapper socketWrapper = new SocketWrapper(serverAddress, serverPort);
    //         socketWrapper.write(userName);
    //         ReadThread readThread = new ReadThread(socketWrapper, userName, chatController, false, null, shopController);
    //         readThread.start();
    //         this.writeThread = new WriteThreadClient(socketWrapper, userName);
    //         System.out.println("Client initialized for user: " + userName);
    //     } catch (Exception e) {
    //         System.out.println("Client error: " + e);
    //         e.printStackTrace();
    //     }
    // }
    public Client(String serverAddress, int serverPort, String userName, 
                  ChatController chatController, ShopDisplayController shopController, ShopChatController shopChatController) {
        this.chatController = chatController;
        try {
            SocketWrapper socketWrapper = new SocketWrapper(serverAddress, serverPort);
            socketWrapper.write(userName);
            ReadThread readThread = new ReadThread(socketWrapper, userName, null, false, null, shopController, shopChatController);
            readThread.start();
            this.writeThread = new WriteThreadClient(socketWrapper, userName);
            this.shopChatController = shopChatController;
            System.out.println("Client initialized for user: " + userName);
        } catch (Exception e) {
            System.out.println("Client error: " + e);
            e.printStackTrace();
        }
    }

    public void sendOrder(Order order) {
        writeThread.sendObject(order);
    }

    public void sendMessage(String message) {
        if (writeThread != null) {
            writeThread.sendObject(message);
        } else {
            System.out.println("Error: WriteThreadClient is null, cannot send message: " + message);
        }
    }

    public void setShopChatController(ShopChatController shopChatController) {
        this.shopChatController = shopChatController;
    }
}