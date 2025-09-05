package ma.enset.chat.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import ma.enset.chat.clients.ChatClient;

public class ChatController {
    @FXML private ListView<String> messagesView;
    @FXML private ListView<String> usersView;
    @FXML private TextField inputField;
    @FXML private Label statusLabel;
    @FXML private ToggleButton privToggle;

    private final ChatClient client = new ChatClient();

    public void connect(String host, int port, String user) throws Exception {
        client.connect(host, port, user, this);
        Platform.runLater(() -> {
            statusLabel.setText("Connecté à " + host + ":" + port);
            messagesView.getItems().add("[Système] Connecté comme " + user);
        });
    }

    @FXML
    public void initialize() {
        inputField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) sendMessage();
        });
        usersView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
    }

    @FXML
    private void sendMessage() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;
        String target = usersView.getSelectionModel().getSelectedItem();
        boolean priv = privToggle.isSelected() && target != null;

        if (priv) {
            client.sendPrivate(target, text);
            appendMessage(client.getUsername(), "(à " + target + ") " + text, true);
        } else {
            client.sendPublic(text);
        }
        inputField.clear();
    }

    @FXML
    private void refreshUsers() { client.requestUsers(); }

    public void appendSystem(String text) {
        Platform.runLater(() -> messagesView.getItems().add("[Système] " + text));
    }

    public void appendMessage(String from, String text, boolean priv) {
        Platform.runLater(() -> messagesView.getItems()
                .add((priv ? "[Privé] " : "") + from + " : " + text));
    }

    public void updateUsers(String[] users) {
        Platform.runLater(() -> {
            usersView.getItems().setAll(users);
            usersView.getItems().removeIf(u -> u.trim().isEmpty());
        });
    }

    public void onDisconnected() {
        appendSystem("Déconnecté du serveur");
    }

    @FXML
    private void closeApp() {
        client.close();
        ((Stage) messagesView.getScene().getWindow()).close();
    }
}
