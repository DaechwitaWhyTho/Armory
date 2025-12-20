package arm.dealer;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load your first/main FXML file
        URL location = getClass().getResource("MainDis.fxml");
        if (location == null){
            System.out.println("MainDis.fxml not found");
            return;
        }
        FXMLLoader loader = new FXMLLoader(location);
        Parent root = loader.load();

        primaryStage.setTitle("Product Viewer");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);  // Launches the JavaFX app
    }
}

