package Armory;

import java.io.IOException;
import java.util.HashMap;

import Armory.Network.WriteThreadServer;
import Armory.util.SocketWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

public class ChatController {

    private Main main;
    private HashMap<String, SocketWrapper> clientMap;
    private Sound sound = new Sound();
    // private WriteThreadServer writeThread;

    public void setMain(Main main) {
        this.main = main;
        this.clientMap = main.getServer() != null ? main.getServer().clientMap : new HashMap<>();
        if (clientMap.isEmpty()) {
            System.out.println("Warning: clientMap is empty in ChatController");
        }
        System.out.println("ChatController set main to : " + main);
    }

    @FXML
    private Label client1;

    @FXML
    private Label client2;

    @FXML
    private Label client3;

    @FXML
    private Label client4;

    @FXML
    private Label client5;

    @FXML
    private TextArea text1;

    @FXML
    private TextArea text2;

    @FXML
    private TextArea text3;

    @FXML
    private TextArea text4;

    @FXML
    private TextArea text5;

    @FXML
    public void initialize() {
        // Initialize chat labels and text fields if needed
        client1.setText("Bangladesh Armed Forces");
        client2.setText("FBI");
        client3.setText("INTERPOL");
        client4.setText("RAW");
        client5.setText("Mossad");

        // Optionally, set default text in text fields
        text1.setPromptText("Type your message here...");
        text2.setPromptText("Type your message here...");
        text3.setPromptText("Type your message here...");
        text4.setPromptText("Type your message here...");
        text5.setPromptText("Type your message here...");

        System.out.println("ChatController initialized: text1=" + text1 + ", text2=" + text2 + ", text3=" + text3
                + ", text4=" + text4 + ", text5=" + text5);
    }

    @FXML
    void sendMessage1() {
        sound.playNotificationSound();
        sendMessageToShop(client1.getText(), text1);
    }

    @FXML
    void sendMessage2() {
        sound.playNotificationSound();
        sendMessageToShop(client2.getText(), text2);
    }

    @FXML
    void sendMessage3() {
        sound.playNotificationSound();
        sendMessageToShop(client3.getText(), text3);
    }

    @FXML
    void sendMessage4() {
        sound.playNotificationSound();
        sendMessageToShop(client4.getText(), text4);
    }

    @FXML
    void sendMessage5() {
        sound.playNotificationSound();
        sendMessageToShop(client5.getText(), text5);
    }

    private void sendMessageToShop(String shopName, TextArea textArea) {
        if (textArea == null) {
            System.out.println("Error: TextArea is null for shop " + shopName);
            return;
        }
        String inputText = textArea.getText().trim();
        if (!inputText.isEmpty()) {
            String[] lines = inputText.split("\n");
            String message = "";
            for (int i = lines.length - 1; i >= 0; i--) {
                if (!lines[i].trim().isEmpty()) {
                    message = lines[i].trim();
                    break;
                }
            }
            SocketWrapper socketWrapper = clientMap.get(shopName);
            if (socketWrapper != null) {
                try {
                    socketWrapper.write("owner:" + message);
                    //textArea.clear();
                    //textArea.appendText("\nYou: " + message + "\n");
                    textArea.setScrollTop(Double.MAX_VALUE); // Scroll to the bottom
                    //textArea.setText("\nYou: " + message + "\n");
                    //textArea.clear();
                    System.out.println("Sent message to " + shopName + ": " + message);
                } catch (IOException e) {
                    System.out.println("Error sending message to " + shopName);
                    e.printStackTrace();
                }
            } else {
                System.out.println("Error: " + shopName + " is not connected, clientMap: " + clientMap);
            }
        } else {
            System.out.println(shopName + " is not connected");
        }
    }

    // Method to display received messages
    public void displayReceivedMessage(String sender, String message) {
        // Find which shop sent the message and display it in the correct text field
        javafx.application.Platform.runLater(() -> {
            String displayMessage = "\n" + sender + ": " + message + "\n";
            if (sender.equals(client1.getText())) {
                if (text1 != null) {
                    System.out.println("Appending to text1: " + displayMessage);
                    text1.appendText(displayMessage);
                    text1.setScrollTop(Double.MAX_VALUE); // Scroll to the bottom
                } else {
                    System.out.println("Error: text1 is null for sender " + sender);
                }
            } else if (sender.equals(client2.getText())) {
                if (text2 != null) {
                    System.out.println("Appending to text2: " + displayMessage);
                    text2.appendText(displayMessage);
                    text2.setScrollTop(Double.MAX_VALUE); // Scroll to the bottom
                } else {
                    System.out.println("Error: text2 is null for sender " + sender);
                }
            } else if (sender.equals(client3.getText())) {
                if (text3 != null) {
                    System.out.println("Appending to text3: " + displayMessage);
                    text3.appendText(displayMessage);
                    text3.setScrollTop(Double.MAX_VALUE); // Scroll to the bottom
                } else {
                    System.out.println("Error: text3 is null for sender " + sender);
                }
            } else if (sender.equals(client4.getText())) {
                if (text4 != null) {
                    System.out.println("Appending to text4: " + displayMessage);
                    text4.appendText(displayMessage);
                    text4.setScrollTop(Double.MAX_VALUE); // Scroll to the bottom
                    // text4.setText(displayMessage);
                } else {
                    System.out.println("Error: text4 is null for sender " + sender);
                }
            } else if (sender.equals(client5.getText())) {
                if (text5 != null) {
                    System.out.println("Appending to text5: " + displayMessage);
                    text5.appendText(displayMessage);
                    text5.setScrollTop(Double.MAX_VALUE); // Scroll to the bottom
                } else {
                    System.out.println("Error: text5 is null for sender " + sender);
                }
            } else {
                System.out.println("Unknown sender: " + sender);
            }
            sound.playNotificationSound();
            System.out.println("Message from " + sender + ": " + message);
        });
    }
}
