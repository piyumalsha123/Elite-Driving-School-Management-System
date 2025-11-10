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

public class EnrollTM {
    private String id;
    private LocalDate date;
    private Double fee;
    private String student_id;
    private String course_id;
    private String method;
    private String status;

}
