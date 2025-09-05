package ma.enset.chat.servers;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {
    private final int port;
    static final ConcurrentHashMap<String, ClientHandler> clients = new ConcurrentHashMap<>();

    public ChatServer(int port) { this.port = port; }

    public void start() throws IOException {
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("[SERVER] Démarré sur le port " + port);
            while (true) {
                Socket socket = server.accept();
                ClientHandler handler = new ClientHandler(socket);
                new Thread(handler, "client-" + socket.getPort()).start();
            }
        }
    }

    public static void broadcast(String line) {
        clients.values().forEach(ch -> ch.send(line));
    }

    public static void sendTo(String user, String line) {
        ClientHandler ch = clients.get(user);
        if (ch != null) ch.send(line);
    }

    public static String usersCSV() {
        return String.join(",", clients.keySet());
    }

    public static void main(String[] args) throws IOException {
        int port = (args.length > 0) ? Integer.parseInt(args[0]) : 5555;
        new ChatServer(port).start();
    }
}
