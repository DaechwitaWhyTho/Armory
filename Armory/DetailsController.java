package Armory;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.Objects;

public class DetailsController {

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

    // Method to set the product details in the labels
    @FXML

    public void setObject(Product product) {
        ProductIDshow.setText(product.getProductId());
        nameShow.setText(product.getName());
        categoryShow.setText(product.getCategory());
        purchasePriceShow.setText(String.valueOf(product.getPurchasePrice()));
        sellingPriceShow.setText(String.valueOf(product.getSellingPrice()));
        quantityShow.setText(String.valueOf(product.getQuantity()));
        String imageName = product.getName() + ".jfif";
        Image image = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/Armory/products/" + imageName)));
        productImage.setImage(image);

    }
}