package arm.dealer;

import arm.dealer.Network.Client;
import arm.dealer.Network.Server;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.net.URL;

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
        URL location = getClass().getResource("login.fxml");
        if (location == null){
            System.out.println("login.fxml not found");
            return;
        }
        FXMLLoader loader = new FXMLLoader(location);
        Parent root = loader.load();
        //loader.setLocation(getClass().getResource("/Armory/login.fxml"));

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
        URL location = getClass().getResource("MainDis.fxml");
        if (location == null){
            System.out.println("MainDis.fxml not found");
            return;
        }
        FXMLLoader loader = new FXMLLoader(location);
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
        URL location = getClass().getResource("ShopDis.fxml");
        if (location == null){
            System.out.println("ShopDis.fxml not found");
            return;
        }
        FXMLLoader loader = new FXMLLoader(location);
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
