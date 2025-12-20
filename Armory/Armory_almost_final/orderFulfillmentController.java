package Armory;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class orderFulfillmentController {

    private Main main;
    private Sound sound = new Sound();

    public void setMain(Main main) {
        this.main = main;
        System.out.println("orderFulfillmentController: Main set to " + main);
    }

    @FXML
    private TableView<Order> orderTable;
    @FXML
    private TableColumn<Order, String> orderIdCol;
    @FXML
    private TableColumn<Order, String> shopIdCol;
    @FXML
    private TableColumn<Order, String> productIdCol;
    @FXML
    private TableColumn<Order, Integer> quantityCol;
    @FXML
    private TableColumn<Order, Double> totalCostCol;
    @FXML
    private TableColumn<Order, Boolean> fulfilledCol;

    @FXML
    public void initialize() {
        orderIdCol.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        shopIdCol.setCellValueFactory(new PropertyValueFactory<>("shopId"));
        productIdCol.setCellValueFactory(new PropertyValueFactory<>("productId"));
        quantityCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        totalCostCol.setCellValueFactory(new PropertyValueFactory<>("totalCost"));
        fulfilledCol.setCellValueFactory(new PropertyValueFactory<>("fulfilled"));
        loadInitialOrders();
    }

    private void loadInitialOrders() {
        orderTable.getItems().setAll(Order.readAllOrders()
                .stream()
                .filter(order -> !order.isFulfilled())
                .collect(Collectors.toList()));
    }

    @FXML
    void fulfillOrder(ActionEvent event) {
        Order selectedOrder = orderTable.getSelectionModel().getSelectedItem();
        if (selectedOrder == null) {
            showAlert("Error", "Please select an order to fulfill.");
            return;
        }
        //System.out
         //       .println("Fulfilling order: " + selectedOrder.getOrderId() + " for shop: " + selectedOrder.getShopId());// Debugging
                                                                                                                        // output
        
        String productId = selectedOrder.getProductId();
        int Quantity = selectedOrder.getQuantity();
        if (ObjectRepository.getObjectById(productId) == null) {
            showAlert("Error", "Product not found in inventory.");
            return;
        }

        Shop shop = StoreRepository.getShopById(selectedOrder.getShopId());
        if (shop == null) {
            showAlert("Error", "Shop not found.");
            return;
        }

        shop.purchaseFromOwner(productId, Quantity);      
        // Update order status                                                                                                              // Update order status
        selectedOrder.setFulfilled(true);

        // Get ALL orders
        ArrayList<Order> allOrders = Order.readAllOrders();

        // Find and update the specific order
        for (Order order : allOrders) {
            if (order.getOrderId().equals(selectedOrder.getOrderId())) {
                order.setFulfilled(true);
                break;
            }
        }

        // Save all orders back to file
        Order.updateOrderFile(allOrders);

        // Notify the shop by the server with retry mechanism
        int retries = 3;
        while (retries > 0) {
            if (main != null && main.getServer() != null) {
                System.out.println("Notifying shop " + selectedOrder.getShopId() + " for product " + selectedOrder.getProductId() + " with quantity " + selectedOrder.getQuantity());
                main.getServer().notifyShopOrderFulfilled(selectedOrder.getShopId(), 
                                                        selectedOrder.getProductId(), 
                                                        selectedOrder.getQuantity());
                break;
            } else {
                System.out.println("Server not yet initialized, retrying... (" + retries + " attempts left)");
                retries--;
                try {
                    Thread.sleep(500); // Wait for server thread to initialize
                } catch (InterruptedException e) {
                    System.out.println("Retry interrupted: " + e);
                }
            }
        }
        if (retries == 0) {
            System.out.println("Failed to notify shop: main is " + main + ", server is " + (main != null ? main.getServer() : "null"));
        }

        // Refresh UI
        orderTable.getItems().remove(selectedOrder);
        sound.playSuccessSound();
        showAlert("Success", "Order fulfilled");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}