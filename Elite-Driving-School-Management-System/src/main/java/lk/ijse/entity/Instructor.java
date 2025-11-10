package lk.ijse.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name="instructors")
public class Instructor {
    @Id
    private String instructor_id;

    @Column(nullable = false)
    private String instructor_name;

    @Column(unique = true,nullable = false)
    private String contact;

    @Column(unique = true,nullable = false)
    private String email;

    @OneToMany(mappedBy = "instructor" , cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Lesson> lessons;

}
