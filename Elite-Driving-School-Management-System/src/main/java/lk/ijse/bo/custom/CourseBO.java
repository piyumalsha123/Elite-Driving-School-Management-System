package lk.ijse.bo.custom;

import lk.ijse.bo.SuperBO;
import lk.ijse.bo.exception.DuplicateException;
import lk.ijse.bo.exception.InUseException;
import lk.ijse.dto.CourseDTO;

import java.sql.SQLException;
import java.util.List;

public interface CourseBO extends SuperBO {
    List<CourseDTO> getAllCourse() throws SQLException;

    boolean saveCourse(CourseDTO dto) throws SQLException;

    boolean updateCourse(CourseDTO dto) throws SQLException;

    boolean deleteCourse(String id) throws SQLException;

    String getNextId() throws SQLException;

    String generateNextCourseId() throws SQLException;

    List<String> getAllStudentIds() throws SQLException;

}
