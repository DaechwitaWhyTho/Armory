package Armory;

import java.io.IOException;
import java.net.URL;

import Armory.Network.WriteThreadServer;
import Armory.util.SocketWrapper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
// import new files.orderFulfillmentController;
// import new files.orderFulfillmentController;

public class MainDisplayProduct {

    private Main main;
    private Sound sound = new Sound();

    public void setMain(Main main) {
        this.main = main;
        System.out.println("MainDisplayProduct set main to : " + this.main);
    }

    @FXML
    private ComboBox<String> productComboBox;

    @FXML
    private TextArea profitReport;

    @FXML
    public void initialize() {
        // Populate dropdown with product names
        productComboBox.getItems().addAll(ObjectRepository.getAllProductNames());

        // Optional: allow autocomplete behavior
        productComboBox.setEditable(true);
        updateProfitReport();
    }

    @FXML
    void chats(ActionEvent event) {
        sound.playClickSound();
        // Open chat window
        try {
            Parent chatRoot = main.getChatRoot();
            if (chatRoot == null) {
                // Fallback: Load new Chat.fxml if chatRoot is null
                FXMLLoader chatLoader = new FXMLLoader(getClass().getResource("Chat.fxml"));
                chatRoot = chatLoader.load();
                ChatController chatController = chatLoader.getController();
                chatController.setMain(main);
                main.setChatController(chatController);
                main.getChatRoot(); // Update chatRoot in Main
                System.out.println("Fallback: Loaded new Chat.fxml");
            }
            Stage chatStage = new Stage();
            chatStage.setTitle("Chat");
            chatStage.setScene(new Scene(chatRoot));
            chatStage.show();
            System.out.println("Chat window opened");

        } catch (IOException e) {
            System.err.println("Error loading chat window: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    void display(ActionEvent event) {
        sound.playClickSound();
        // Display product details when a product is selected
        try {
            String name = productComboBox.getValue(); // get selected value

            if (name == null || name.isEmpty())
                return;

            Product obj = ObjectRepository.getObjectByName(name);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ProductDis.fxml"));
            Parent root = loader.load();
            DetailsController detailsController = loader.getController();
            detailsController.setObject(obj);
            Stage stage = new Stage();
            stage.setTitle("Product Details");
            stage.setScene(new Scene(root));
            stage.show();
            System.out.println("Displaying product details for: " + name);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void orders(ActionEvent event) throws IOException {
        // Display product details when a product is selected
        sound.playClickSound();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("orderFullfillment.fxml"));
        Parent root = loader.load();
        orderFulfillmentController Controller = loader.getController();
        Controller.setMain(main);
        Stage stage = new Stage();
        stage.setTitle("Pending orders");
        stage.setScene(new Scene(root));
        stage.show();
        System.out.println("orderfulfillment window opened");
    }

    @FXML
    void logout(ActionEvent event) {
        try {
            sound.playLogoutSound();
            main.showLoginPage();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void refreshAction(ActionEvent event) {
        initialize();
    }

    @FXML
    void viewTransactionHistory(ActionEvent event) throws IOException {
        URL location = getClass().getResource("Transactions.fxml");
        if (location == null){
            System.out.println("Transactions.fxml not found");
            return;
        }
        FXMLLoader loader = new FXMLLoader(location);
        Parent root = loader.load();
        TransactionHistoryController controller = loader.getController();
        controller.initialize();
        Stage stage = new Stage();
        stage.setTitle("Transaction History");
        stage.setScene(new Scene(root));
        stage.show();
    }

    private void updateProfitReport() {
        double ownerProfit = financeManager.calculateOwnerProfit();
        StringBuilder report = new StringBuilder(
                "Owner Profit: $" + String.format("%.2f", ownerProfit) + "\n\nShop Profits:\n");
        for (Shop shop : StoreRepository.getAllShops().values()) {
            double shopProfit = financeManager.calculateShopProfit(shop.getShopId());
            report.append(shop.getName()).append(": $").append(String.format("%.2f", shopProfit)).append("\n");
        }
        profitReport.setText(report.toString());
    }
}
