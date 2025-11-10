package lk.ijse.bo.custom.impl;

import lk.ijse.bo.custom.CourseBO;
import lk.ijse.bo.exception.DuplicateException;
import lk.ijse.bo.exception.InUseException;
import lk.ijse.bo.util.EntityDtoConverter;
import lk.ijse.config.FactoryConfiguration;
import lk.ijse.dao.DAOFactory;
import lk.ijse.dao.DAOTypes;
import lk.ijse.dao.SQLUtil;
import lk.ijse.dao.custom.CourseDAO;
import lk.ijse.dto.CourseDTO;
import lk.ijse.entity.Course;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CourseBOImpl implements CourseBO {
    private final CourseDAO courseDAO = DAOFactory.getInstance().getDAO(DAOTypes.COURSE);
    @Override
    public List<CourseDTO> getAllCourse() throws SQLException {
        EntityDtoConverter entityDtoConverter = new EntityDtoConverter();
        List<Course> courses = new ArrayList<>();
        courses = courseDAO.getAll();

        List<CourseDTO> courseDTOS = new ArrayList<>();
        for (Course course : courses) {
            courseDTOS.add(entityDtoConverter.getCourseDTO(course));
        }

        return courseDTOS;
    }

    @Override
    public boolean saveCourse(CourseDTO dto) throws SQLException{
        EntityDtoConverter entityDtoConverter = new EntityDtoConverter();
        Course course = entityDtoConverter.getCourse(dto);
        return courseDAO.save(course);
    }

    @Override
    public boolean updateCourse(CourseDTO dto) throws SQLException {
        EntityDtoConverter entityDtoConverter = new EntityDtoConverter();
        Course course = entityDtoConverter.getCourse(dto);
        return courseDAO.update(course);
    }

    @Override
    public boolean deleteCourse(String id) throws SQLException {
        return courseDAO.delete(id);
    }


    @Override
    public String getNextId() throws SQLException {
        String lastID = courseDAO.getNextId();
        char tableChar = 'C';
        if (lastID != null) {
            String lastIdNumberString = lastID.substring(1);
            int lastIdNumber = Integer.parseInt(lastIdNumberString);
            int nextId = lastIdNumber + 1;
            return String.format( tableChar +"%03d", nextId);
        }
        return tableChar + "001";
    }


    @Override
    public String generateNextCourseId() throws SQLException {
        return "";
    }

    @Override
    public List<String> getAllStudentIds() throws SQLException {
        return List.of();
    }
}
