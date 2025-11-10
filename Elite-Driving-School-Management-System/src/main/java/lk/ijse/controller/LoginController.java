package lk.ijse.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private Button btnLogin;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private TextField txtUsername;

    @FXML
    void btnGoToDashboard(ActionEvent event) {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        try {
            Parent root;
            Stage stage = (Stage) btnLogin.getScene().getWindow();

            if (username.equals("admin") && password.equals("1234")) {
                System.out.println("Loading Admin Dashboard...");
                root = FXMLLoader.load(getClass().getResource("/view/AdminDashboard.fxml"));
                stage.setScene(new Scene(root));
                stage.setTitle("Elite Driving School - Admin Dashboard");
                stage.show();

            } else if (username.equals("user") && password.equals("5678")) {
                System.out.println("Loading User Dashboard...");
                root = FXMLLoader.load(getClass().getResource("/view/UserDashboard.fxml"));
                stage.setScene(new Scene(root));
                stage.setTitle("Elite Driving School - User Dashboard");
                stage.show();

            } else {
                new Alert(Alert.AlertType.ERROR, "Invalid username or password!").show();
            }

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error while loading dashboard!").show();
        }
    }


    public void linkGoToForgetPassword(ActionEvent event) {
    }
}
