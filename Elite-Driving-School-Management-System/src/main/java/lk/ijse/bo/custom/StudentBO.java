package lk.ijse.bo.custom;

import lk.ijse.bo.SuperBO;
import lk.ijse.bo.exception.DuplicateException;
import lk.ijse.bo.exception.InUseException;
import lk.ijse.dto.StudentDTO;

import java.sql.SQLException;
import java.util.List;

public interface StudentBO extends SuperBO {
    List<StudentDTO> getAllStudent() throws SQLException;

    boolean saveStudent(StudentDTO dto) throws DuplicateException, Exception;

    boolean updateStudent(StudentDTO dto) throws SQLException;

    boolean deleteStudent(String id) throws InUseException, Exception;

    String getNextId() throws SQLException;
}
