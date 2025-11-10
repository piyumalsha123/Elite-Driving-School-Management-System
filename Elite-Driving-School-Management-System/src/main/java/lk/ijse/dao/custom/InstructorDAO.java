package lk.ijse.dao.custom;

import lk.ijse.dao.CrudDAO;
import lk.ijse.entity.Instructor;
import lk.ijse.entity.Student;

public interface InstructorDAO extends CrudDAO<Instructor> {

    String getNextId();
}
