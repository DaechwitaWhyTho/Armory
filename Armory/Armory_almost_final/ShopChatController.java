package Armory;

import java.io.IOException;
import java.util.HashMap;

import Armory.Network.WriteThreadServer;
import Armory.util.SocketWrapper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ShopChatController {

    private Main main;
    private Sound sound = new Sound();
    private String clientName;

    public void setMain(Main main) {
        this.main = main;
        // this.socketWrapper = main.getClient() != null ?
        // main.getClient().getSocketWrapper() : null;
        if (main.getClient() == null) {
            System.out.println("Client is not initialized.");
        }
        System.out.println("ShopChatController set main to : " + main);
    }

    @FXML
    private TextArea textingOwner;

    @FXML
    private TextField messageInput;

    @FXML
    private Label labelForShop;

    @FXML
    public void initialize() {
        if (textingOwner != null) {
            textingOwner.setPromptText("Conversation history...");
            textingOwner.setEditable(false); // Ensure TextArea is read-only
        } else {
            System.out.println("Error: textingOwner TextArea is null");
        }
        if (messageInput != null) {
            messageInput.setPromptText("Type your message to the owner here...");
        } else {
            System.out.println("Error: messageInput TextField is null");
        }
        System.out.println("ShopChatController initialized: textingOwner=" + textingOwner);
    }

    @FXML
    void sendMessageToOwner(ActionEvent event) {
        sound.playNotificationSound();
        sendOwner();
    }

    @FXML
    private void sendOwner() {
       if (messageInput == null) {
            System.out.println("Error: messageInput TextField is null");
            return;
        }
        String message = messageInput.getText().trim();
        if (!message.isEmpty()) {
            if (main.getClient() != null) {
                try {
                    main.getClient().sendMessage(clientName + ":" + message);
                    textingOwner.appendText("You: " + message + "\n");
                    textingOwner.setScrollTop(Double.MAX_VALUE); // Auto-scroll to latest message
                    messageInput.clear(); // Clear the input field
                    System.out.println("Sent message to Owner: " + message + " from " + clientName);
                } catch (Exception e) {
                    System.out.println("Error sending message to Owner: " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                System.out.println("No connection to Owner.");
            }
        } else {
            System.out.println("No message entered for Owner from " + clientName);
        }
    }

    public void displayReceivedMessageFromOwner(String message) {
       javafx.application.Platform.runLater(() -> {
            if (textingOwner != null) {
                System.out.println("Appending to textingOwner: Owner: " + message);
                textingOwner.appendText("Owner: " + message + "\n");
                textingOwner.setScrollTop(Double.MAX_VALUE); // Scroll to the bottom
                //textingOwner.setText("\nOwner: " + message + "\n");
            } else {
                System.out.println("Error: textingOwner TextArea is null for received message: " + message);
            }
            sound.playNotificationSound();
            System.out.println("Message from Owner: " + message);
        });
    }

    public void setClientName(String shopId) {
        this.clientName = shopId;
        // Assuming the client name is the shop ID, you can set it here
        // This can be used to identify which shop is chatting with the owner
        if (labelForShop != null) {
            labelForShop.setText(shopId); // Set the shop ID in the UI label
        }
        System.out.println("Client name set to: " + clientName);
    }
}