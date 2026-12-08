module org.example.testvisualcoworkingnodoone {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens org.example.testvisualcoworkingnodoone to javafx.fxml;
    opens org.example.testvisualcoworkingnodoone.main_controller to javafx.fxml;

    exports org.example.testvisualcoworkingnodoone;
}