package lk.ijse.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @Column(name = "payment_id", nullable = false, unique = true)
    private String payment_id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "enroll_id", nullable = false)
    private Enroll enroll;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "total_fee", nullable = false)
    private double totalFee; // Full course fee

    @Column(name = "paid_amount", nullable = false)
    private double paidAmount; // Already paid

    @Column(name = "pending_amount", nullable = false)
    private double pendingAmount; // Remaining fee

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "payment_method", nullable = false)
    private String paymentMethod;

    @Column(name = "payment_status", nullable = false)
    private String paymentStatus; // PAID / PENDING

    @Override
    public String toString() {
        return "Payment{" +
                "payment_id='" + payment_id + '\'' +
                ", enroll=" + (enroll != null ? enroll.getId() : null) +
                ", student=" + (student != null ? student.getStudent_id() : null) +
                ", course=" + (course != null ? course.getCourse_id() : null) +
                ", totalFee=" + totalFee +
                ", paidAmount=" + paidAmount +
                ", pendingAmount=" + pendingAmount +
                ", paymentDate=" + paymentDate +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", paymentStatus='" + paymentStatus + '\'' +
                '}';
    }


}
