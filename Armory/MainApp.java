package Armory;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load your first/main FXML file
        Parent root = FXMLLoader.load(getClass().getResource("MainDis.fxml"));

        primaryStage.setTitle("Product Viewer");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);  // Launches the JavaFX app
    }
}

