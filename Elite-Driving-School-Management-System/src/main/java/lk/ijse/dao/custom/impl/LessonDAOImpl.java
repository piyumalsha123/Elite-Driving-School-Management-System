package lk.ijse.dao.custom.impl;

import lk.ijse.config.FactoryConfiguration;
import lk.ijse.dao.DAOFactory;
import lk.ijse.dao.DAOTypes;
import lk.ijse.dao.SQLUtil;
import lk.ijse.dao.custom.CourseDAO;
import lk.ijse.dao.custom.InstructorDAO;
import lk.ijse.dao.custom.LessonDAO;
import lk.ijse.dao.custom.StudentDAO;
import lk.ijse.dto.LessonDTO;
import lk.ijse.entity.Lesson;
import lk.ijse.entity.Student;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LessonDAOImpl implements LessonDAO {
    private final FactoryConfiguration factoryConfiguration =
            FactoryConfiguration.getInstance();


    @Override
    public String getLastId() throws SQLException {
        Session session = factoryConfiguration.getSession();
        try {
            Query<String> query = session.createQuery(
                    "SELECT lesson_id FROM Lesson lesson ORDER BY lesson_id DESC",
                    String.class
            ).setMaxResults(1);
            List<String> list = query.list();
            if (list.isEmpty()) {
                return null;
            }
            return list.get(0);
        } finally {
            session.close();
        }
    }

    @Override
    public boolean save(Lesson lesson) throws SQLException {
        Session session = factoryConfiguration.getSession();
        Transaction transaction = session.beginTransaction();
        try {
            session.persist(lesson);
            transaction.commit();
            return true;
        } catch (Exception e) {
            transaction.rollback();
            return false;
        } finally {
            session.close();
        }
    }

    @Override
    public boolean update(Lesson lesson) throws SQLException {
        Session session = factoryConfiguration.getSession();
        Transaction tx = session.beginTransaction();
        try {
            session.merge(lesson);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        } finally {
            session.close();
        }
    }

    @Override
    public boolean delete(String id) throws SQLException {
        Session session = factoryConfiguration.getSession();
        Transaction tx = session.beginTransaction();

        try {
            Lesson lesson = session.get(Lesson.class, id);
            if (lesson != null) {

                if (lesson.getStudent() != null) {
                    lesson.getStudent().getLessons().remove(lesson);
                    lesson.setStudent(null);
                }
                if (lesson.getInstructor() != null) {
                    lesson.getInstructor().getLessons().remove(lesson);
                    lesson.setInstructor(null);
                }
                if (lesson.getCourse() != null) {
                    lesson.getCourse().getLessons().remove(lesson);
                    lesson.setCourse(null);
                }

                // Now safe to remove
                session.remove(lesson);
                tx.commit();
                return true;
            }
            return false;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        } finally {
            session.close();
        }

    }

    @Override
    public List<String> getAllIds() throws SQLException {
        try (Session session = factoryConfiguration.getSession()) {
            return session.createQuery(
                    "SELECT l.lesson_id FROM Lesson l", String.class
            ).list();
        } catch (Exception e) {
            throw new SQLException("Failed to get all lesson IDs", e);
        }
    }


    @Override
    public Optional<Lesson> findById(String id) throws SQLException {
        Session session = factoryConfiguration.getSession();
        try {
            Lesson lesson = session.get(Lesson.class, id);
            return Optional.ofNullable(lesson);
        } finally {
            session.close();
        }
    }

    @Override
    public List<Lesson> getAll() {
        Session session = factoryConfiguration.getSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();   // ✅ start transaction

            Query<Lesson> query = session.createQuery("from Lesson", Lesson.class);
            List<Lesson> lessonList = query.list();

            tx.commit();
            return lessonList;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    @Override
    public String getNextId() throws SQLException {
        char tableChar = 'L';
        try (Session session = factoryConfiguration.getSession()) {
            String lastId = session.createQuery(
                            "SELECT l.lesson_id FROM Lesson l ORDER BY l.lesson_id DESC", String.class
                    ).setMaxResults(1)
                    .uniqueResult();

            if (lastId != null) {
                int lastNumber = Integer.parseInt(lastId.substring(1));
                int nextNumber = lastNumber + 1;
                return String.format(tableChar + "%03d", nextNumber);
            } else {
                return tableChar + "001";
            }
        } catch (Exception e) {
            throw new SQLException("Failed to generate next lesson ID", e);
        }
    }


    @Override
    public Lesson find(String selectedLessonId) throws SQLException {
        Session session = null;
        try {
            session = FactoryConfiguration.getInstance().getSession();
            return session.get(Lesson.class, selectedLessonId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new SQLException("Failed to find lesson with ID: " + selectedLessonId, e);
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }
}
