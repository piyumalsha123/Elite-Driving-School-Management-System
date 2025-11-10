package lk.ijse.bo;

import lk.ijse.bo.custom.impl.*;

public class BOFactory {
    private static BOFactory boFactory;

    private BOFactory() {
    }

    public static BOFactory getInstance() {
        return boFactory == null ? (boFactory = new BOFactory()) : boFactory;
    }

    @SuppressWarnings("unchecked")
    public <Hello extends SuperBO> Hello getBO(BOTypes boType) {
        return switch (boType) {
            case COURSE -> (Hello) new CourseBOImpl();
            case LESSON -> (Hello) new LessonBOImpl();
            case STUDENT -> (Hello) new StudentBOImpl();
            case INSTRUCTOR -> (Hello) new InstructorBOImpl();
            case ENROLL -> (Hello) new EnrollBOImpl();
            case PAYMENT -> (Hello) new PaymentBOImpl();
            case USER -> (Hello) new UserBOImpl();

        };
    }
}