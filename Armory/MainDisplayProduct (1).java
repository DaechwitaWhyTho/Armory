package arm.dealer;

import java.io.IOException;
import java.net.URL;

import arm.dealer.Network.WriteThreadServer;
import arm.dealer.util.SocketWrapper;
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
        productComboBox.setEditable(true); // if you want user to type
        updateProfitReport();
    }

    @FXML
    void chats(ActionEvent event) {
        // Open chat window
        try {
            URL location = getClass().getResource("Chat.fxml");
            if (location == null){
                System.out.println("Chat.fxml not found");
                return;
            }
            FXMLLoader loader = new FXMLLoader(location);
            Parent root = loader.load();
            ChatController chatController = loader.getController();
            chatController.setMain(main);
            Stage stage = new Stage();
            stage.setTitle("Chat");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void display(ActionEvent event) {
        // Display product details when a product is selected
        try {
            String name = productComboBox.getValue(); // get selected value

            if (name == null || name.isEmpty())
                return;

            Product obj = ObjectRepository.getObjectByName(name);
            URL location = getClass().getResource("ProductDis.fxml");
            if (location == null){
                System.out.println("ProductDis.fxml not found");
                return;
            }
            FXMLLoader loader = new FXMLLoader(location);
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
         URL location = getClass().getResource("orderFullfillment.fxml");
         if (location == null){
             System.out.println("orderFullfillment.fxml not found");
             return;
         }
         FXMLLoader loader = new FXMLLoader(location);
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
        StringBuilder report = new StringBuilder("Owner Profit: $" + String.format("%.2f", ownerProfit) + "\n\nShop Profits:\n");
        for (Shop shop : StoreRepository.getAllShops().values()) {
            double shopProfit = financeManager.calculateShopProfit(shop.getShopId());
            report.append(shop.getName()).append(": $").append(String.format("%.2f", shopProfit)).append("\n");
        }
        profitReport.setText(report.toString());
    }
}
