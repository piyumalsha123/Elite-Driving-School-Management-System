package lk.ijse.dao.custom.impl;

import lk.ijse.config.FactoryConfiguration;
import lk.ijse.dao.SQLUtil;
import lk.ijse.dao.custom.EnrollDAO;
import lk.ijse.entity.Course;
import lk.ijse.entity.Enroll;
import lk.ijse.entity.Lesson;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EnrollDAOImpl implements EnrollDAO {
    private final FactoryConfiguration factoryConfiguration = FactoryConfiguration.getInstance();

    @Override
    public List<Enroll> getAll() throws SQLException {
        Session session = factoryConfiguration.getSession();
        Transaction tx = session.beginTransaction();
        try {
            List<Enroll> list = session.createQuery("FROM Enroll", Enroll.class).list();
            tx.commit();
            return list;
        } catch (Exception e) {
            tx.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    @Override
    public String getLastId() throws SQLException {
        Session session = factoryConfiguration.getSession();
        try {
            Query<String> query = session.createQuery(
                    "SELECT id FROM Enroll enroll ORDER BY id DESC",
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
    public boolean save(Enroll enroll) throws SQLException {
        Session session = factoryConfiguration.getSession();
        Transaction transaction = session.beginTransaction();
        try {
            session.persist(enroll);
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
    public boolean update(Enroll enroll) throws SQLException {
        Session session = factoryConfiguration.getSession();
        Transaction tx = session.beginTransaction();
        try {
            session.merge(enroll);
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
            Enroll enroll = session.get(Enroll.class, id);
            if (enroll != null) {
                if (enroll.getStudent() != null) {
                    enroll.getStudent().getEnroll().remove(enroll); // ✅ correct collection
                    enroll.setStudent(null);
                }
                if (enroll.getCourse() != null) {
                    enroll.getCourse().getEnrollments().remove(enroll); // ✅ correct collection
                    enroll.setCourse(null);
                }

                session.remove(enroll);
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
    public List<String> getAllIds() {
        try (Session session = FactoryConfiguration.getInstance().getSession()) {
            // HQL query to select only enroll IDs
            List<String> ids = session.createQuery(
                            "SELECT e.id FROM Enroll e", String.class)
                    .list();
            return ids;
        }
    }

    @Override
    public Optional<Enroll> findById(String id) throws SQLException {
        Session session = factoryConfiguration.getSession();
        try {
            Enroll enroll = session.get(Enroll.class, id);
            return Optional.ofNullable(enroll);
        } finally {
            session.close();
        }
    }

    @Override
    public String getNextId() {
        Session session = factoryConfiguration.getSession();
        try {
            Query<String> query = session.createQuery("SELECT e.id FROM Enroll e ORDER BY e.id DESC",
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

    @Override
    public Optional<Enroll> findWithDetails(String enrollId) throws SQLException {
        Session session = factoryConfiguration.getSession();
        try {
            Query<Enroll> query = session.createQuery(
                    "SELECT e FROM Enroll e " +
                            "JOIN FETCH e.student s " +
                            "JOIN FETCH e.course c " +
                            "WHERE e.id = :enrollId",
                    Enroll.class
            );
            query.setParameter("enrollId", enrollId);

            Enroll enroll = query.uniqueResult();
            return Optional.ofNullable(enroll);
        } finally {
            session.close();
        }
    }
}
