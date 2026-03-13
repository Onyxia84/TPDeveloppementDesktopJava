module com.example {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.tp3 to javafx.fxml;
    exports com.example.tp3;
}
