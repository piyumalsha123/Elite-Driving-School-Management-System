package lk.ijse.dto;

import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lk.ijse.entity.Course;
import lk.ijse.entity.Instructor;
import lk.ijse.entity.Student;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class LessonDTO {
    private String lesson_id;
    private String lesson_name;
    private String instructor_id;
    private String course_id;
    private String student_id;
    private LocalDate date;
    private LocalTime time;
    private String status;
}
