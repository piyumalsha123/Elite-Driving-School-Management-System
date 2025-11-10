package lk.ijse.dao.custom.impl;

import lk.ijse.config.FactoryConfiguration;
import lk.ijse.dao.custom.CourseDAO;
import lk.ijse.entity.Course;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class CourseDAOImpl implements CourseDAO {

    private final FactoryConfiguration factoryConfiguration = FactoryConfiguration.getInstance();

    @Override
    public List<Course> getAll() throws SQLException {
        try (Session session = factoryConfiguration.getSession()) {
            Query<Course> query = session.createQuery("FROM Course", Course.class);
            return query.list();
        }
    }

    @Override
    public String getLastId() throws SQLException {
        try (Session session = factoryConfiguration.getSession()) {
            Query<String> query = session.createQuery(
                    "SELECT c.course_id FROM Course c ORDER BY c.course_id DESC",
                    String.class
            ).setMaxResults(1);
            List<String> list = query.list();
            return list.isEmpty() ? null : list.get(0);
        }
    }

    @Override
    public boolean save(Course course) throws SQLException {
        Transaction transaction = null;
        try (Session session = factoryConfiguration.getSession()) {
            transaction = session.beginTransaction();
            session.persist(course);
            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(Course course) throws SQLException {
        Transaction transaction = null;
        try (Session session = factoryConfiguration.getSession()) {
            transaction = session.beginTransaction();

            // Load existing course from DB
            Course existingCourse = session.get(Course.class, course.getCourse_id());
            if (existingCourse == null) return false;

            // Update simple fields
            existingCourse.setCourse_name(course.getCourse_name());
            existingCourse.setDuration(course.getDuration());
            existingCourse.setFee(course.getFee());

            // Update enrollments safely (optional, if DTO contains them)
            if (course.getEnrollments() != null) {
                // Clear old collection
                existingCourse.getEnrollments().clear();

                // Add new enrollments
                for (var e : course.getEnrollments()) {
                    e.setCourse(existingCourse); // maintain bidirectional
                    existingCourse.getEnrollments().add(e);
                }
            }

            // Hibernate will detect changes automatically
            session.update(existingCourse);

            transaction.commit();
            return true;

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            return false;
        }
    }


    @Override
    public boolean delete(String id) throws SQLException {
        Transaction transaction = null;
        try (Session session = factoryConfiguration.getSession()) {
            transaction = session.beginTransaction();
            Course course = session.get(Course.class, id);
            if (course != null) {
                session.remove(course);
                transaction.commit();
                return true;
            }
            return false;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Optional<Course> findById(String id) throws SQLException {
        Session session = factoryConfiguration.getSession();
        Transaction transaction = session.beginTransaction();
        try {
            Course course = session.get(Course.class, id);
            return Optional.ofNullable(course);
        }catch(Exception e) {
            e.printStackTrace();
            transaction.rollback();
        }finally {
            session.close();
        }
        return Optional.empty();
    }


    @Override
    public List<String> getAllIds() throws SQLException {
        try (Session session = factoryConfiguration.getSession()) {
            Query<String> query = session.createQuery("SELECT c.course_id FROM Course c", String.class);
            return query.list();
        }
    }

    @Override
    public String getNextId() {
        Session session = factoryConfiguration.getSession();
        try {
            Query<String> query = session.createQuery("SELECT c.course_id FROM Course c ORDER BY c.course_id DESC",
                    String.class
            ).setMaxResults(1);
            List<String> ids = query.list();
            if (ids.isEmpty()) {
                return null;
            }
            return ids.get(0);
        }finally {
            session.close();
        }
    }
}
