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
import lk.ijse.bo.custom.EnrollBO;
import lk.ijse.bo.custom.InstructorBO;
import lk.ijse.bo.custom.StudentBO;
import lk.ijse.dto.EnrollDTO;
import lk.ijse.dto.LessonDTO;
import lk.ijse.dto.PaymentDTO;
import lk.ijse.dto.tm.EnrollTM;
import lk.ijse.dto.tm.LessonTM;
import lk.ijse.dto.tm.PaymentTM;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class EnrollmentsController implements Initializable {
    private final CourseBO courseBO = BOFactory.getInstance().getBO(BOTypes.COURSE);
    private final StudentBO studentBO = BOFactory.getInstance().getBO(BOTypes.STUDENT);
    private final EnrollBO enrollBO = BOFactory.getInstance().getBO(BOTypes.ENROLL);

    @FXML
    private Button btnAdd;

    @FXML
    private Button btnClear;

    @FXML
    private Button btnDelete;

    @FXML
    private Button btnUpdate;

    @FXML
    private ComboBox<String> cmbCourseId;

    @FXML
    private ComboBox<String> cmbStudentId;

    @FXML
    private ComboBox<String> cmbMethod;

    @FXML
    private ComboBox<String> cmbStatus;

    @FXML
    private TableColumn<EnrollTM,String> colCourseId;

    @FXML
    private TableColumn<EnrollTM,String> colDate;

    @FXML
    private TableColumn<EnrollTM,String> colEnrollId;

    @FXML
    private TableColumn<EnrollTM,String> colFee;

    @FXML
    private TableColumn<EnrollTM,String> colStudentId;

    @FXML
    private TableColumn<EnrollTM,String> colMethod;

    @FXML
    private TableColumn<EnrollTM,String> colStatus;


    @FXML
    private DatePicker dpDate;

    @FXML
    private Label lblEnrollId;

    @FXML
    private TableView<EnrollTM> tblEnrollments;

    @FXML
    private TextField txtFee;

    @FXML
    void btnAddOnAction(ActionEvent event) {
        System.out.println("Add button clicked!");
        String enrollId = lblEnrollId.getText();
        LocalDate enrollDate = dpDate.getValue();
        Double fee;

        try {
            fee = Double.parseDouble(txtFee.getText());
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.WARNING, "Please enter a valid fee.").show();
            return;
        }

        String studentId = cmbStudentId.getValue();
        String courseId = cmbCourseId.getValue();
        String method = cmbMethod.getValue();
        String status = cmbStatus.getValue();

        if (enrollId.isEmpty() || enrollDate == null || studentId == null || courseId == null || method == null || status == null) {
            new Alert(Alert.AlertType.WARNING, "Please fill in all fields.").show();
            return;
        }

        EnrollDTO enrollDTO = new EnrollDTO(enrollId, enrollDate, fee, studentId, courseId, method, status);
        try {
            boolean isSaved = enrollBO.saveEnroll(enrollDTO);
            if (isSaved) {
                resetPage();
                new Alert(Alert.AlertType.INFORMATION, "Enrollment Saved").show();
            } else {
                new Alert(Alert.AlertType.ERROR, "Enrollment not saved").show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong").show();
        }
    }


    private void resetPage() throws SQLException {
        loadNextID();
        loadTableData();

        btnAdd.setDisable(false);
        btnDelete.setDisable(true);
        btnUpdate.setDisable(true);

        dpDate.setValue(null);
        txtFee.clear();
        cmbStudentId.getSelectionModel().clearSelection();
        cmbCourseId.getSelectionModel().clearSelection();
        cmbMethod.getSelectionModel().clearSelection();
        cmbStatus.getSelectionModel().clearSelection();
    }

    private void loadTableData() throws SQLException {
        List<EnrollTM> tmList = enrollBO.getAllEnroll()
                .stream()
                .map(dto -> new EnrollTM(
                        dto.getId(),
                        dto.getDate(),
                        dto.getFee(),
                        dto.getStudent_id(),
                        dto.getCourse_id(),
                        dto.getMethod(),
                        dto.getStatus()
                )).toList();
        tblEnrollments.setItems(FXCollections.observableArrayList(tmList));

    }

    private void loadNextID() throws SQLException {
        String nextID = enrollBO.getNextId();
        lblEnrollId.setText(nextID);
    }

    @FXML
    void btnClearOnAction(ActionEvent event) throws SQLException {
resetPage();
    }

    @FXML
    void btnDeleteOnAction(ActionEvent event) {
        EnrollTM selected = tblEnrollments.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.WARNING, "Please select an enrollment to delete.").show();
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete enrollment " + selected.getId() + "?",
                ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            try {
                boolean isDeleted = enrollBO.deleteEnroll(selected.getId());
                if (isDeleted) {
                    resetPage();
                    new Alert(Alert.AlertType.INFORMATION, "Enrollment deleted successfully").show();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Enrollment could not be deleted").show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Error while deleting enrollment: " + e.getMessage()).show();
            }
        }
    }


    @FXML
    void btnUpdateOnAction(ActionEvent event) {
        String enrollId = lblEnrollId.getText();
        LocalDate enrollDate = dpDate.getValue();
        Double fee;

        try {
            fee = Double.parseDouble(txtFee.getText());
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.WARNING, "Please enter a valid fee.").show();
            return;
        }

        String studentId = cmbStudentId.getValue();
        String courseId = cmbCourseId.getValue();
        String method = cmbMethod.getValue();
        String status = cmbStatus.getValue();

        if (enrollId.isEmpty() || studentId == null || courseId == null || method == null || status == null || enrollDate == null) {
            new Alert(Alert.AlertType.WARNING, "Please fill in all fields.").show();
            return;
        }

        EnrollDTO enrollDTO = new EnrollDTO(enrollId, enrollDate, fee, studentId, courseId, method, status);
        try {
            boolean isUpdated = enrollBO.updateEnroll(enrollDTO);
            if (isUpdated) {
                resetPage();
                new Alert(Alert.AlertType.INFORMATION, "Enrollment updated successfully.").show();
            } else {
                new Alert(Alert.AlertType.WARNING, "Enrollment update failed.").show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong while updating enrollment.").show();
        }
    }

    @FXML
    void tblOnMouseClick(MouseEvent event) {
        EnrollTM selectedItem = tblEnrollments.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            lblEnrollId.setText(selectedItem.getId());
            dpDate.setValue(selectedItem.getDate());
            txtFee.setText(String.valueOf(selectedItem.getFee()));
            cmbStudentId.setValue(selectedItem.getStudent_id());
            cmbCourseId.setValue(selectedItem.getCourse_id());
            cmbMethod.setValue(selectedItem.getMethod());
            cmbStatus.setValue(selectedItem.getStatus());

            btnAdd.setDisable(true);
            btnDelete.setDisable(false);
            btnUpdate.setDisable(false);
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colEnrollId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colFee.setCellValueFactory(new PropertyValueFactory<>("fee"));
        colStudentId.setCellValueFactory(new PropertyValueFactory<>("student_id"));
        colCourseId.setCellValueFactory(new PropertyValueFactory<>("course_id"));
        colMethod.setCellValueFactory(new PropertyValueFactory<>("method"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        try {
            cmbStudentId.setItems(FXCollections.observableArrayList(
                    studentBO.getAllStudent().stream().map(dto -> dto.getStudent_id()).collect(Collectors.toList())
            ));
            cmbCourseId.setItems(FXCollections.observableArrayList(
                    courseBO.getAllCourse().stream().map(dto -> dto.getCourse_id()).collect(Collectors.toList())
            ));
            // Load Payment Method ComboBox
            cmbMethod.setItems(FXCollections.observableArrayList("Cash", "Card", "Bank Transfer"));

            // Load Payment Status ComboBox
            cmbStatus.setItems(FXCollections.observableArrayList("PENDING", "SUCCESS", "FAILED"));

            resetPage();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to load enrollment data.").show();
        }
    }
}
