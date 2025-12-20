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
    private ShopChatController shopChatController;
    private Stage stage;
    private Parent chatRoot;
    private Parent shopChatRoot;

    public Server getServer() {
        return server;
    }

    public Client getClient() {
        return client;
    }

    public Stage getStage() {
        return stage;
    }

    public Parent getChatRoot() {
        return chatRoot;
    }

    public Parent getShopChatRoot() {
        return shopChatRoot;
    }

    public ShopChatController getShopChatController() {
        return shopChatController;        
    }
    public void setShopChatController(ShopChatController shopChatController) {
        this.shopChatController = shopChatController;
    }

    public void setChatController(ChatController chatController) {
        this.chatController = chatController;
        if (server != null) {
            server.setChatController(chatController);
        }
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
        server = new Server();
        System.out.println("Server initialized for owner: " + userName);

        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("MainDis.fxml"));
        Parent root = loader.load();
        MainDisplayProduct controller = loader.getController();
        controller.setMain(this);

        // Initialize ChatController without opening the window
        if (chatController == null) {
            FXMLLoader chatLoader = new FXMLLoader(getClass().getResource("Chat.fxml"));
            chatRoot = chatLoader.load();
            this.chatController = chatLoader.getController();
            this.chatController.setMain(this);
            server.setChatController(chatController);
            System.out.println("ChatController initialized for owner: " + userName);
        }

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

        // this.client = new Client(serverAddress, serverPort, userName, chatController,
        // controller, shopChatController);
        // System.out.println("Client initialized for user: " + userName + ", ShopID: "
        // + shop.getShopId());

        if (shopChatController == null || shopChatRoot == null) {
            FXMLLoader chatLoader = new FXMLLoader(getClass().getResource("ShopChat.fxml"));
            shopChatRoot = chatLoader.load();
            this.shopChatController = chatLoader.getController();
            this.shopChatController.setMain(this);
            this.shopChatController.setClientName(shop.getShopId());
            System.out.println("ShopChatController initialized for shop: " + shop.getShopId());
            // Update Client with the new ShopChatController
            // this.client.setShopChatController(shopChatController);
        }
        this.client = new Client(serverAddress, serverPort, userName, chatController, controller, shopChatController);
        System.out.println("Client initialized for user: " + userName + ", ShopID: " + shop.getShopId());

        if (server != null) {
            server.setShopChatController(shopChatController);
        }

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
