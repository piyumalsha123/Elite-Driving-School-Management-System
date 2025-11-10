package lk.ijse.bo.custom.impl;

import lk.ijse.bo.custom.PaymentBO;
import lk.ijse.bo.exception.DuplicateException;
import lk.ijse.bo.exception.InUseException;
import lk.ijse.bo.util.PaymentEntityConverter;
import lk.ijse.dao.DAOFactory;
import lk.ijse.dao.DAOTypes;
import lk.ijse.dao.custom.PaymentDAO;
import lk.ijse.dao.custom.StudentDAO;
import lk.ijse.dao.custom.CourseDAO;
import lk.ijse.dao.custom.EnrollDAO;
import lk.ijse.dto.PaymentDTO;
import lk.ijse.entity.Payment;
import lk.ijse.entity.Student;
import lk.ijse.entity.Course;
import lk.ijse.entity.Enroll;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class PaymentBOImpl implements PaymentBO {

    private final PaymentDAO paymentDAO = DAOFactory.getInstance().getDAO(DAOTypes.PAYMENT);
    private final StudentDAO studentDAO = DAOFactory.getInstance().getDAO(DAOTypes.STUDENT);
    private final CourseDAO courseDAO = DAOFactory.getInstance().getDAO(DAOTypes.COURSE);
    private final EnrollDAO enrollDAO = DAOFactory.getInstance().getDAO(DAOTypes.ENROLL);

    @Override
    public List<PaymentDTO> getAllPayments() throws SQLException {
        List<Payment> payments = paymentDAO.getAll();

        return payments.stream().map(p -> new PaymentDTO(
                p.getPayment_id(),
                p.getEnroll().getId(),
                p.getEnroll().getStudent().getStudent_id(),
                p.getEnroll().getCourse().getCourse_id(),
                p.getTotalFee(),
                p.getPaidAmount(),
                p.getPendingAmount(),
                p.getPaymentDate(),
                p.getPaymentMethod(),
                p.getPaymentStatus()
        )).collect(Collectors.toList());
    }


    @Override
    public boolean savePayment(PaymentDTO dto) throws DuplicateException, SQLException {
        if (paymentDAO.findById(dto.getPayment_id()).isPresent()) {
            throw new DuplicateException("Payment already exists with ID: " + dto.getPayment_id());
        }

        Enroll enroll = enrollDAO.findById(dto.getEnroll_id())
                .orElseThrow(() -> new SQLException("Enroll not found: " + dto.getEnroll_id()));
        Student student = studentDAO.findById(dto.getStudent_id())
                .orElseThrow(() -> new SQLException("Student not found: " + dto.getStudent_id()));
        Course course = courseDAO.findById(dto.getCourse_id())
                .orElseThrow(() -> new SQLException("Course not found: " + dto.getCourse_id()));

        Payment payment = PaymentEntityConverter.getPayment(dto);
        payment.setStudent(student);
        payment.setEnroll(enroll);
        payment.setCourse(course);

        return paymentDAO.save(payment);
    }

    @Override
    public boolean updatePayment(PaymentDTO dto) throws SQLException {
        Enroll enroll = enrollDAO.findById(dto.getEnroll_id())
                .orElseThrow(() -> new SQLException("Enroll not found: " + dto.getEnroll_id()));
        Student student = studentDAO.findById(dto.getStudent_id())
                .orElseThrow(() -> new SQLException("Student not found: " + dto.getStudent_id()));
        Course course = courseDAO.findById(dto.getCourse_id())
                .orElseThrow(() -> new SQLException("Course not found: " + dto.getCourse_id()));

        Payment payment = PaymentEntityConverter.getPayment(dto);
        payment.setStudent(student);
        payment.setEnroll(enroll);
        payment.setCourse(course);

        return paymentDAO.update(payment);
    }

    @Override
    public boolean deletePayment(String id) throws InUseException, SQLException {
        // Check if payment exists
        Optional<Payment> paymentOpt = paymentDAO.findById(id);
        if (paymentOpt.isEmpty()) {
            throw new InUseException("Payment not found with ID: " + id);
        }

        // Delete payment
        return paymentDAO.delete(id);
    }

    @Override
    public String getNextId() throws SQLException {
        String lastId = paymentDAO.getLastId();
        char prefix = 'P';
        if (lastId != null) {
            int lastNumber = Integer.parseInt(lastId.substring(1));
            int nextNumber = lastNumber + 1;
            return String.format(prefix + "%03d", nextNumber);
        }
        return prefix + "001";
    }

    @Override
    public PaymentDTO findByEnrollId(String enrollId) throws Exception {
        Optional<Payment> paymentOpt = paymentDAO.findByEnrollId(enrollId);
        return paymentOpt.map(PaymentEntityConverter::getPaymentDTO).orElse(null);
    }

    @Override
    public Optional<PaymentDTO> getPaymentByEnrollId(String enrollId) {
        try {
            Payment payment = paymentDAO.findPaymentWithEnroll(enrollId);
            if (payment != null) {
                return Optional.of(PaymentEntityConverter.getPaymentDTO(payment));
            }
            return Optional.empty();
        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    @Override
    public double getTotalPaidAmount(String enrollId) {
        try {
            List<Payment> payments = paymentDAO.findAllByEnrollId(enrollId);
            double totalPaid = 0;
            for (Payment p : payments) {
                totalPaid += p.getPaidAmount(); // match the entity's field name
            }
            return totalPaid;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public double getCourseFeeByEnrollId(String enrollId) {
        try {
            Optional<Enroll> enrollOpt = enrollDAO.findById(enrollId);
            if (enrollOpt.isPresent()) {
                Course course = enrollOpt.get().getCourse();
                if (course != null) {
                    return course.getFee();
                }
            }
            return 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }


}





