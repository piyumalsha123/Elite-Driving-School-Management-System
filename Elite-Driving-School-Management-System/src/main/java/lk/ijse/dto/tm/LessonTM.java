package lk.ijse.dto.tm;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class LessonTM {

    private String lessonId;
    private String lessonName;
    private String instructorId;
    private String courseId;
    private String studentId;
    private LocalDate date;
    private LocalTime time;
    private String status;
}
