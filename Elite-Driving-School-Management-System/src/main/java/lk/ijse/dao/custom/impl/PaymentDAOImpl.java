package lk.ijse.dao.custom.impl;

import lk.ijse.config.FactoryConfiguration;
import lk.ijse.dao.custom.PaymentDAO;
import lk.ijse.entity.Enroll;
import lk.ijse.entity.Payment;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class PaymentDAOImpl implements PaymentDAO {

    @Override
    public boolean save(Payment payment) throws SQLException {
        Transaction tx = null;
        try (Session session = FactoryConfiguration.getInstance().getSession()) {
            tx = session.beginTransaction();
            session.persist(payment);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(Payment payment) throws SQLException {
        Transaction tx = null;
        try (Session session = FactoryConfiguration.getInstance().getSession()) {
            tx = session.beginTransaction();
            session.merge(payment);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(String paymentId) {
        Transaction tx = null;
        try (Session session = FactoryConfiguration.getInstance().getSession()) {
            tx = session.beginTransaction();

            // Load the Payment entity using session
            Payment payment = session.get(Payment.class, paymentId);

            if (payment != null) {
                // Remove Payment from Enroll's payments list if linked
                Enroll enroll = payment.getEnroll();
                if (enroll != null) {
                    enroll.getPayments().remove(payment);
                }

                // Delete the Payment entity
                session.delete(payment);

                // Commit transaction
                tx.commit();
                return true;
            }

            return false; // Payment not found

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }



    @Override
    public List<Payment> getAll() throws SQLException {
        // Open session and transaction
        try (Session session = FactoryConfiguration.getInstance().getSession()) {
            Transaction tx = session.beginTransaction();

            // Fetch Payment with associated Enroll, Student, Course to avoid lazy loading issues
            List<Payment> payments = session.createQuery(
                    "SELECT p FROM Payment p " +
                            "JOIN FETCH p.enroll e " +
                            "JOIN FETCH e.student " +
                            "JOIN FETCH e.course", Payment.class
            ).list();

            tx.commit();
            return payments;
        } catch (Exception e) {
            throw new SQLException("Failed to load payments: " + e.getMessage(), e);
        }
    }


    @Override
    public Optional<Payment> findById(String id) throws SQLException {
        try (Session session = FactoryConfiguration.getInstance().getSession()) {
            // Begin transaction (optional but good practice)
            Transaction tx = session.beginTransaction();

            // Use JOIN FETCH to load all associations eagerly
            Payment payment = session.createQuery(
                            "SELECT p FROM Payment p " +
                                    "JOIN FETCH p.enroll e " +
                                    "JOIN FETCH e.student " +
                                    "JOIN FETCH e.course " +
                                    "WHERE p.payment_id = :id", Payment.class)
                    .setParameter("id", id)
                    .uniqueResult();

            tx.commit();

            return Optional.ofNullable(payment);
        } catch (Exception e) {
            e.printStackTrace();
            throw new SQLException("Failed to fetch Payment with id: " + id, e);
        }
    }

    @Override
    public Optional<Payment> findByEnrollId(String enrollId) throws SQLException {
        try (Session session = FactoryConfiguration.getInstance().getSession()) {
            Query<Payment> query = session.createQuery(
                    "FROM Payment p WHERE p.enroll.id = :eid", Payment.class
            );
            query.setParameter("eid", enrollId);
            Payment payment = query.uniqueResult();
            return Optional.ofNullable(payment);
        }
    }

    @Override
    public List<Payment> findAll() throws SQLException {
        return getAll();
    }

    @Override
    public Payment findPaymentWithEnroll(String enrollId) throws SQLException {
        try (Session session = FactoryConfiguration.getInstance().getSession()) {
            String hql = "SELECT p FROM Payment p " +
                    "JOIN FETCH p.enroll e " +
                    "JOIN FETCH p.student s " +
                    "JOIN FETCH p.course c " +
                    "WHERE e.id = :eid";
            Query<Payment> query = session.createQuery(hql, Payment.class);
            query.setParameter("eid", enrollId);
            return query.uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Payment find(String paymentId) throws SQLException {
        try (Session session = FactoryConfiguration.getInstance().getSession()) {
            return session.get(Payment.class, paymentId);
        }
    }

    @Override
    public List<String> getAllIds() throws SQLException {
        try (Session session = FactoryConfiguration.getInstance().getSession()) {
            return session.createQuery("SELECT p.payment_id FROM Payment p", String.class).list();
        }
    }

    @Override
    public List<Payment> findAllByEnrollId(String enrollId) {
        try (Session session = FactoryConfiguration.getInstance().getSession()) {
            Query<Payment> query = session.createQuery(
                    "FROM Payment p WHERE p.enroll.id = :eid", Payment.class
            );
            query.setParameter("eid", enrollId);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }


    @Override
    public String getNextId() throws SQLException {
        try {
            String lastId = getLastId();
            if (lastId != null) {
                int number = Integer.parseInt(lastId.substring(1)) + 1;
                return String.format("P%03d", number);
            } else {
                return "P001";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "P001";
        }
    }

    public String getLastId() throws SQLException {
        try (Session session = FactoryConfiguration.getInstance().getSession()) {
            Query<String> query = session.createQuery(
                    "SELECT p.payment_id FROM Payment p ORDER BY p.payment_id DESC", String.class
            );
            query.setMaxResults(1);
            List<String> list = query.list();
            return list.isEmpty() ? null : list.get(0);
        }
    }
}
