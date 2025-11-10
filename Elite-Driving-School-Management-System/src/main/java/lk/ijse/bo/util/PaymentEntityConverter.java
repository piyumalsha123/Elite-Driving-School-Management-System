package lk.ijse.bo.util;

import lk.ijse.dto.PaymentDTO;
import lk.ijse.entity.Payment;
import lk.ijse.entity.Student;
import lk.ijse.entity.Course;
import lk.ijse.entity.Enroll;
import lk.ijse.dao.DAOFactory;
import lk.ijse.dao.DAOTypes;
import lk.ijse.dao.custom.StudentDAO;
import lk.ijse.dao.custom.CourseDAO;
import lk.ijse.dao.custom.EnrollDAO;

import java.sql.SQLException;

public class PaymentEntityConverter {

    private static final StudentDAO studentDAO = (StudentDAO) DAOFactory.getDAO(DAOTypes.STUDENT);
    private static final EnrollDAO enrollDAO = (EnrollDAO) DAOFactory.getDAO(DAOTypes.ENROLL);
    private static final CourseDAO courseDAO = (CourseDAO) DAOFactory.getDAO(DAOTypes.COURSE);

    // Converts DTO → Entity
    public static Payment getPayment(PaymentDTO dto) throws SQLException {
        Payment payment = new Payment();
        payment.setPayment_id(dto.getPayment_id());

        Enroll enroll = enrollDAO.findById(dto.getEnroll_id())
                .orElseThrow(() -> new SQLException("Enroll not found: " + dto.getEnroll_id()));
        Student student = studentDAO.findById(dto.getStudent_id())
                .orElseThrow(() -> new SQLException("Student not found: " + dto.getStudent_id()));
        Course course = courseDAO.findById(dto.getCourse_id())
                .orElseThrow(() -> new SQLException("Course not found: " + dto.getCourse_id()));

        payment.setStudent(student);
        payment.setEnroll(enroll);
        payment.setCourse(course);

        payment.setTotalFee(dto.getTotalFee());
        payment.setPaidAmount(dto.getPaidFee());
        payment.setPendingAmount(dto.getPendingAmount());
        payment.setPaymentDate(dto.getPaymentDate());
        payment.setPaymentMethod(dto.getPaymentMethod());
        payment.setPaymentStatus(dto.getPaymentStatus());

        return payment;
    }

    public static PaymentDTO getPaymentDTO(Payment payment) {
        PaymentDTO dto = new PaymentDTO();
        dto.setPayment_id(payment.getPayment_id());
        dto.setEnroll_id(payment.getEnroll().getId());
        dto.setStudent_id(payment.getStudent().getStudent_id());
        dto.setCourse_id(payment.getCourse().getCourse_id());
        dto.setTotalFee(payment.getTotalFee());
        dto.setPaidFee(payment.getPaidAmount());
        dto.setPendingAmount(payment.getPendingAmount());
        dto.setPaymentDate(payment.getPaymentDate());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setPaymentStatus(payment.getPaymentStatus());
        return dto;
    }

}
