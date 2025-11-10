package lk.ijse.bo.custom.impl;

import lk.ijse.bo.custom.StudentBO;
import lk.ijse.bo.exception.InUseException;
import lk.ijse.bo.util.StudentEntityConverter;
import lk.ijse.dao.DAOFactory;
import lk.ijse.dao.DAOTypes;
import lk.ijse.dao.SQLUtil;
import lk.ijse.dao.custom.StudentDAO;
import lk.ijse.dto.StudentDTO;
import lk.ijse.entity.Student;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentBOImpl implements StudentBO {
    private final StudentDAO studentDAO = DAOFactory.getInstance().getDAO(DAOTypes.STUDENT);

    @Override
    public List<StudentDTO> getAllStudent() throws SQLException {
        StudentEntityConverter studentEntityConverter = new StudentEntityConverter();
        List<Student> students = new ArrayList<>();
        students = studentDAO.getAll();

        List<StudentDTO> studentDTOS = new ArrayList<>();
        for (Student student : students) {
            studentDTOS.add(studentEntityConverter.getStudentDTO(student));
        }

        return studentDTOS;
    }

    @Override
    public boolean saveStudent(StudentDTO dto) throws SQLException {
        StudentEntityConverter studentEntityConverter = new StudentEntityConverter();
        Student student = studentEntityConverter.getStudent(dto);
        return studentDAO.save(student);
    }

    @Override
    public boolean updateStudent(StudentDTO dto) throws SQLException {
        StudentEntityConverter studentEntityConverter = new StudentEntityConverter();
        Student student = studentEntityConverter.getStudent(dto);
        return studentDAO.update(student);
    }

    @Override
    public boolean deleteStudent(String id) throws InUseException, Exception {
        return studentDAO.delete(id);
    }

    @Override
    public String getNextId() throws SQLException {
        String lastID = studentDAO.getNextId();
        char tableChar = 'S';
        if (lastID != null) {
            String lastIdNumberString = lastID.substring(1);
          int lastIdNumber = Integer.parseInt(lastIdNumberString);
          int nextId = lastIdNumber + 1;
          return String.format( tableChar +"%03d", nextId);
        }
      return tableChar + "001";
    }
}
