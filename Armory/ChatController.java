package Armory;

import java.io.IOException;
import java.util.HashMap;

import Armory.Network.WriteThreadServer;
import Armory.util.SocketWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class ChatController {

    private Main main;
    private HashMap<String, SocketWrapper> clientMap;
    //private WriteThreadServer writeThread;

    public void setMain(Main main) {
        this.main = main;
        this.clientMap = main.getServer().clientMap;
        //this.writeThread = main.getServer().getWriteThread();
        //initializeShopNames();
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
    private TextField text1;

    @FXML
    private TextField text2;

    @FXML
    private TextField text3;

    @FXML
    private TextField text4;

    @FXML
    private TextField text5;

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
    }

      @FXML
    void sendMessage1() {
        sendMessageToShop(client1.getText(), text1);
    }

    @FXML
    void sendMessage2() {
        sendMessageToShop(client2.getText(), text2);
    }

    @FXML
    void sendMessage3() {
        sendMessageToShop(client3.getText(), text3);
    }

    @FXML
    void sendMessage4() {
        sendMessageToShop(client4.getText(), text4);
    }

    @FXML
    void sendMessage5() {
        sendMessageToShop(client5.getText(), text5);
    }

    private void sendMessageToShop(String shopName, TextField textField) {
        String message = textField.getText();
        if (!message.isEmpty()) {
            SocketWrapper socketWrapper = clientMap.get(shopName);
            if (socketWrapper != null) {
                try {
                    socketWrapper.write("Owner:" + message);
                    textField.clear();
                } catch (IOException e) {
                    System.out.println("Error sending message to " + shopName);
                    e.printStackTrace();
                }
            } else {
                System.out.println(shopName + " is not connected");
            }
        }
    }

    // Method to display received messages
    public void displayReceivedMessage(String sender, String message) {
        // Find which shop sent the message and display it in the correct text field
        if (sender.equals(client1.getText())) {
            text1.setText(message);
        } else if (sender.equals(client2.getText())) {
            text2.setText(message);
        } else if (sender.equals(client3.getText())) {
            text3.setText(message);
        } else if (sender.equals(client4.getText())) {
            text4.setText(message);
        } else if (sender.equals(client5.getText())) {
            text5.setText(message);
        }
    }
}

