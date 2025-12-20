package Armory;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;


public class ownerLoginController {

    private Main main;

    @FXML
    private TextField userText;

    @FXML
    private PasswordField passwordText;

    @FXML
    private Button resetButton;

    @FXML
    private Button loginButton;

    @FXML
    void loginAction(ActionEvent event) {
        String userName = userText.getText();
        String password = passwordText.getText();
        if (userName.equals("owner") && password.equals("123")) {
            try {
                main.showHomePage(userName);
            } catch (Exception e) {
                System.out.println(e);
            }
        }
        else if(userName.equals("Bangladesh Armed Forces") && password.equals("1234")) {
            try {
                main.showHomePageOfManager(userName);
            } catch (Exception e) {
                System.out.println(e);
            }
        }
        else if(userName.equals("FBI") && password.equals("1234")) {
            try {
                main.showHomePageOfManager(userName);
            } catch (Exception e) {
                System.out.println(e);
            }
        }
        else if(userName.equals("INTERPOL") && password.equals("1234")) {
            try {
                main.showHomePageOfManager(userName);
            } catch (Exception e) {
                System.out.println(e);
            }
        }
        else if(userName.equals("RAW") && password.equals("1234")) {
            try {
                main.showHomePageOfManager(userName);
            } catch (Exception e) {
                System.out.println(e);
            }
        }
        else if(userName.equals("Mossad") && password.equals("1234")) {
            try {
                main.showHomePageOfManager(userName);
            } catch (Exception e) {
                System.out.println(e);
            }
        }
         else {
            main.showAlert();
        }
    }

    @FXML
    void resetAction(ActionEvent event) {
        userText.setText(null);
        passwordText.setText(null);
    }

    void setMain(Main main) {
        this.main = main;
    }
}
