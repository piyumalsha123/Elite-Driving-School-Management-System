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
import lk.ijse.bo.custom.InstructorBO;
import lk.ijse.bo.custom.StudentBO;
import lk.ijse.dto.InstructorDTO;
import lk.ijse.dto.StudentDTO;
import lk.ijse.dto.tm.InstructorTM;
import lk.ijse.dto.tm.StudentTM;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class InstructorController implements Initializable {

    private final InstructorBO instructorBO = BOFactory.getInstance().getBO(BOTypes.INSTRUCTOR);

    @FXML
    private Button btnAdd;

    @FXML
    private Button btnClear;

    @FXML
    private Button btnDelete;

    @FXML
    private Button btnUpdate;

    @FXML
    private TableView<InstructorTM> tblInstructors;

    @FXML
    private TableColumn<InstructorTM, String> colId;

    @FXML
    private TableColumn<InstructorTM, String> colName;

    @FXML
    private TableColumn<InstructorTM, String> colContact;

    @FXML
    private TableColumn<InstructorTM, String> colEmail;
    @FXML
    private Label lblInstructorId;

    @FXML
    private TextField txtContact;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtName;

    @FXML
    void btnAddOnAction(ActionEvent event) {
        String instructorId = lblInstructorId.getText();
        String instructorName = txtName.getText().trim();
        String instructorContact = txtContact.getText().trim();
        String instructorEmail = txtEmail.getText().trim();

        // Validate inputs
        if (instructorName.isEmpty() || instructorContact.isEmpty() || instructorEmail.isEmpty() || instructorId.isEmpty() ) {
            new Alert(Alert.AlertType.WARNING, "Please fill in all fields.").show();
            return;
        }

        InstructorDTO instructorDTO = new InstructorDTO(instructorId, instructorName, instructorContact, instructorEmail);

        try {
            boolean isSaved = instructorBO.saveInstructor(instructorDTO);
            if (isSaved) {
                resetPage();
                new Alert(Alert.AlertType.INFORMATION, "Instructor Saved").show();
            } else {
                new Alert(Alert.AlertType.ERROR, "Instructor not saved").show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong").show();
        }
    }

    @FXML
    void btnClearOnAction(ActionEvent event) throws SQLException {
        resetPage();
    }

    private void resetPage() throws SQLException {
        loadNextID();
        loadTableData();

        btnAdd.setDisable(false);
        btnDelete.setDisable(true);
        btnUpdate.setDisable(true);

        txtName.clear();
        txtContact.clear();
        txtEmail.clear();
    }

    private void loadTableData() throws SQLException {
        List<InstructorTM> tmList = instructorBO.getAllInstructor()
                .stream()
                .map(instructorDTO -> new InstructorTM(
                        instructorDTO.getInstructor_id(),
                        instructorDTO.getInstructor_name(),
                        instructorDTO.getContact(),
                        instructorDTO.getEmail()
                ))
                .collect(Collectors.toList());

        for (InstructorTM tm : tmList) {
            System.out.println(tm.getInstructorID() + " | " + tm.getInstructorName() +
                    " | " + tm.getInstructorContact() + " | " + tm.getInstructorEmail());
        }

        tblInstructors.setItems(FXCollections.observableArrayList(tmList));
    }



    private void loadNextID() throws SQLException {
        String nextID = instructorBO.getNextId();
        lblInstructorId.setText(nextID);
    }

    @FXML
    void btnDeleteOnAction(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to delete this instructor?",
                ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            try {
                String instructorId = lblInstructorId.getText();
                boolean isDeleted = instructorBO.deleteInstructor(instructorId);
                if (isDeleted) {
                    resetPage();
                    new Alert(Alert.AlertType.INFORMATION, "Instructor deleted successfully").show();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Instructor could not be deleted").show();
                }
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Instructor could not be deleted").show();
                e.printStackTrace();
            }
        }
    }

    @FXML
    void btnUpdateOnAction(ActionEvent event) {
        String instructorId = lblInstructorId.getText().trim();
        String instructorName = txtName.getText().trim();
        String instructorContact = txtContact.getText().trim();
        String instructorEmail = txtEmail.getText().trim();


        if (instructorId.isEmpty() || instructorName.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Instructor ID and Name are required.").show();
            return;
        }

        InstructorDTO instructorDTO = new InstructorDTO(instructorId, instructorName, instructorContact, instructorEmail);

        try {
            boolean isUpdated = instructorBO.updateInstructor(instructorDTO);
            if (isUpdated) {
                resetPage();
                new Alert(Alert.AlertType.INFORMATION, "Instructor updated successfully.").show();
            } else {
                new Alert(Alert.AlertType.WARNING, "Instructor update failed.").show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong while updating instructor.").show();
        }
    }

    @FXML
    void tblOnMouseClick(MouseEvent event) {
        InstructorTM selectedItem = (InstructorTM) tblInstructors.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            lblInstructorId.setText(selectedItem.getInstructorID());
            txtName.setText(selectedItem.getInstructorName());
            txtContact.setText(selectedItem.getInstructorContact());
            txtEmail.setText(selectedItem.getInstructorEmail());

            btnAdd.setDisable(true);
            btnDelete.setDisable(false);
            btnUpdate.setDisable(false);
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colId.setCellValueFactory(new PropertyValueFactory<>("instructorID"));
        colName.setCellValueFactory(new PropertyValueFactory<>("instructorName"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("instructorContact"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("instructorEmail"));


        try {
            resetPage();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to load student data.").show();
        }
    }
}
