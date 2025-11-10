package lk.ijse.dao.custom;

import lk.ijse.dao.CrudDAO;
import lk.ijse.entity.Payment;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface PaymentDAO extends CrudDAO<Payment> {

    // Get all payments
    List<Payment> getAll() throws SQLException;

    // Get next payment ID
    String getNextId() throws SQLException;

    // Find a payment by Enroll ID
    Optional<Payment> findByEnrollId(String enrollId) throws SQLException;

    // Get all payments (duplicate of getAll, for convenience)
    List<Payment> findAll() throws SQLException;

    // Find payment and fetch enroll, student, course details
    Payment findPaymentWithEnroll(String enrollId) throws SQLException;

    // Find a payment by payment ID
    Payment find(String paymentId) throws SQLException;

    // Get all payment IDs
    List<String> getAllIds() throws SQLException;

    List<Payment> findAllByEnrollId(String enrollId);
}
