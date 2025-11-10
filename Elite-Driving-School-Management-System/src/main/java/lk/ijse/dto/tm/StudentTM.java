package lk.ijse.dto.tm;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class StudentTM {
    private String studentID;
    private String studentName;
    private String studentContact;
    private LocalDate dob;
    private LocalDate regDate;
}
