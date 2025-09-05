module ma.enset.chat {
    requires javafx.controls;
    requires javafx.fxml;


    opens ma.enset.chat to javafx.fxml;
    exports ma.enset.chat;
    exports ma.enset.chat.controllers;

    opens ma.enset.chat.controllers to javafx.fxml;
}