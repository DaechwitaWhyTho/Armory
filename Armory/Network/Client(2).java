package Armory.Network;

import java.util.Scanner;

import Armory.ChatController;
import Armory.util.SocketWrapper;

public class Client {

    private ChatController chatController;

    public Client(String serverAddress, int serverPort, String userName, ChatController chatController) {
        this.chatController = chatController;
        try {
            SocketWrapper socketWrapper = new SocketWrapper(serverAddress, serverPort);
            socketWrapper.write(userName);
            new ReadThread(socketWrapper, userName, chatController);
            new WriteThreadClient(socketWrapper, userName);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    
}