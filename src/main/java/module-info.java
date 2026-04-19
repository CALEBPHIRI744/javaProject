module com.supermarket {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.supermarket to javafx.fxml;
    opens com.supermarket.controller to javafx.fxml;

    exports com.supermarket;
    opens com.supermarket.model to javafx.fxml;
    opens com.supermarket.service to javafx.fxml;
    opens com.supermarket.threads to javafx.fxml;
    opens com.supermarket.exception to javafx.fxml;
    opens com.supermarket.util to javafx.fxml;
}