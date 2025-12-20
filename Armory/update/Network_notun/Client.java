package Armory.Network;

import java.util.Scanner;

import Armory.ChatController;
import Armory.Order;
import Armory.ShopDisplayController;
import Armory.util.SocketWrapper;

public class Client {
    private ChatController chatController;
    private WriteThreadClient writeThread;

    public Client(String serverAddress, int serverPort, String userName, 
                  ChatController chatController, ShopDisplayController shopController) {
        this.chatController = chatController;
        try {
            SocketWrapper socketWrapper = new SocketWrapper(serverAddress, serverPort);
            socketWrapper.write(userName);
            ReadThread readThread = new ReadThread(socketWrapper, userName, chatController, false, null, shopController);
            readThread.start();
            this.writeThread = new WriteThreadClient(socketWrapper, userName);
        } catch (Exception e) {
            System.out.println("Client error: " + e);
        }
    }

    public void sendOrder(Order order) {
        writeThread.sendObject(order);
    }
}