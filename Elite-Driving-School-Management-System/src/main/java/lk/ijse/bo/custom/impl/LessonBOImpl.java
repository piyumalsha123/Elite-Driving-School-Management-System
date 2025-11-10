package lk.ijse.bo.custom.impl;

import lk.ijse.bo.custom.LessonBO;
import lk.ijse.bo.exception.DuplicateException;
import lk.ijse.bo.exception.InUseException;
import lk.ijse.bo.util.EntityDtoConverter;
import lk.ijse.bo.util.InstructorEntityConverter;
import lk.ijse.bo.util.LessonEntityConverter;
import lk.ijse.bo.util.StudentEntityConverter;
import lk.ijse.config.FactoryConfiguration;
import lk.ijse.dao.DAOFactory;
import lk.ijse.dao.DAOTypes;
import lk.ijse.dao.SQLUtil;
import lk.ijse.dao.custom.CourseDAO;
import lk.ijse.dao.custom.InstructorDAO;
import lk.ijse.dao.custom.LessonDAO;
import lk.ijse.dao.custom.StudentDAO;
import lk.ijse.dto.CourseDTO;
import lk.ijse.dto.InstructorDTO;
import lk.ijse.dto.LessonDTO;
import lk.ijse.dto.StudentDTO;
import lk.ijse.entity.Course;
import lk.ijse.entity.Instructor;
import lk.ijse.entity.Lesson;
import lk.ijse.entity.Student;
import org.hibernate.Session;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LessonBOImpl implements LessonBO {


    private final CourseDAO courseDAO = DAOFactory.getInstance().getDAO(DAOTypes.COURSE);
    private final StudentDAO studentDAO = DAOFactory.getInstance().getDAO(DAOTypes.STUDENT);
    private final InstructorDAO instructorDAO = DAOFactory.getInstance().getDAO(DAOTypes.INSTRUCTOR);
    private final LessonDAO lessonDAO = DAOFactory.getInstance().getDAO(DAOTypes.LESSON);

    @Override
    public List<LessonDTO> getAllLessons() throws SQLException {
        List<Lesson> lessons = lessonDAO.getAll();
        List<LessonDTO> lessonDTOS = new ArrayList<>();

        for (Lesson lesson : lessons) {
            LessonDTO lessonDTO = new LessonDTO();

            Optional<Student> student = studentDAO.findById(lesson.getStudent().getStudent_id());
            Optional<Instructor> instructor = instructorDAO.findById(lesson.getInstructor().getInstructor_id());
            Optional<Course> course = courseDAO.findById(lesson.getCourse().getCourse_id());

            lessonDTO.setLesson_id(lesson.getLesson_id());
            lessonDTO.setLesson_name(lesson.getLesson_name());
            lessonDTO.setStatus(lesson.getStatus());
            lessonDTO.setTime(lesson.getTime());
            lessonDTO.setDate(lesson.getDate());

            lessonDTO.setStudent_id(student.get().getStudent_id());
            lessonDTO.setInstructor_id(instructor.get().getInstructor_id());
            lessonDTO.setCourse_id(course.get().getCourse_id());

            lessonDTOS.add(lessonDTO);
        }

        return lessonDTOS;
    }

    @Override
    public boolean saveLesson(LessonDTO dto) throws DuplicateException, SQLException {
        Optional<Student> student = studentDAO.findById(dto.getStudent_id());
        Optional<Instructor> instructor = instructorDAO.findById(dto.getInstructor_id());
        Optional<Course> course = courseDAO.findById(dto.getCourse_id());

        Lesson lesson = LessonEntityConverter.getLesson(dto);
        lesson.setStudent(student.get());
        lesson.setInstructor(instructor.get());
        lesson.setCourse(course.get());
        return lessonDAO.save(lesson);
    }

    @Override
    public boolean updateLesson(LessonDTO dto) throws SQLException {
        Optional<Student> student = studentDAO.findById(dto.getStudent_id());
        Optional<Instructor> instructor = instructorDAO.findById(dto.getInstructor_id());
        Optional<Course> course = courseDAO.findById(dto.getCourse_id());

        Lesson lesson = LessonEntityConverter.getLesson(dto);
        lesson.setStudent(student.get());
        lesson.setInstructor(instructor.get());
        lesson.setCourse(course.get());
        return lessonDAO.update(lesson);
    }

    @Override
    public boolean deleteLesson(String id) throws InUseException, SQLException {
        return lessonDAO.delete(id);
    }

    @Override
    public String getNextId() {
        try (Session session = FactoryConfiguration.getInstance().getSession()) {
            String lastId = session.createQuery(
                            "SELECT l.lesson_id FROM Lesson l ORDER BY l.lesson_id DESC", String.class)
                    .setMaxResults(1)
                    .uniqueResult();

            if (lastId != null) {
                int num = Integer.parseInt(lastId.substring(1)); // remove 'L' prefix
                num++;
                return String.format("L%03d", num);
            } else {
                return "L001";
            }
        }
    }

}
