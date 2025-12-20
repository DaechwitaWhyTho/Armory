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
    private Client client;
    private ChatController chatController;
    private Stage stage;

    public Server getServer() {
        return server;
    }

    public Client getClient() {
        return client;
    }

    public Stage getStage() {
        return stage;
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        stage = primaryStage;
        showLoginPage();
    }

    public void showLoginPage() throws Exception {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("/Armory/login.fxml"));
        Parent root = loader.load();

        ownerLoginController controller = loader.getController();
        controller.setMain(this);

        stage.setTitle("Login");
        stage.setScene(new Scene(root, 400, 250));
        stage.show();
    }

    public void showHomePage(String userName) throws Exception {
        // Start server in a separate thread
        // new Thread(() -> {
        server = new Server();
        System.out.println("Server initialized for owner: " + userName);
        // }).start();
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("MainDis.fxml"));
        Parent root = loader.load();

        MainDisplayProduct controller = loader.getController();
        controller.setMain(this);

        stage.setTitle("Product Viewer");
        stage.setScene(new Scene(root));
        stage.show();
        System.out.println("Home page displayed for user: " + userName);
    }

    public void showHomePageOfManager(String userName) throws Exception {
        String serverAddress = "127.0.0.1";
        int serverPort = 44444;
        // new Thread(() -> {
        // new Client(serverAddress, serverPort, userName, chatController);
        // }).start();
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("ShopDis.fxml"));
        Parent root = loader.load();

        // Get controller and inject Shop
        ShopDisplayController controller = loader.getController();
        controller.setMain(this);
        Shop shop = StoreRepository.getShopForManager(userName);
        if (shop == null) {
            System.out.println("Shop not found for userName: " + userName);
            showAlert();
            return;
        }
        controller.initShop(shop);
        this.client = new Client(serverAddress, serverPort, userName, chatController, controller);
        stage.setTitle("Product Viewer");
        stage.setScene(new Scene(root));
        stage.show();
        System.out.println("Home page of manager displayed for user: " + userName + ", ShopID: " + shop.getShopId());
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
