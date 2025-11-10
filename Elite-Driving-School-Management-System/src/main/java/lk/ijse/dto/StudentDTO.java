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

public class StudentDTO {
    private String student_id;
    private String name;
    private String contact;
    private LocalDate dob;
    private LocalDate registration_date;
}
