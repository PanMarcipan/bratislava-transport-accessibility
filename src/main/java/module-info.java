module com.example.ddvb {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.google.gson;
    requires org.slf4j;

    opens com.example.ddvb to javafx.fxml;
    exports com.example.ddvb;
}