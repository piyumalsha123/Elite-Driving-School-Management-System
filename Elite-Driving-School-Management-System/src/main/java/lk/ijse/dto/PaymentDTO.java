package lk.ijse.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class PaymentDTO {
    private String payment_id;
    private String enroll_id;
    private String student_id;
    private String course_id;
    private double totalFee;
    private double paidFee;
    private double pendingAmount;
    private LocalDate paymentDate;
    private String paymentMethod;
   private String paymentStatus;

}

