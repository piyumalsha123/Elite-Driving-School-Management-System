package lk.ijse.controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import lk.ijse.bo.BOFactory;
import lk.ijse.bo.BOTypes;
import lk.ijse.bo.custom.CourseBO;
import lk.ijse.dto.CourseDTO;
import lk.ijse.dto.tm.CourseTM;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class CourseController implements Initializable {

    private final CourseBO courseBO = BOFactory.getInstance().getBO(BOTypes.COURSE);

    @FXML
    private Button btnAdd;

    @FXML
    private Button btnClear;

    @FXML
    private Button btnDelete;

    @FXML
    private Button btnUpdate;

    @FXML
    private TableColumn<CourseTM, String> colCourseId;

    @FXML
    private TableColumn<CourseTM, String> colCourseName;

    @FXML
    private TableColumn<CourseTM, String> colDuration;

    @FXML
    private TableColumn<CourseTM, Double> colFee;

    @FXML
    private Label lblCourseId;

    @FXML
    private TableView<CourseTM> tblCourses;

    @FXML
    private TextField txtDuration;

    @FXML
    private TextField txtFee;

    @FXML
    private TextField txtName;

    @FXML
    void btnAddOnAction(ActionEvent event) {
        String courseId = lblCourseId.getText();
        String courseName = txtName.getText().trim();
        String courseDuration = txtDuration.getText().trim();
       Double courseFee = Double.valueOf(txtFee.getText().trim());

        // Validate inputs
        if (courseName.isEmpty() || courseDuration.isEmpty() || courseFee == null ) {
            new Alert(Alert.AlertType.WARNING, "Please fill in all fields.").show();
            return;
        }

        CourseDTO courseDTO = new CourseDTO(courseId, courseName, courseDuration, courseFee);

        try {
            boolean isSaved = courseBO.saveCourse(courseDTO);
            if (isSaved) {
                resetPage();
                new Alert(Alert.AlertType.INFORMATION, "Course Saved").show();
            } else {
                new Alert(Alert.AlertType.ERROR, "Course not saved").show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong").show();
        }
    }

    private void resetPage() throws SQLException, ClassNotFoundException {
        loadNextID();
        loadTableData();

        btnAdd.setDisable(false);
        btnDelete.setDisable(true);
        btnUpdate.setDisable(true);

        txtName.clear();
        txtDuration.clear();
        txtFee.clear();

    }

    private void loadTableData() throws SQLException, ClassNotFoundException {
        List<CourseTM> tmList = courseBO.getAllCourse()
                .stream()
                .map(courseDTO -> new CourseTM(
                        courseDTO.getCourse_id(),
                        courseDTO.getCourse_name(),
                        courseDTO.getDuration(),
                        courseDTO.getFee()
                ))
                .collect(Collectors.toList());

        tblCourses.setItems(FXCollections.observableArrayList(tmList));
    }

    private void loadNextID() throws SQLException {
        String nextID = courseBO.getNextId();
        lblCourseId.setText(nextID);
    }

    @FXML
    void btnClearOnAction(ActionEvent event) throws SQLException, ClassNotFoundException {
        resetPage();
    }

    @FXML
    void btnDeleteOnAction(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to delete this course?",
                ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            try {
                String courseId = lblCourseId.getText();
                boolean isDeleted = courseBO.deleteCourse(courseId);
                if (isDeleted) {
                    resetPage();
                    new Alert(Alert.AlertType.INFORMATION, "Course deleted successfully").show();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Course could not be deleted").show();
                }
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Course could not be deleted").show();
                e.printStackTrace();
            }
        }
    }

    @FXML
    void btnUpdateOnAction(ActionEvent event) {
        String courseID = lblCourseId.getText().trim();
        String courseName = txtName.getText().trim();
        String courseDuration = txtDuration.getText().trim();
       Double courseFee = Double.valueOf(txtFee.getText().trim());

        if (courseID.isEmpty() || courseName.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Course ID and Name are required.").show();
            return;
        }

        CourseDTO courseDTO = new CourseDTO(courseID, courseName, courseDuration, courseFee);

        try {
            boolean isUpdated = courseBO.updateCourse(courseDTO);
            if (isUpdated) {
                resetPage();
                new Alert(Alert.AlertType.INFORMATION, "Course updated successfully.").show();
            } else {
                new Alert(Alert.AlertType.WARNING, "Course update failed.").show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong while updating course.").show();
        }
    }

    @FXML
    void tblMouseOnClick(MouseEvent event) {
        CourseTM selectedItem = (CourseTM) tblCourses.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            lblCourseId.setText(selectedItem.getCourseId());
            txtName.setText(selectedItem.getCourseName());
            txtDuration.setText(selectedItem.getCourseDuration());
            txtFee.setText(String.valueOf(selectedItem.getCourseFee()));

            btnAdd.setDisable(true);
            btnDelete.setDisable(false);
            btnUpdate.setDisable(false);
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colCourseId.setCellValueFactory(new PropertyValueFactory<>("courseId"));
        colCourseName.setCellValueFactory(new PropertyValueFactory<>("courseName"));
        colDuration.setCellValueFactory(new PropertyValueFactory<>("courseDuration"));
        colFee.setCellValueFactory(new PropertyValueFactory<>("courseFee"));

        try {
            resetPage();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to load course data.").show();
        }
    }
}
