package Armory;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.TableCell;

import java.util.List;
import java.util.stream.Collectors;

import Armory.Network.Client;

public class OrderHistoryController {
    private Main main;

    private Client client;
    private Sound sound = new Sound();

    public void setMain(Main main) {
        this.main = main;
    }

    public void setClient(Client client) {this.client = client;}

    @FXML
    private TableView<Order> orderTable;
    @FXML
    private TableColumn<Order, String> orderIdColumn;
    @FXML
    private TableColumn<Order, String> productIdColumn;
    @FXML
    private TableColumn<Order, Integer> quantityColumn;
    @FXML
    private TableColumn<Order, Double> totalCostColumn;
    @FXML
    private TableColumn<Order, Boolean> statusColumn;

    private String shopId;

    @FXML
    public void initialize(Client client) {
        orderIdColumn.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        productIdColumn.setCellValueFactory(new PropertyValueFactory<>("productId"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        totalCostColumn.setCellValueFactory(new PropertyValueFactory<>("totalCost"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("fulfilled"));

        statusColumn.setCellFactory(column -> new TableCell<Order, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : (item ? "Completed" : "Pending"));
            }
        });
        this.client = client;
    }

    @FXML
    void cancelOrder(ActionEvent event){
        Order selectedOrder = orderTable.getSelectionModel().getSelectedItem();
        if (selectedOrder == null) {
            showAlert("Error", "Please select an order to delete.");
            return;
        }
        if(!selectedOrder.isFulfilled()) {
            client.sendOrder(selectedOrder);
            orderTable.getItems().remove(selectedOrder);
            sound.playCancelSound();
            showAlert("Success", "Order cancelled");
        }
        else{
            showAlert("Error", "You can only delete pending orders.");
        }
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public void loadOrders() {
        List<Order> allOrders = Order.readAllOrders();
        List<Order> shopOrders = allOrders.stream()
                .filter(order -> order.getShopId().equals(shopId))
                .collect(Collectors.toList());
        orderTable.setItems(FXCollections.observableArrayList(shopOrders));
    }

    private void showAlert(String title, String message) {
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}