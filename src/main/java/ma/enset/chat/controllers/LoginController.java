package ma.enset.chat.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LoginController {
    @FXML private TextField hostField;
    @FXML private TextField portField;
    @FXML private TextField userField;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        hostField.setText("127.0.0.1");
        portField.setText("5555");
        errorLabel.setText("");
    }

    @FXML
    private void connect() {
        String host = hostField.getText().trim();
        String user = userField.getText().trim();
        int port;
        try { port = Integer.parseInt(portField.getText().trim()); }
        catch (NumberFormatException e) { errorLabel.setText("Port invalide"); return; }
        if (user.isEmpty()) { errorLabel.setText("Nom requis"); return; }

        try {
            FXMLLoader fxml = new FXMLLoader(getClass().getResource("/ma/enset/chat/chat-view.fxml"));
            Scene chatScene = new Scene(fxml.load(), 800, 550);
            ChatController controller = fxml.getController();
            controller.connect(host, port, user);

            Stage stage = (Stage) hostField.getScene().getWindow();
            stage.setTitle("Chat – " + user);
            chatScene.getStylesheets().add(getClass().getResource("/ma/enset/chat/style.css").toExternalForm());
            stage.setScene(chatScene);
        } catch (Exception e) {
            errorLabel.setText("Connexion échouée : " + e.getMessage());
        }
    }
}
