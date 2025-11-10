package lk.ijse.dao;

import lk.ijse.bo.custom.impl.*;
import lk.ijse.dao.custom.impl.*;

public class DAOFactory {
    private static DAOFactory daoFactory;

    private DAOFactory() {
    }

    public static DAOFactory getInstance() {
        return daoFactory == null ? (daoFactory = new DAOFactory()) : daoFactory;
    }

    @SuppressWarnings("unchecked")
    public static <T extends SuperDAO> T getDAO(DAOTypes daoType) {
        return switch (daoType) {
            case COURSE -> (T) new CourseDAOImpl();
            case LESSON -> (T) new LessonDAOImpl();
            case STUDENT -> (T) new StudentDAOImpl();
            case INSTRUCTOR -> (T) new InstructorDAOImpl();
            case ENROLL -> (T) new EnrollDAOImpl();
            case PAYMENT -> (T) new PaymentDAOImpl();
            case QUERY -> (T) new QueryDAOImpl();
        };
    }
}
