package lk.ijse.dao.custom;

import lk.ijse.dao.CrudDAO;
import lk.ijse.entity.Course;
import lk.ijse.entity.Enroll;

import java.sql.SQLException;
import java.util.Optional;

public interface EnrollDAO extends CrudDAO<Enroll> {
    String getNextId();
    Optional<Enroll> findWithDetails(String enrollId) throws SQLException;

}
