package arm.dealer;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.Objects;

public class DetailsController {

    Product product;

    @FXML
    private Label ProductIDshow;

    @FXML
    private Label categoryShow;

    @FXML
    private Label nameShow;

    @FXML
    private ImageView productImage;

    @FXML
    private Label purchasePriceShow;

    @FXML
    private Label quantityShow;

    @FXML
    private Label sellingPriceShow;

    @FXML
    private TextField Production;

    // Method to set the product details in the labels
    @FXML
    public void setObject(Product product) {
        ProductIDshow.setText(product.getProductId());
        this.product = product;
        nameShow.setText(product.getName());
        categoryShow.setText(product.getCategory());
        purchasePriceShow.setText(String.valueOf(product.getPurchasePrice()));
        sellingPriceShow.setText(String.valueOf(product.getSellingPrice()));
        quantityShow.setText(String.valueOf(product.getQuantity()));
        String imageName = product.getName() + ".jfif";
        Image image = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/arm/dealer/products/" + imageName)));
        productImage.setImage(image);

    }

    @FXML
    void Produce (ActionEvent event){
        int amount;
        try{
            amount = Integer.parseInt(Production.getText());
        }catch (Exception e){
            showAlert("Error", "Invalid Input");
            return;
        }
        ObjectRepository.addProduct(product.getProductId(), amount);
        showAlert("Success", "Items added to stock.");
    }

    @FXML
    public void refreshAction(ActionEvent event) {
        setObject(product);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}