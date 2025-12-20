package arm.dealer;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Map;
import java.util.UUID;

public class ShopDisplayController {

    private Main main;

    public void setMain(Main main) {
        this.main = main;
    }

    @FXML
    private ComboBox<String> armsComboBox;

    @FXML
    private TextField orderAmount;

    @FXML
    private TableColumn<ProductRow, String> productIdColumn;

    @FXML
    private TableColumn<ProductRow, String> productNameColumn;

    @FXML
    private TableColumn<ProductRow, Integer> quantityColumn;

    @FXML
    private Label shopNameLabel;

    @FXML
    private TableView<ProductRow> stockTable;

    @FXML
    private Label shopProfitLabel;

    @FXML
    void loadArms(ActionEvent event) {
        try {
            String productName = armsComboBox.getValue();
            if (productName == null || productName.isEmpty()) {
                return;
            }
            Product product = ObjectRepository.getObjectByName(productName);
            if (product == null) {
                return;
            }

            // Load and show the details window
            URL location = getClass().getResource("ArmsSell.fxml");
            if (location == null){
                System.out.println("ArmsSell.fxml not found");
                return;
            }
            FXMLLoader loader = new FXMLLoader(location);
            Parent root = loader.load();
            ArmsSellController detailsController = loader.getController();

            // Modify the setObject method in ArmsSellController to accept ShopProduct
            detailsController.setObject(product, shop);

            Stage stage = new Stage();
            stage.setTitle("Shop Product Details");
            stage.setScene(new Scene(root));
            stage.show();
            System.out.println("ArmsSell window opened for product: " + productName); // debugging
        } catch (Exception e) {
            System.out.println("Error loading ArmsSell window: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    void refreshAction(ActionEvent event) {
        initShop(shop);
    }

    @FXML
    public void viewOrderHistory(ActionEvent event) throws IOException {
        URL location = getClass().getResource("Orders.fxml");
        if (location == null){
            System.out.println("Orders.fxml not found");
            return;
        }
        FXMLLoader loader = new FXMLLoader(location);
        Parent root = loader.load();
        OrderHistoryController controller = loader.getController();
        controller.setShopId(shop.getShopId());
        controller.loadOrders();
        controller.initialize(main.getClient());
        Stage stage = new Stage();
        stage.setTitle("Order History");
        stage.setScene(new Scene(root));
        stage.show();
    }

    private void loadStockData() {
        productIdColumn.setCellValueFactory(new PropertyValueFactory<>("productId"));
        productNameColumn.setCellValueFactory(new PropertyValueFactory<>("productName"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        stockTable.getItems().clear();
        for (Map.Entry<String, Integer> entry : shop.getShopStock().entrySet()) {
            String productId = entry.getKey();
            int quantity = entry.getValue();
            Product product = ObjectRepository.getObjectById(productId);
            String productName = (product != null) ? product.getName() : "Unknown";
            stockTable.getItems().add(new ProductRow(productId, productName, quantity));
            System.out.println("Loaded stock for shop: " + shop.getShopId() + ", Product: " + productName + ", Quantity: " + quantity); // Debugging
        }
    }

    private void refreshComboBox() {
        armsComboBox.getItems().clear();
        for (String productId : shop.getShopStock().keySet()) {
            Product product = ObjectRepository.getObjectById(productId);
            if (product != null && shop.getShopStock().get(productId) >= 0) {
                armsComboBox.getItems().add(product.getName());
            }
        }
        System.out.println("Refreshed ComboBox for shop: " + shop.getShopId() + ", items: " + armsComboBox.getItems());
    }

    @FXML
    void placeOrder(ActionEvent event) {
        String selected = armsComboBox.getValue();
        if (selected != null) {
            Product product = ObjectRepository.getObjectByName(selected);
            if (product != null) {
                String orderId = "ORD" + UUID.randomUUID().toString().substring(0, 5);
                int quantity;
                try{
                    quantity = Integer.parseInt(orderAmount.getText());
                }catch(Exception e){
                    showAlert("Error", "Invalid input,");
                    return;
                }
                double totalCost = product.getPurchasePrice() * quantity;
                Order order = new Order(orderId, shop.getShopId(), product.getProductId(), quantity, totalCost);
                // order.saveOrderToFile(); // Assumes Order class has this method
                main.getClient().sendOrder(order);
                System.out.println("Order placed: " + orderId + " for shop: " + shop.getShopId() + ", Product: "
                        + selected);
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Order Placed");
                alert.setContentText("Order " + orderId + " placed successfully!");
                alert.showAndWait();
            } else {
                System.out.println("product not found.");
            }
        } else {
            System.out.println("No product selected for order placement.");
        }
    }

    private void updateShopProfit() {
        double profit = financeManager.calculateShopProfit(shop.getShopId());
        shopProfitLabel.setText("Shop Profit: $" + String.format("%.2f", profit));
    }

    @FXML
    void logout(ActionEvent event) {
        try {
            main.showLoginPage();
            System.out.println("shop logged out and returned to login page."); // debugging
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Shop shop;

    public void initShop(Shop shop) {
        this.shop = shop;
//        shopNameLabel.setText("Shop: " + shop.getShopId());
//        armsComboBox.getItems().addAll(ObjectRepository.getAllProductNames());
//
//        armsComboBox.setEditable(true);
        refreshComboBox();
        loadStockData();
        updateShopProfit();
        System.out.println("Shop initialized: " + shop.getShopId()); // Debugging
    }

    // Update stock when order is fulfilled
    public void updateStock(String productId, int quantity) {
        System.out.println("ShopDisplayController: Updating stock for product " + productId + ", quantity " + quantity); // Debugging
        // Integer currentStock = shop.getShopStock().get(productId);
        // if (currentStock != null) {
        // shop.getShopStock().put(productId, currentStock + quantity);
        // if (shop.getShopStock().get(productId) <= 0) {
        // shop.getShopStock().remove(productId);
        // }
        shop.updateStock(productId, quantity);
        StoreRepository.getAllShops().put(shop.getShopId(), shop); // Update the repository with the modified shop
        loadStockData(); // Refresh the UI
        refreshComboBox(); // Refresh the ComboBox
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Stock Updated");
        alert.setContentText("Stock for product ID " + productId + " updated by " + quantity);
        alert.showAndWait();
    }

    public static class ProductRow {
        private String productId;
        private String productName;
        private int quantity;

        public ProductRow(String productId, String productName, int quantity) {
            this.productId = productId;
            this.productName = productName;
            this.quantity = quantity;
        }

        public String getProductId() {
            return productId;
        }

        public String getProductName() {
            return productName;
        }

        public int getQuantity() {
            return quantity;
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
