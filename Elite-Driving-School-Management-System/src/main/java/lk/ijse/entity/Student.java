package lk.ijse.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "students")
public class Student {
    @Id
    private String student_id;

    @Column( nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String contact;

    @Column( nullable = false)
    private LocalDate dob;

    @Column( nullable = false)
    private LocalDate registration_date;

    @OneToMany(mappedBy = "student", cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    private List<Payment> payments;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Enroll> enroll;

    @OneToMany(mappedBy = "student",cascade = CascadeType.ALL , fetch = FetchType.EAGER)
    private List<Lesson> lessons;


}
