package lk.ijse.dto.tm;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PaymentTM {
    private String payment_id;
    private String enroll_id;
    private String student_id;
    private String course_id;
    private double totalFee;
    private double paidAmount;
    private double pendingAmount;
    private LocalDate paymentDate;
    private String paymentMethod;
    private String paymentStatus;
}
