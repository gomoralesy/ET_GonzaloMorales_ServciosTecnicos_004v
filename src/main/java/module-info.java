module cl.duoc.serviciostecnicos {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.oracle.database.jdbc;
    requires jdk.jdi;

    opens cl.duoc.serviciostecnicos to javafx.fxml;
    exports cl.duoc.serviciostecnicos;
}