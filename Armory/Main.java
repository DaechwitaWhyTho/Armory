package Armory;

import Armory.Network.Client;
import Armory.Network.Server;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class Main extends Application {

    private Server server;
    private ChatController chatController;

    private Stage stage;

    public Stage getStage() {
        return stage;
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        stage = primaryStage;
        showLoginPage();
    }

    public void showLoginPage() throws Exception {
        // XML Loading using FXMLLoader
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("/Armory/login.fxml"));
        Parent root = loader.load();

        // Loading the controller
        ownerLoginController controller = loader.getController();
        controller.setMain(this);

        // Set the primary stage
        stage.setTitle("Login");
        stage.setScene(new Scene(root, 400, 250));
        stage.show();
    }

    public void showHomePage(String userName) throws Exception {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("MainDis.fxml"));
        Parent root = loader.load();

        MainDisplayProduct controller = loader.getController();
        controller.setMain(this);

        stage.setTitle("Product Viewer");
        stage.setScene(new Scene(root));
        stage.show();
        new Thread(() -> {
            new Server();
        }).start();
    }

    public Server getServer() {
        return server;
    }

    public void showHomePageOfManager(String userName) throws Exception {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("ShopDis.fxml"));
        Parent root = loader.load();

        // Get controller and inject Shop
        ShopDisplayController controller = loader.getController();
        controller.setMain(this);
        Shop shop = StoreRepository.getShopById(userName);
        controller.initShop(shop);

        stage.setTitle("Product Viewer");
        stage.setScene(new Scene(root));
        stage.show();
        String serverAddress = "127.0.0.1";
        int serverPort = 44444;
        new Thread(() -> {
        new Client(serverAddress, serverPort, userName, chatController);
        }).start();
    }

    public void showAlert() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Incorrect Credentials");
        alert.setHeaderText("Incorrect Credentials");
        alert.setContentText("The username and password you provided is not correct.");
        alert.showAndWait();
    }

    public static void main(String[] args) {
        // This will launch the JavaFX application
        launch(args);
    }
}
