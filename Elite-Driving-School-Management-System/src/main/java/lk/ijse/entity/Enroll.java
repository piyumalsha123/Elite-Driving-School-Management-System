package lk.ijse.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Table(name = "enroll")
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Enroll {

    @Id
    private String id; // keep as String if you generate manually, otherwise use @GeneratedValue

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private Double fee;

    @ManyToOne(fetch = FetchType.LAZY) // lazy is safer
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false)
    private String method;

    @Column(nullable = false)
    private String status;

    @OneToMany(
            mappedBy = "enroll",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY // changed from EAGER to LAZY to prevent ResultSet issues
    )
    private List<Payment> payments = new ArrayList<>();

    // Convenience method to add payment
    public void addPayment(Payment payment) {
        payments.add(payment);
        payment.setEnroll(this);
    }

    // Convenience method to remove payment
    public void removePayment(Payment payment) {
        payments.remove(payment);
        payment.setEnroll(null);
    }
}
