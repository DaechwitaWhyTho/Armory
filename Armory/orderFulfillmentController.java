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
        if (selectedOrder == null)
            return;

        // Update order status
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

        // Refresh UI
        orderTable.getItems().remove(selectedOrder);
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