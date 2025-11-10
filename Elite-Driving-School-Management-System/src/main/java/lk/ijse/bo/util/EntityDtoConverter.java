package lk.ijse.bo.util;

import lk.ijse.dto.CourseDTO;
import lk.ijse.dto.InstructorDTO;
import lk.ijse.dto.StudentDTO;
import lk.ijse.entity.Course;
import lk.ijse.entity.Instructor;
import lk.ijse.entity.Student;

public class EntityDtoConverter {
    public Course getCourse(CourseDTO courseDTO) {
        Course course = new Course();
        course.setCourse_id(courseDTO.getCourse_id());
        course.setCourse_name(courseDTO.getCourse_name());
        course.setDuration(courseDTO.getDuration());
        course.setFee(courseDTO.getFee());
        return course;
    }

    public static CourseDTO getCourseDTO(Course course) {
        CourseDTO courseDTO = new CourseDTO();
        courseDTO.setCourse_id(course.getCourse_id());
        courseDTO.setCourse_name(course.getCourse_name());
        courseDTO.setDuration(course.getDuration());
        courseDTO.setFee(course.getFee());
        return courseDTO;
    }
}
