module com.duoc.medicentro {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires java.sql;

    opens com.duoc.medicentro to javafx.fxml;
    exports com.duoc.medicentro;
    exports com.duoc.medicentro.Controller;
    opens com.duoc.medicentro.Controller to javafx.fxml;
}