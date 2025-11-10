package lk.ijse.bo.custom;

import lk.ijse.bo.SuperBO;
import lk.ijse.bo.exception.DuplicateException;
import lk.ijse.bo.exception.InUseException;
import lk.ijse.dto.InstructorDTO;
import lk.ijse.dto.StudentDTO;

import java.sql.SQLException;
import java.util.List;

public interface InstructorBO extends SuperBO {

    List<InstructorDTO> getAllInstructor() throws SQLException;

    boolean saveInstructor(InstructorDTO dto) throws DuplicateException, Exception;

    boolean updateInstructor(InstructorDTO dto) throws SQLException;

    boolean deleteInstructor(String id) throws InUseException, Exception;

    String getNextId() throws SQLException;
}
