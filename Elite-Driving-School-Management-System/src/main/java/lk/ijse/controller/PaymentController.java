package lk.ijse.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import lk.ijse.bo.BOFactory;
import lk.ijse.bo.BOTypes;
import lk.ijse.bo.custom.EnrollBO;
import lk.ijse.bo.custom.PaymentBO;
import lk.ijse.bo.exception.DuplicateException;
import lk.ijse.bo.exception.InUseException;
import lk.ijse.dto.CourseDTO;
import lk.ijse.dto.EnrollDTO;
import lk.ijse.dto.PaymentDTO;
import lk.ijse.dto.tm.PaymentTM;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class PaymentController implements Initializable {

    // Buttons
    @FXML private Button btnAdd, btnClear, btnDelete, btnSearch, btnUpdate;

    // ComboBoxes
    @FXML private ComboBox<String> cmbMethod, cmbPayStatus;

    // Table + columns
    @FXML private TableView<PaymentTM> tblPayments;
    @FXML private TableColumn<PaymentTM, String> colPaymentId, colEnrollId, colStudentId, colCourseId, colMethod, colStatus;
    @FXML private TableColumn<PaymentTM, Double> colCourseFee, colPaid, colPending;

    // Labels
    @FXML private Label lblPaymentId, lblStudentId, lblCourseId, lblCourseFee, lblPaidAmount, lblPendingAmount, lblStatus;

    // Search field
    @FXML private TextField txtEnrollId;

    private final PaymentBO paymentBO = (PaymentBO) BOFactory.getInstance().getBO(BOTypes.PAYMENT);
    private final EnrollBO enrollBO = (EnrollBO) BOFactory.getInstance().getBO(BOTypes.ENROLL);
    private final ObservableList<PaymentTM> paymentList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize combos
        cmbMethod.setItems(FXCollections.observableArrayList("Cash", "Card", "Online"));
        cmbPayStatus.setItems(FXCollections.observableArrayList("PAID", "PENDING"));

        // Initialize columns
        colPaymentId.setCellValueFactory(new PropertyValueFactory<>("payment_id"));
        colEnrollId.setCellValueFactory(new PropertyValueFactory<>("enroll_id"));
        colStudentId.setCellValueFactory(new PropertyValueFactory<>("student_id"));
        colCourseId.setCellValueFactory(new PropertyValueFactory<>("course_id"));
        colCourseFee.setCellValueFactory(new PropertyValueFactory<>("totalFee"));
        colPaid.setCellValueFactory(new PropertyValueFactory<>("paidAmount"));
        colPending.setCellValueFactory(new PropertyValueFactory<>("pendingAmount"));
        colMethod.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));

        // Setup table
        tblPayments.setItems(paymentList);

        loadAllPayments();

        // Table row select → fill labels
        tblPayments.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) fillPaymentDetails(newSel);
        });
    }

    private void loadAllPayments() {
        paymentList.clear();
        try {
            List<PaymentDTO> allPayments = paymentBO.getAllPayments();
            System.out.println("Total payments: " + allPayments.size()); // debug
            for (PaymentDTO dto : allPayments) {
                System.out.println(dto.getPayment_id()); // debug
                paymentList.add(new PaymentTM(
                        dto.getPayment_id(),
                        dto.getEnroll_id(),
                        dto.getStudent_id(),
                        dto.getCourse_id(),
                        dto.getTotalFee(),
                        dto.getPaidFee(),
                        dto.getPendingAmount(),
                        dto.getPaymentDate(),
                        dto.getPaymentMethod(),
                        dto.getPaymentStatus()
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to load payments: " + e.getMessage()).show();
        }
    }


    private void fillPaymentDetails(PaymentTM tm) {
        lblPaymentId.setText(tm.getPayment_id());
        txtEnrollId.setText(tm.getEnroll_id());
        lblStudentId.setText(tm.getStudent_id());
        lblCourseId.setText(tm.getCourse_id());
        lblCourseFee.setText(String.valueOf(tm.getTotalFee()));
        lblPaidAmount.setText(String.valueOf(tm.getPaidAmount()));
        lblPendingAmount.setText(String.valueOf(tm.getPendingAmount()));
        lblStatus.setText(tm.getPaymentStatus());
        cmbMethod.setValue(tm.getPaymentMethod());
        cmbPayStatus.setValue(tm.getPaymentStatus());
    }

    @FXML
    void btnAddPaymentOnAction(ActionEvent event) {
            try {
                PaymentDTO dto = new PaymentDTO(
                        paymentBO.getNextId(),
                        txtEnrollId.getText(),
                        lblStudentId.getText(),
                        lblCourseId.getText(),
                        Double.parseDouble(lblCourseFee.getText().isEmpty() ? "0" : lblCourseFee.getText()),
                        Double.parseDouble(lblPaidAmount.getText().isEmpty() ? "0" : lblPaidAmount.getText()),
                        Double.parseDouble(lblPendingAmount.getText().isEmpty() ? "0" : lblPendingAmount.getText()),
                        LocalDate.now(),
                        cmbMethod.getValue(),
                        cmbPayStatus.getValue()
                );

                boolean added = paymentBO.savePayment(dto);
                if (added) {
                    // Add to TableView immediately
                    paymentList.add(new PaymentTM(
                            dto.getPayment_id(),
                            dto.getEnroll_id(),
                            dto.getStudent_id(),
                            dto.getCourse_id(),
                            dto.getTotalFee(),
                            dto.getPaidFee(),
                            dto.getPendingAmount(),
                            dto.getPaymentDate(),
                            dto.getPaymentMethod(),
                            dto.getPaymentStatus()
                    ));

                    new Alert(Alert.AlertType.INFORMATION, "Payment added successfully!").show();
                    clearFields();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Failed to add payment!").show();
                }

            } catch (DuplicateException | SQLException e) {
                new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Unexpected error: " + e.getMessage()).show();
            }
        }


    @FXML
    void btnUpdateOnAction(ActionEvent event) {
        try {
            PaymentDTO dto = new PaymentDTO(
                    lblPaymentId.getText(),
                    txtEnrollId.getText(),
                    lblStudentId.getText(),
                    lblCourseId.getText(),
                    Double.parseDouble(lblCourseFee.getText().isEmpty() ? "0" : lblCourseFee.getText()),
                    Double.parseDouble(lblPaidAmount.getText().isEmpty() ? "0" : lblPaidAmount.getText()),
                    Double.parseDouble(lblPendingAmount.getText().isEmpty() ? "0" : lblPendingAmount.getText()),
                    LocalDate.now(),
                    cmbMethod.getValue(),
                    cmbPayStatus.getValue()
            );

            boolean updated = paymentBO.updatePayment(dto);
            if (updated) {
                new Alert(Alert.AlertType.INFORMATION, "Payment updated successfully!").show();
                loadAllPayments();
                clearFields();
            } else {
                new Alert(Alert.AlertType.ERROR, "Failed to update payment!").show();
            }

        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Unexpected error: " + e.getMessage()).show();
        }
    }

    @FXML
    void btnDeleteOnAction(ActionEvent event) {
        String paymentId = lblPaymentId.getText();

        if (paymentId == null || paymentId.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please select a payment to delete").show();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete payment ID: " + paymentId + "?",
                ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.YES) return;

        try {
            boolean deleted = paymentBO.deletePayment(paymentId);
            if (deleted) {
                new Alert(Alert.AlertType.INFORMATION, "Payment deleted successfully!").show();
                loadAllPayments();
                clearFields();
            } else {
                new Alert(Alert.AlertType.ERROR, "Failed to delete payment!").show();
            }
        } catch (InUseException e) {
            new Alert(Alert.AlertType.ERROR, "Cannot delete payment, it is in use: " + e.getMessage()).show();
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "SQL Error: " + e.getMessage()).show();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Unexpected error: " + e.getMessage()).show();
        }
    }


    @FXML
    void btnSearchOnAction(ActionEvent event) {
        String enrollId = txtEnrollId.getText().trim();
        loadPaymentDetails(enrollId);
    }


    private void loadPaymentDetails(String enrollId) {
        if (enrollId == null || enrollId.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Enroll ID cannot be empty").show();
            return;
        }

        try {
            // 1️⃣ Get the enrollment by ID
            Optional<EnrollDTO> enrollOpt = enrollBO.findById(enrollId);
            if (enrollOpt.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "No such Enroll ID: " + enrollId).show();
                clearFields();
                return;
            }

            EnrollDTO enroll = enrollOpt.get();
            lblStudentId.setText(enroll.getStudent_id());
            lblCourseId.setText(enroll.getCourse_id());

            // 2️⃣ Get standard Course Fee from Course table
            Optional<CourseDTO> courseOpt = enrollBO.getCourseById(enroll.getCourse_id());
            double courseFee = courseOpt.map(CourseDTO::getFee).orElse(0.0);
            lblCourseFee.setText(String.valueOf(courseFee));

            // 3️⃣ Get Paid Fee from Enroll table
            double paidAmount = enroll.getFee(); // actual paid by student
            lblPaidAmount.setText(String.valueOf(paidAmount));

            // 4️⃣ Calculate Pending Amount
            double pending = courseFee - paidAmount;
            lblPendingAmount.setText(String.valueOf(pending));

            // 5️⃣ Set other Payment fields if existing
            Optional<PaymentDTO> paymentOpt = paymentBO.getPaymentByEnrollId(enrollId);
            if (paymentOpt.isPresent()) {
                PaymentDTO payment = paymentOpt.get();
                lblPaymentId.setText(payment.getPayment_id());
                lblStatus.setText(payment.getPaymentStatus());
                cmbMethod.setValue(payment.getPaymentMethod());
                cmbPayStatus.setValue(payment.getPaymentStatus());
            } else {
                lblPaymentId.setText(paymentBO.getNextId());
                lblStatus.setText("PENDING");
                cmbMethod.getSelectionModel().clearSelection();
                cmbPayStatus.getSelectionModel().clearSelection();
            }

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error retrieving payment details: " + e.getMessage()).show();
        }
    }


    @FXML
    void btnClearOnAction(ActionEvent event) {
        clearFields();
    }

    private void clearFields() {
        lblPaymentId.setText("");
        txtEnrollId.clear();
        lblStudentId.setText("");
        lblCourseId.setText("");
        lblCourseFee.setText("");
        lblPaidAmount.setText("");
        lblPendingAmount.setText("");
        lblStatus.setText("");
        cmbMethod.getSelectionModel().clearSelection();
        cmbPayStatus.getSelectionModel().clearSelection();
    }

    @FXML
    void tblOnMouseClick(MouseEvent event) {
        PaymentTM tm = tblPayments.getSelectionModel().getSelectedItem();
        if (tm != null) fillPaymentDetails(tm);
    }
}
