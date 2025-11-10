package lk.ijse.bo.custom;

import lk.ijse.bo.SuperBO;
import lk.ijse.bo.exception.DuplicateException;
import lk.ijse.bo.exception.InUseException;
import lk.ijse.dto.LessonDTO;

import java.sql.SQLException;
import java.util.List;

public interface LessonBO extends SuperBO {
    List<LessonDTO> getAllLessons() throws SQLException;

    boolean saveLesson(LessonDTO dto) throws DuplicateException, SQLException;

    boolean updateLesson(LessonDTO dto) throws SQLException;

    boolean deleteLesson(String id) throws InUseException, SQLException;

    String getNextId() throws SQLException;
}
