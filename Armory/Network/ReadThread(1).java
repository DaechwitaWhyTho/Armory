package Armory.Network;

import java.io.IOException;

import Armory.ChatController;
import Armory.util.SocketWrapper;

public class ReadThread implements Runnable {
    private Thread thr;
    private SocketWrapper socketWrapper;
    private String clientName;
    private ChatController chatController;

    public ReadThread(SocketWrapper socketWrapper, String clientName, ChatController chatController) {
        this.socketWrapper = socketWrapper;
        this.clientName = clientName;
        this.chatController = chatController;
        this.thr = new Thread(this);
        thr.start();
    }

    public void run() {
        try {
            while (true) {
                String message = (String) socketWrapper.read();
                if (chatController != null) {
                    javafx.application.Platform.runLater(() -> {
                        String[] parts = message.split(":");
                        if (parts.length > 1) {
                            String sender = parts[0];
                            String msg = parts[1];
                            chatController.displayReceivedMessage(sender, msg);
                        }
                    });
                }

            }
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            try {
                socketWrapper.closeConnection();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
