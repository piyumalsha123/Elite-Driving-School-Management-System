package lk.ijse.bo.custom.impl;

import lk.ijse.bo.custom.EnrollBO;
import lk.ijse.bo.exception.DuplicateException;
import lk.ijse.bo.exception.InUseException;
import lk.ijse.bo.util.EnrollEntityConverter;
import lk.ijse.bo.util.LessonEntityConverter;
import lk.ijse.bo.util.PaymentEntityConverter;
import lk.ijse.config.FactoryConfiguration;
import lk.ijse.dao.DAOFactory;
import lk.ijse.dao.DAOTypes;
import lk.ijse.dao.custom.CourseDAO;
import lk.ijse.dao.custom.EnrollDAO;
import lk.ijse.dao.custom.PaymentDAO;
import lk.ijse.dao.custom.StudentDAO;
import lk.ijse.dto.CourseDTO;
import lk.ijse.dto.EnrollDTO;
import lk.ijse.dto.PaymentDTO;
import lk.ijse.entity.*;
import org.hibernate.Session;

import java.sql.SQLException;
import java.util.*;

public class EnrollBOImpl implements EnrollBO {
    private final StudentDAO studentDAO = DAOFactory.getInstance().getDAO(DAOTypes.STUDENT);
    private final CourseDAO courseDAO = DAOFactory.getInstance().getDAO(DAOTypes.COURSE);
    private final EnrollDAO enrollDAO = DAOFactory.getInstance().getDAO(DAOTypes.ENROLL);

    @Override
    public List<EnrollDTO> getAllEnroll() throws SQLException {
        List<Enroll> enrolls = enrollDAO.getAll();
        List<EnrollDTO> enrollDTOS = new ArrayList<>();

        for (Enroll enroll : enrolls) {
            EnrollDTO enrollDTO = EnrollEntityConverter.getEnrollDTO(enroll);

            enrollDTO.setStudent_id(enroll.getStudent().getStudent_id());
            enrollDTO.setCourse_id(enroll.getCourse().getCourse_id());

            enrollDTO.setMethod(enroll.getMethod());
            enrollDTO.setStatus(enroll.getStatus());

            enrollDTOS.add(enrollDTO);
        }
        return enrollDTOS;
    }


    @Override
    public boolean saveEnroll(EnrollDTO dto) throws SQLException {
        Optional<Student> student = studentDAO.findById(dto.getStudent_id());
        Optional<Course> course = courseDAO.findById(dto.getCourse_id());

        Enroll enroll = EnrollEntityConverter.getEnroll(dto);

        enroll.setStudent(student.get());
        enroll.setCourse(course.get());
        enroll.setMethod(dto.getMethod());
        enroll.setStatus(dto.getStatus());

        return enrollDAO.save(enroll);
    }

    @Override
    public boolean updateEnroll(EnrollDTO dto) throws SQLException {
        Optional<Student> student = studentDAO.findById(dto.getStudent_id());
        Optional<Course> course = courseDAO.findById(dto.getCourse_id());

        Enroll enroll = EnrollEntityConverter.getEnroll(dto);

        enroll.setStudent(student.get());
        enroll.setCourse(course.get());
        enroll.setMethod(dto.getMethod());
        enroll.setStatus(dto.getStatus());

        return enrollDAO.update(enroll);
    }

    @Override
    public boolean deleteEnroll(String id) throws InUseException, SQLException {
        return enrollDAO.delete(id);
    }

    @Override
    public String getNextId() throws SQLException {
        String lastID = enrollDAO.getNextId();
        char tableChar = 'E';
        if (lastID != null) {
            String lastIdNumberString = lastID.substring(1);
            int lastIdNumber = Integer.parseInt(lastIdNumberString);
            int nextId = lastIdNumber + 1;
            return String.format( tableChar +"%03d", nextId);
        }
        return tableChar + "001";
    }

    @Override
    public Optional<EnrollDTO> getEnrollDetails(String enrollId) throws SQLException {
        return enrollDAO.findWithDetails(enrollId)
                .map(enroll -> new EnrollDTO(
                        enroll.getId(),
                        enroll.getDate(),
                        enroll.getFee(),
                        enroll.getStudent().getStudent_id(),
                        enroll.getCourse().getCourse_id(),
                        enroll.getMethod(),
                        enroll.getStatus()
                ));
    }

    @Override
    public Optional<EnrollDTO> findById(String enrollId) {
        try {
            Optional<Enroll> enrollOpt = enrollDAO.findById(enrollId);
            return enrollOpt.map(enroll -> new EnrollDTO(
                    enroll.getId(),
                    enroll.getDate(),
                    enroll.getFee(),
                    enroll.getStudent().getStudent_id(),
                    enroll.getCourse().getCourse_id(),
                    enroll.getMethod(),
                    enroll.getStatus()
            ));
        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    @Override
    public Optional<CourseDTO> getCourseById(String courseId) {
        try {
            Optional<Course> courseOpt = courseDAO.findById(courseId);
            if (courseOpt.isPresent()) {
                Course c = courseOpt.get();
                return Optional.of(new CourseDTO(c.getCourse_id(), c.getCourse_name(), c.getDuration(), c.getFee()));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public Map<String, Integer> getEnrollmentCountByCourse() {
        try (Session session = FactoryConfiguration.getInstance().getSession()) {
            String hql = "SELECT c.course_name, COUNT(e.course) " +
                    "FROM Enroll e JOIN Course c ON e.course = c.course_id " +
                    "GROUP BY c.course_name";

            List<Object[]> resultList = session.createQuery(hql, Object[].class).list();

            Map<String, Integer> map = new HashMap<>();
            for (Object[] row : resultList) {
                String courseName = (String) row[0];
                Long count = (Long) row[1];
                map.put(courseName, count.intValue());
            }

            return map;
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyMap();
        }
    }


}







