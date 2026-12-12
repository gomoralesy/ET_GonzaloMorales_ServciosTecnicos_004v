module cl.duoc.serviciostecnicos {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.serviciostecnicos to javafx.fxml;
    exports cl.duoc.serviciostecnicos;
}