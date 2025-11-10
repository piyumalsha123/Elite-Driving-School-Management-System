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
import lk.ijse.bo.custom.StudentBO;
import lk.ijse.dto.StudentDTO;
import lk.ijse.dto.tm.StudentTM;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class StudentController implements Initializable {

    private final StudentBO studentBO = BOFactory.getInstance().getBO(BOTypes.STUDENT);

    @FXML
    private Button btnAdd, btnClear, btnDelete, btnUpdate;

    @FXML
    private TableColumn<StudentTM, String> colId, colName, colContact;

    @FXML
    private TableColumn<StudentTM, LocalDate> colDOB, colReg_date;

    @FXML
    private DatePicker dpDOB, dpReg_Date;

    @FXML
    private Label lblStudentId;

    @FXML
    private TableView<StudentTM> tblStudents;

    @FXML
    private TextField txtName, txtPhone;

    // ===================== BUTTON ACTIONS =====================

    @FXML
    void btnAddOnAction(ActionEvent event) {
        String studentId = lblStudentId.getText();
        String studentName = txtName.getText().trim();
        String studentContact = txtPhone.getText().trim();
        LocalDate dob = dpDOB.getValue();
        LocalDate regDate = dpReg_Date.getValue();

        // Validate inputs
        if (studentName.isEmpty() || studentContact.isEmpty() || dob == null || regDate == null) {
            new Alert(Alert.AlertType.WARNING, "Please fill in all fields.").show();
            return;
        }

        StudentDTO studentDTO = new StudentDTO(studentId, studentName, studentContact, dob, regDate);

        try {
            boolean isSaved = studentBO.saveStudent(studentDTO);
            if (isSaved) {
                resetPage();
                new Alert(Alert.AlertType.INFORMATION, "Student Saved").show();
            } else {
                new Alert(Alert.AlertType.ERROR, "Student not saved").show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong").show();
        }
    }

    @FXML
    void btnClearOnAction(ActionEvent event) throws SQLException, ClassNotFoundException {
        resetPage();
    }

    @FXML
    void btnDeleteOnAction(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to delete this student?",
                ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            try {
                String studentId = lblStudentId.getText();
                boolean isDeleted = studentBO.deleteStudent(studentId);
                if (isDeleted) {
                    resetPage();
                    new Alert(Alert.AlertType.INFORMATION, "Student deleted successfully").show();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Student could not be deleted").show();
                }
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Student could not be deleted").show();
                e.printStackTrace();
            }
        }
    }

    @FXML
    void btnUpdateOnAction(ActionEvent event) {
        String studentId = lblStudentId.getText().trim();
        String studentName = txtName.getText().trim();
        String studentContact = txtPhone.getText().trim();
        LocalDate dob = dpDOB.getValue();
        LocalDate regDate = dpReg_Date.getValue();

        if (studentId.isEmpty() || studentName.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Student ID and Name are required.").show();
            return;
        }

        StudentDTO studentDTO = new StudentDTO(studentId, studentName, studentContact, dob, regDate);

        try {
            boolean isUpdated = studentBO.updateStudent(studentDTO);
            if (isUpdated) {
                resetPage();
                new Alert(Alert.AlertType.INFORMATION, "Student updated successfully.").show();
            } else {
                new Alert(Alert.AlertType.WARNING, "Student update failed.").show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong while updating student.").show();
        }
    }

    // ===================== TABLE EVENTS =====================

    @FXML
    void tblOnMouseClick(MouseEvent event) {
        StudentTM selectedItem = tblStudents.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            lblStudentId.setText(selectedItem.getStudentID());
            txtName.setText(selectedItem.getStudentName());
            txtPhone.setText(selectedItem.getStudentContact());
            dpDOB.setValue(selectedItem.getDob());
            dpReg_Date.setValue(selectedItem.getRegDate());

            btnAdd.setDisable(true);
            btnDelete.setDisable(false);
            btnUpdate.setDisable(false);
        }
    }

    // ===================== HELPERS =====================

    private void resetPage() throws SQLException, ClassNotFoundException {
        loadNextID();
        loadTableData();

        btnAdd.setDisable(false);
        btnDelete.setDisable(true);
        btnUpdate.setDisable(true);

        txtName.clear();
        txtPhone.clear();
        dpDOB.setValue(null);
        dpReg_Date.setValue(null);
    }

    private void loadTableData() throws SQLException, ClassNotFoundException {
        List<StudentTM> tmList = studentBO.getAllStudent()
                .stream()
                .map(studentDTO -> new StudentTM(
                        studentDTO.getStudent_id(),
                        studentDTO.getName(),
                        studentDTO.getContact(),
                        studentDTO.getDob(),
                        studentDTO.getRegistration_date()
                ))
                .collect(Collectors.toList());

        tblStudents.setItems(FXCollections.observableArrayList(tmList));
    }

    private void loadNextID() throws SQLException {
        String nextID = studentBO.getNextId();
        lblStudentId.setText(nextID);
    }

    // ===================== INITIALIZER =====================

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colId.setCellValueFactory(new PropertyValueFactory<>("studentID"));
        colName.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("studentContact"));
        colDOB.setCellValueFactory(new PropertyValueFactory<>("dob"));
        colReg_date.setCellValueFactory(new PropertyValueFactory<>("regDate"));


        try {
            resetPage();
            loadNextID();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to load student data.").show();
        }
    }
}
