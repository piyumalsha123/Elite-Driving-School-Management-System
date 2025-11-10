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
import lk.ijse.bo.custom.InstructorBO;
import lk.ijse.bo.custom.LessonBO;
import lk.ijse.bo.custom.StudentBO;
import lk.ijse.dto.LessonDTO;
import lk.ijse.dto.tm.LessonTM;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class LessonController implements Initializable {

    private final LessonBO lessonBO = BOFactory.getInstance().getBO(BOTypes.LESSON);
    private final CourseBO courseBO = BOFactory.getInstance().getBO(BOTypes.COURSE);
    private final StudentBO studentBO = BOFactory.getInstance().getBO(BOTypes.STUDENT);
    private final InstructorBO instructorBO = BOFactory.getInstance().getBO(BOTypes.INSTRUCTOR);

    @FXML private Button btnAdd;
    @FXML private Button btnClear;
    @FXML private Button btnDelete;
    @FXML private Button btnUpdate;

    @FXML private ComboBox<String> cmbCourseId;
    @FXML private ComboBox<String> cmbInstructorId;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private ComboBox<String> cmbStudentId;

    @FXML private TableColumn<LessonTM, String> colCourseId;
    @FXML private TableColumn<LessonTM, LocalDate> colDate;
    @FXML private TableColumn<LessonTM, String> colInstructorId;
    @FXML private TableColumn<LessonTM, String> colLessonId;
    @FXML private TableColumn<LessonTM, String> colLessonName;
    @FXML private TableColumn<LessonTM, String> colStatus;
    @FXML private TableColumn<LessonTM, String> colStudentId;
    @FXML private TableColumn<LessonTM, LocalTime> colTime;

    @FXML private DatePicker dpDate;
    @FXML private Label lblLessonId;
    @FXML private TableView<LessonTM> tblLessons;
    @FXML private TextField txtLessonName;
    @FXML private TextField txtTime;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Table column bindings
        colLessonId.setCellValueFactory(new PropertyValueFactory<>("lessonId"));
        colLessonName.setCellValueFactory(new PropertyValueFactory<>("lessonName"));
        colInstructorId.setCellValueFactory(new PropertyValueFactory<>("instructorId"));
        colCourseId.setCellValueFactory(new PropertyValueFactory<>("courseId"));
        colStudentId.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colTime.setCellValueFactory(new PropertyValueFactory<>("time"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Configure DatePicker format
        dpDate.setConverter(new javafx.util.StringConverter<>() {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            @Override
            public String toString(LocalDate date) {
                return date != null ? formatter.format(date) : "";
            }

            @Override
            public LocalDate fromString(String string) {
                return (string != null && !string.isEmpty()) ? LocalDate.parse(string, formatter) : null;
            }
        });

        // Load ComboBoxes & reset page
        loadComboBoxes();
        try {
            resetPage();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to load lesson data.").show();
        }
    }

    private void loadComboBoxes() {
        try {
            cmbInstructorId.setItems(FXCollections.observableArrayList(
                    instructorBO.getAllInstructor().stream().map(dto -> dto.getInstructor_id()).collect(Collectors.toList())
            ));
            cmbCourseId.setItems(FXCollections.observableArrayList(
                    courseBO.getAllCourse().stream().map(dto -> dto.getCourse_id()).collect(Collectors.toList())
            ));
            cmbStudentId.setItems(FXCollections.observableArrayList(
                    studentBO.getAllStudent().stream().map(dto -> dto.getStudent_id()).collect(Collectors.toList())
            ));
            cmbStatus.setItems(FXCollections.observableArrayList("Scheduled", "Completed", "Cancelled"));
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to load combo box data.").show();
        }
    }

    private void resetPage() throws SQLException {
        loadNextID();
        loadTableData();
        txtLessonName.clear();
        txtTime.clear();
        cmbInstructorId.getSelectionModel().clearSelection();
        cmbCourseId.getSelectionModel().clearSelection();
        cmbStudentId.getSelectionModel().clearSelection();
        dpDate.setValue(LocalDate.now());
        cmbStatus.getSelectionModel().clearSelection();
        tblLessons.getSelectionModel().clearSelection();

        btnAdd.setDisable(false);
        btnUpdate.setDisable(true);
        btnDelete.setDisable(true);
    }

    private void loadNextID() throws SQLException {
        lblLessonId.setText(lessonBO.getNextId());
    }

    private void loadTableData() throws SQLException {
        List<LessonTM> tmList = lessonBO.getAllLessons()
                .stream()
                .map(dto -> new LessonTM(
                        dto.getLesson_id(),
                        dto.getLesson_name(),
                        dto.getInstructor_id(),
                        dto.getCourse_id(),
                        dto.getStudent_id(),
                        dto.getDate(),
                        dto.getTime(),
                        dto.getStatus()
                ))
                .collect(Collectors.toList());
        tblLessons.setItems(FXCollections.observableArrayList(tmList));
    }

    @FXML
    void btnAddOnAction(ActionEvent event) {
        try {
            String lessonId = lblLessonId.getText();
            String lessonName = txtLessonName.getText().trim();
            LocalTime time;
            try {
                time = LocalTime.parse(txtTime.getText().trim(), DateTimeFormatter.ofPattern("HH:mm"));
            } catch (Exception e) {
                new Alert(Alert.AlertType.WARNING, "Invalid time format. Use HH:mm").show();
                return;
            }
            String instructorID = cmbInstructorId.getValue();
            String courseID = cmbCourseId.getValue();
            String studentId = cmbStudentId.getValue();
            LocalDate date = dpDate.getValue();
            String status = cmbStatus.getValue();

            if (lessonName.isEmpty() || instructorID == null || courseID == null || studentId == null || date == null || status == null) {
                new Alert(Alert.AlertType.WARNING, "Please fill in all fields.").show();
                return;
            }

            LessonDTO lessonDTO = new LessonDTO(lessonId, lessonName, instructorID, courseID, studentId, date, time, status);
            if (lessonBO.saveLesson(lessonDTO)) {
                tblLessons.getItems().add(new LessonTM(lessonId, lessonName, instructorID, courseID, studentId, date, time, status));
                resetPage();
                new Alert(Alert.AlertType.INFORMATION, "Lesson saved successfully.").show();
            } else {
                new Alert(Alert.AlertType.ERROR, "Lesson not saved.").show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error while saving lesson.").show();
        }
    }

    @FXML
    void btnUpdateOnAction(ActionEvent event) {
        try {
            String lessonId = lblLessonId.getText();
            String lessonName = txtLessonName.getText().trim();
            LocalTime time;
            try {
                time = LocalTime.parse(txtTime.getText().trim(), DateTimeFormatter.ofPattern("HH:mm"));
            } catch (Exception e) {
                new Alert(Alert.AlertType.WARNING, "Invalid time format. Use HH:mm").show();
                return;
            }
            String instructorID = cmbInstructorId.getValue();
            String courseID = cmbCourseId.getValue();
            String studentId = cmbStudentId.getValue();
            LocalDate date = dpDate.getValue();
            String status = cmbStatus.getValue();

            if (lessonId.isEmpty() || lessonName.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Lesson ID and Name are required.").show();
                return;
            }

            LessonDTO lessonDTO = new LessonDTO(lessonId, lessonName, instructorID, courseID, studentId, date, time, status);
            if (lessonBO.updateLesson(lessonDTO)) {
                resetPage();
                new Alert(Alert.AlertType.INFORMATION, "Lesson updated successfully.").show();
            } else {
                new Alert(Alert.AlertType.WARNING, "Lesson update failed.").show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error while updating lesson.").show();
        }
    }

    @FXML
    void btnDeleteOnAction(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to delete this lesson?", ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            try {
                String lessonId = lblLessonId.getText();
                if (lessonBO.deleteLesson(lessonId)) {
                    resetPage();
                    new Alert(Alert.AlertType.INFORMATION, "Lesson deleted successfully.").show();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Lesson could not be deleted.").show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Error while deleting lesson.").show();
            }
        }
    }

    @FXML
    void btnClearOnAction(ActionEvent event) {
        try {
            resetPage();
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to reset form.").show();
        }
    }

    public void tblOnMouseClick(MouseEvent mouseEvent) {
        LessonTM selected = tblLessons.getSelectionModel().getSelectedItem();
        if (selected != null) {
            lblLessonId.setText(selected.getLessonId());
            txtLessonName.setText(selected.getLessonName());
            txtTime.setText(selected.getTime() != null ? selected.getTime().format(DateTimeFormatter.ofPattern("HH:mm")) : "");
            cmbInstructorId.setValue(selected.getInstructorId());
            cmbCourseId.setValue(selected.getCourseId());
            cmbStudentId.setValue(selected.getStudentId());
            dpDate.setValue(selected.getDate());
            cmbStatus.setValue(selected.getStatus());

            btnAdd.setDisable(true);
            btnUpdate.setDisable(false);
            btnDelete.setDisable(false);
        }
    }

    public void cmbInstructorOnAction(ActionEvent event) {
        System.out.println("Selected Instructor ID: " + cmbInstructorId.getValue());
    }

    public void cmbCourseOnAction(ActionEvent event) {
        System.out.println("Selected Course ID: " + cmbCourseId.getValue());
    }

    public void cmbStudentOnAction(ActionEvent event) {
        System.out.println("Selected Student ID: " + cmbStudentId.getValue());
    }
}
