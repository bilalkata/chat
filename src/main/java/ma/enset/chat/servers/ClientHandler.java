package ma.enset.chat.servers;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private String username = null;

    public ClientHandler(Socket socket) { this.socket = socket; }

    @Override
    public void run() {
        try {
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

            out.println("SYS Bienvenue. Envoyez: JOIN <username>");

            String line;
            while ((line = in.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\s+", 3);
                String cmd = parts[0].toUpperCase();

                switch (cmd) {
                    case "JOIN": handleJoin(parts); break;
                    case "MSG":  handleMsg(parts); break;
                    case "PRIV": handlePriv(parts); break;
                    case "USERS": out.println("USERS " + ChatServer.usersCSV()); break;
                    case "LEAVE": close(); return;
                    default: out.println("SYS Commande inconnue");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            close();
        }
    }

    private void handleJoin(String[] parts) {
        if (parts.length < 2) { out.println("SYS Usage: JOIN <username>"); return; }
        String wanted = parts[1];
        if (wanted.contains(",") || wanted.contains(" ")) { out.println("SYS Nom invalide"); return; }
        if (ChatServer.clients.putIfAbsent(wanted, this) != null) {
            out.println("SYS Nom déjà pris");
            return;
        }
        this.username = wanted;
        out.println("SYS Connecté comme " + username);
        out.println("USERS " + ChatServer.usersCSV());
        ChatServer.broadcast("SYS " + username + " a rejoint le salon");
    }

    private void handleMsg(String[] parts) {
        if (!isJoined()) return;
        if (parts.length < 2) { out.println("SYS Usage: MSG <texte>"); return; }
        String text = lineTail(parts, 1);
        ChatServer.broadcast("FROM " + username + " " + text);
    }

    private void handlePriv(String[] parts) {
        if (!isJoined()) return;
        if (parts.length < 3) { out.println("SYS Usage: PRIV <cible> <texte>"); return; }
        String target = parts[1];
        String text = parts[2];
        ChatServer.sendTo(target, "WHISPER " + username + " " + text);
        out.println("WHISPER " + username + "→" + target + " " + text);
    }

    private boolean isJoined() {
        if (username == null) { out.println("SYS Vous devez JOIN d'abord"); return false; }
        return true;
    }

    private String lineTail(String[] parts, int start) {
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < parts.length; i++) {
            if (i > start) sb.append(' ');
            sb.append(parts[i]);
        }
        return sb.toString();
    }

    public synchronized void send(String line) { if (out != null) out.println(line); }

    private void close() {
        try { if (username != null) {
            ChatServer.clients.remove(username);
            ChatServer.broadcast("SYS " + username + " a quitté");
        }} catch (Exception ignored) {}
        try { if (in != null) in.close(); } catch (Exception ignored) {}
        try { if (out != null) out.close(); } catch (Exception ignored) {}
        try { if (socket != null && !socket.isClosed()) socket.close(); } catch (Exception ignored) {}
    }
}
