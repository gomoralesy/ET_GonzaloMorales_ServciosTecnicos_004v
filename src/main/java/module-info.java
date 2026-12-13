module cl.duoc.serviciostecnicos {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.oracle.database.jdbc;
    requires jdk.jdi;
    requires java.desktop;

    opens cl.duoc.serviciostecnicos to javafx.fxml;
    exports cl.duoc.serviciostecnicos;
    exports cl.duoc.serviciostecnicos.controller;
    opens cl.duoc.serviciostecnicos.controller to javafx.fxml;
}