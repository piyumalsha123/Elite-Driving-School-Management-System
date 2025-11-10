package lk.ijse.bo.custom;

import lk.ijse.bo.SuperBO;
import lk.ijse.bo.exception.DuplicateException;
import lk.ijse.bo.exception.InUseException;
import lk.ijse.dto.CourseDTO;
import lk.ijse.dto.EnrollDTO;
import lk.ijse.dto.LessonDTO;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface EnrollBO extends SuperBO {
    List<EnrollDTO> getAllEnroll() throws SQLException;

    boolean saveEnroll(EnrollDTO dto) throws DuplicateException, SQLException;

    boolean updateEnroll(EnrollDTO dto) throws SQLException;

    boolean deleteEnroll(String id) throws InUseException, SQLException;

    String getNextId() throws SQLException;

    Optional<EnrollDTO> getEnrollDetails(String enrollId) throws SQLException;

    Optional<EnrollDTO> findById(String enrollId);

    Optional<CourseDTO> getCourseById(String courseId);

    Map<String, Integer> getEnrollmentCountByCourse();
}
