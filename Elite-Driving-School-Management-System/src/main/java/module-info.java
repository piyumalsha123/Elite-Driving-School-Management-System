module lk.ijse {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;
    requires net.sf.jasperreports.core;
    requires java.mail;

    requires org.hibernate.orm.core;
    requires jakarta.persistence;
    requires java.naming;

    opens lk.ijse.config to jakarta.persistence;
    opens lk.ijse.entity to org.hibernate.orm.core;

    opens lk.ijse.controller to javafx.fxml;
opens lk.ijse.dto.tm to javafx.base;

    exports lk.ijse;
}