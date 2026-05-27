module com.esportarena {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.esportarena to javafx.fxml;
    opens com.esportarena.controller to javafx.fxml;
    opens com.esportarena.model to javafx.base;

    exports com.esportarena;
    exports com.esportarena.model;
    exports com.esportarena.controller;
    exports com.esportarena.util;
}