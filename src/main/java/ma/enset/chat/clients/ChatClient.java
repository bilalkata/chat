package ma.enset.chat.clients;

import ma.enset.chat.controllers.ChatController;
import java.io.*;
import java.net.Socket;

public class ChatClient {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Thread readerThread;
    private ChatController chatController;
    private String username;

    public void connect(String host, int port, String username, ChatController chatController) throws IOException {
        this.chatController = chatController;
        this.username = username;
        socket = new Socket(host, port);
        in  = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
        out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

        out.println("JOIN " + username);

        readerThread = new Thread(this::readLoop, "reader");
        readerThread.setDaemon(true);
        readerThread.start();
    }

    private void readLoop() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                handleServerLine(line);
            }
        } catch (IOException ignored) {
        } finally {
            chatController.onDisconnected();
        }
    }

    private void handleServerLine(String line) {
        if (line.startsWith("SYS ")) {
            chatController.appendSystem(line.substring(4));
        } else if (line.startsWith("FROM ")) {
            String rest = line.substring(5);
            int sp = rest.indexOf(' ');
            if (sp > 0) {
                String from = rest.substring(0, sp);
                String msg = rest.substring(sp + 1);
                chatController.appendMessage(from, msg, false);
            }
        } else if (line.startsWith("WHISPER ")) {
            String rest = line.substring(8);
            int sp = rest.indexOf(' ');
            if (sp > 0) {
                String from = rest.substring(0, sp);
                String msg = rest.substring(sp + 1);
                chatController.appendMessage(from, msg, true);
            }
        } else if (line.startsWith("USERS ")) {
            String csv = line.substring(6);
            chatController.updateUsers(csv.split(","));
        } else {
            chatController.appendSystem(line);
        }
    }

    public void sendPublic(String text) { out.println("MSG " + text); }
    public void sendPrivate(String target, String text) { out.println("PRIV " + target + " " + text); }

    public void requestUsers() { out.println("USERS"); }

    public void close() {
        try { if (out != null) out.println("LEAVE"); } catch (Exception ignored) {}
        try { if (socket != null) socket.close(); } catch (Exception ignored) {}
    }

    public String getUsername() { return username; }
}
