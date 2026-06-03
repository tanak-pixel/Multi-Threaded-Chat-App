import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class ChatServer {
    private static final int PORT = 5000;
    public static Set<ClientHandler> activeClients = Collections.synchronizedSet(new HashSet<>());

    public static void main(String[] args) {
        System.out.println("SFA Lumberjack Chat Server starting on port " + PORT + "...");
        
        // Initialize the SQLite backend
        DatabaseManager.initializeDatabase();
        System.out.println("Database persistence initialized.");
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("New user connection established from: " + socket.getRemoteSocketAddress());
                
                ClientHandler clientThread = new ClientHandler(socket);
                activeClients.add(clientThread);
                new Thread(clientThread).start();
            }
        } catch (IOException e) {
            System.err.println("Server exception encountered: " + e.getMessage());
        }
    }

    public static void broadcastMessage(String message, ClientHandler sender) {
        synchronized (activeClients) {
            for (ClientHandler client : activeClients) {
                if (client != sender) {
                    client.sendMessage(message);
                }
            }
        }
    }
}