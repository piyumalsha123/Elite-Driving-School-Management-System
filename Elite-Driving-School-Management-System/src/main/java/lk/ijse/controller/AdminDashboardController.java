package lk.ijse.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class AdminDashboardController implements Initializable {

    @FXML
    private AnchorPane ancPage;

    @FXML
    private Button btnCourses;

    @FXML
    private Button btnHome;

    @FXML
    private Button btnInstructors;

    @FXML
    private Button btnLessons;

    @FXML
    private Button btnLogout;

    @FXML
    private Button btnUser;

    @FXML
    private Button btnStudents;

    @FXML
    private AnchorPane dashboardButtonsPane;

    @FXML
    private Label lblCoursesCount;

    @FXML
    private Label lblInstructorsCount;

    @FXML
    private Label lblStudentsCount;

    @FXML
    private AnchorPane topBarPane;

    @FXML
    void btnGoToCoursesOnAction(ActionEvent event) {
navigateTo("/view/Courses.fxml");
    }

    @FXML
    void btnGoToHomePageOnAction(ActionEvent event) {
navigateTo("/view/HomePage.fxml");
    }

    @FXML
    void btnGoToInstructorsOnAction(ActionEvent event) {
navigateTo("/view/Instructor.fxml");
    }

    @FXML
    void btnGoToLessonsOnAction(ActionEvent event) {
navigateTo("/view/Lessons.fxml");
    }

    @FXML
    public void btnGoToEnrollOnAction(ActionEvent event) {
        navigateTo("/view/Enrollments.fxml");
    }

    @FXML
    public void btnGoToPaymentsOnAction(ActionEvent event) {
        navigateTo("/view/Payment.fxml");
    }

    @FXML
    void btnGoToLogOutOnAction(ActionEvent event) {
        try {

            Parent loginRoot = FXMLLoader.load(getClass().getResource("/view/LoginPage.fxml"));


            Stage stage = (Stage) btnLogout.getScene().getWindow();


            stage.setScene(new Scene(loginRoot));
            stage.setTitle("Login");
            stage.centerOnScreen();

        } catch (Exception e) {
            e.printStackTrace();

        }
    }

    @FXML
    void btnGoToUserOnAction(ActionEvent event) {

    }

    @FXML
    void btnGoToStudentsPageOnAction(ActionEvent event) {
        navigateTo("/view/Students.fxml");
    }

    private void navigateTo(String path) {
        try {
            ancPage.getChildren().clear();

            AnchorPane anchorPane = FXMLLoader.load(getClass().getResource(path));

            anchorPane.prefWidthProperty().bind(ancPage.widthProperty());
            anchorPane.prefHeightProperty().bind(ancPage.heightProperty());

            ancPage.getChildren().add(anchorPane);
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Page not found..!").show();
            e.printStackTrace();
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        navigateTo("/view/HomePage.fxml");
    }
}
