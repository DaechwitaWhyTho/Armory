package Armory;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
// import new files.Order;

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
            int shopQuantity = shop.getShopStock().getOrDefault(product.getProductId(), 0);

            // Create shop-specific product data
            ShopProduct shopProduct = new ShopProduct(
                    product.getProductId(),
                    product.getName(),
                    shopQuantity,
                    product.getSellingPrice());

            // Load and show the details window
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ArmsSell.fxml"));
            Parent root = loader.load();
            ArmsSellController detailsController = loader.getController();

            // Modify the setObject method in ArmsSellController to accept ShopProduct
            detailsController.setShopProduct(shopProduct);

            Stage stage = new Stage();
            stage.setTitle("Shop Product Details");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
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
        }
    }

    @FXML
    void placeOrder(ActionEvent event) {
        ProductRow selected = stockTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Product product = ObjectRepository.getObjectById(selected.getProductId());
            if (product != null) {
                String orderId = "ORD" + UUID.randomUUID().toString().substring(0, 5);

                int quantity = selected.getQuantity();
                double totalCost = product.getPurchasePrice() * quantity;
                Order order = new Order(orderId, shop.getShopId(), selected.getProductId(), quantity, totalCost);
                order.saveOrderToFile(); // Assumes Order class has this method
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Order Placed");
                alert.setContentText("Order " + orderId + " placed successfully!");
                alert.showAndWait();
            }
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
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Shop shop;

    public void initShop(Shop shop) {
        this.shop = shop;
        shopNameLabel.setText("Shop: " + shop.getShopId());
        armsComboBox.getItems().clear();
        for (String productId : shop.getShopStock().keySet()) {
            Product product = ObjectRepository.getObjectById(productId);
            if (product != null && shop.getShopStock().get(productId) > 0) {
                armsComboBox.getItems().add(product.getName());
            }
        }
        loadStockData();
        updateShopProfit();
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
}
