package arm.dealer;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ArmsSellController {
    Product product;

    Shop shop;
    private Sound sound = new Sound();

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
    private TextField Sell;

    @FXML
    void Sell (ActionEvent event){
        int amount;
        try{
            amount = Integer.parseInt(Sell.getText());
        }catch (Exception e){
            showAlert("Error", "Invalid Input");
            return;
        }
        shop.sellProduct(product.getProductId(), amount);
        sound.playLoadStockSound();
        showAlert("Success", "Items Sold");
    }

    @FXML
    public void refreshAction(ActionEvent event) {
        setObject(product, shop);
    }

    // Method to set the product details in the labels
    public void setObject(Product product, Shop shop) {
        ProductIDshow.setText(product.getProductId());
        this.product = product;
        this.shop = shop;
        nameShow.setText(product.getName());
        categoryShow.setText(product.getCategory());
        purchasePriceShow.setText(String.valueOf(product.getPurchasePrice()));
        sellingPriceShow.setText(String.valueOf(product.getSellingPrice()));
        quantityShow.setText(String.valueOf(shop.getShopStock().getOrDefault(product.getProductId(), 0)));
        String imageName = product.getName() + ".jfif";
        Image image = new Image(getClass().getResourceAsStream("/arm/dealer/products/" + imageName));
        productImage.setImage(image);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
