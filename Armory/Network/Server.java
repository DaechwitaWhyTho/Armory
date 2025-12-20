package Armory.Network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;

import Armory.ChatController;
import Armory.util.SocketWrapper;

public class Server {

    private ServerSocket serverSocket;
    public HashMap<String, SocketWrapper> clientMap; 
    private ChatController chatController;

    public void setChatController(ChatController chatController) {
        this.chatController = chatController;
    }

    public Server() {
        clientMap = new HashMap<>();
        try {
            serverSocket = new ServerSocket(44444);
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    serverSocket.close();
                    System.out.println("Server shutdown gracefully");
                } catch (IOException e) {
                    System.err.println("Error shutting down server: " + e);
                }
            }
            )
            );
            new Thread(() -> {
                new WriteThreadServer(clientMap, "Server");
            }
            ).start();
            while (true) {
                Socket clientSocket = serverSocket.accept();
                serve(clientSocket);
            }
        } catch (Exception e) {
            System.out.println("Server starts:" + e);
            e.printStackTrace();
        }
    }

    public void serve(Socket clientSocket) throws IOException, ClassNotFoundException {
        SocketWrapper socketWrapper = new SocketWrapper(clientSocket);
        String clientName = (String) socketWrapper.read();
        clientMap.put(clientName, socketWrapper);
        new ReadThread(socketWrapper, clientName, chatController);

         new Thread(() -> {
            try {
                while (true) {
                    String message = (String) socketWrapper.read();
                    if (message.startsWith("Shop")) {
                        // Forward shop messages to owner
                        SocketWrapper ownerSocket = clientMap.get("Owner");
                        if (ownerSocket != null) {
                            ownerSocket.write(clientName + ":" + message);
                        }
                    } else if (message.startsWith("Owner")) {
                        // Forward owner messages to shops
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
                }
            } catch (Exception e) {
                System.out.println("Error handling client " + clientName + ": " + e);
                clientMap.remove(clientName);
            }
        }).start();
    }
    // public WriteThreadServer getWriteThread() {
    //     return this.writeThread;
    // }
}
