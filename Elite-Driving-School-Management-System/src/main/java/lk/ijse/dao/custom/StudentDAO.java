package lk.ijse.dao.custom;

import lk.ijse.dao.CrudDAO;
import lk.ijse.entity.Student;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface StudentDAO extends CrudDAO<Student> {
    String getNextId() throws SQLException;

    Student find(String selectedStudentId) throws SQLException;
}
