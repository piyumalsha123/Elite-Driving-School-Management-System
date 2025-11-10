package lk.ijse.bo.custom.impl;

import lk.ijse.bo.custom.InstructorBO;
import lk.ijse.bo.exception.DuplicateException;
import lk.ijse.bo.exception.InUseException;
import lk.ijse.bo.util.InstructorEntityConverter;
import lk.ijse.bo.util.StudentEntityConverter;
import lk.ijse.dao.DAOFactory;
import lk.ijse.dao.DAOTypes;
import lk.ijse.dao.SQLUtil;
import lk.ijse.dao.custom.InstructorDAO;
import lk.ijse.dao.custom.StudentDAO;
import lk.ijse.dto.InstructorDTO;
import lk.ijse.dto.StudentDTO;
import lk.ijse.entity.Instructor;
import lk.ijse.entity.Student;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InstructorBOImpl implements InstructorBO {
    private final InstructorDAO instructorDAO = DAOFactory.getInstance().getDAO(DAOTypes.INSTRUCTOR);

    @Override
    public List<InstructorDTO> getAllInstructor() throws SQLException {
        InstructorEntityConverter instructorEntityConverter = new InstructorEntityConverter();
        List<Instructor> instructors = new ArrayList<>();
        instructors = instructorDAO.getAll();

        List<InstructorDTO> instructorDTOS = new ArrayList<>();
        for (Instructor instructor : instructors) {
            instructorDTOS.add(instructorEntityConverter.getInstructorDTO(instructor));
        }

        return instructorDTOS;
    }

    @Override
    public boolean saveInstructor(InstructorDTO dto) throws DuplicateException, Exception {
        InstructorEntityConverter instructorEntityConverter = new InstructorEntityConverter();
        Instructor instructor = instructorEntityConverter.getInstructor(dto);
        return instructorDAO.save(instructor);
    }

    @Override
    public boolean updateInstructor(InstructorDTO dto) throws SQLException {
        InstructorEntityConverter instructorEntityConverter = new InstructorEntityConverter();
        Instructor instructor = instructorEntityConverter.getInstructor(dto);
        return instructorDAO.update(instructor);
    }

    @Override
    public boolean deleteInstructor(String id) throws InUseException, Exception {
        return instructorDAO.delete(id);
    }

    @Override
    public String getNextId() throws SQLException {
        String lastID = instructorDAO.getNextId();
        char tableChar = 'I';
        if (lastID != null) {
            String lastIdNumberString = lastID.substring(1);
            int lastIdNumber = Integer.parseInt(lastIdNumberString);
            int nextId = lastIdNumber + 1;
            return String.format( tableChar +"%03d", nextId);
        }
        return tableChar + "001";
    }
}
