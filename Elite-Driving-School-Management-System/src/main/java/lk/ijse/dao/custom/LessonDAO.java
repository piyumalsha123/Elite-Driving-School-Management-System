package lk.ijse.dao.custom;

import lk.ijse.dao.CrudDAO;
import lk.ijse.entity.Lesson;
import lk.ijse.entity.Student;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface LessonDAO extends CrudDAO<Lesson> {
    List<Lesson> getAll();
    String getNextId() throws SQLException;

    Lesson find(String selectedLessonId) throws SQLException;
}
