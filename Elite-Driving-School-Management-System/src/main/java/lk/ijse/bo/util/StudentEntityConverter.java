package lk.ijse.bo.util;

import lk.ijse.dto.CourseDTO;
import lk.ijse.dto.StudentDTO;
import lk.ijse.entity.Course;
import lk.ijse.entity.Student;

public class StudentEntityConverter {
    public Student getStudent(StudentDTO studentDTO) {
        Student student = new Student();
        student.setStudent_id(studentDTO.getStudent_id());
        student.setName(studentDTO.getName());
        student.setContact(studentDTO.getContact());
        student.setDob(studentDTO.getDob());
        student.setRegistration_date(studentDTO.getRegistration_date());
        return student;
    }

    public StudentDTO getStudentDTO(Student student) {
        StudentDTO studentDTO = new StudentDTO();
        studentDTO.setStudent_id(student.getStudent_id());
        studentDTO.setName(student.getName());
        studentDTO.setContact(student.getContact());
        studentDTO.setDob(student.getDob());
        studentDTO.setRegistration_date(student.getRegistration_date());
        return studentDTO;
    }
}
