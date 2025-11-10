package lk.ijse.bo.custom;

import lk.ijse.bo.SuperBO;
import lk.ijse.bo.exception.DuplicateException;
import lk.ijse.bo.exception.InUseException;
import lk.ijse.dto.PaymentDTO;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface PaymentBO extends SuperBO {

    // Fetch all payments
    List<PaymentDTO> getAllPayments() throws Exception;

    // Save a new payment
    boolean savePayment(PaymentDTO dto) throws DuplicateException, SQLException;

    // Update an existing payment
    boolean updatePayment(PaymentDTO dto) throws SQLException;

    // Delete a payment by ID
    boolean deletePayment(String id) throws InUseException, SQLException;

    // Generate the next Payment ID
    String getNextId() throws SQLException;

    // Find a payment by enroll ID
    PaymentDTO findByEnrollId(String enrollId) throws Exception;

    Optional<PaymentDTO> getPaymentByEnrollId(String enrollId);

    // Total paid amount for a given enroll
    double getTotalPaidAmount(String enrollId);

    // Fetch course fee by enroll ID
    double getCourseFeeByEnrollId(String enrollId);
}
