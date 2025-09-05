module booksFx {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.annotation;
    requires com.fasterxml.jackson.datatype.jsr310;
    requires java.net.http;
    requires java.desktop;

    opens bony.booksfx to javafx.fxml;
    opens bony.booksfx.controller to javafx.fxml;
    opens bony.booksfx.dto to com.fasterxml.jackson.databind, javafx.base;

    exports bony.booksfx;
    exports bony.booksfx.controller;
}