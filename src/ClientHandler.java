import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

public class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String clientUsername;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    public String getUsername() {
        return this.clientUsername;
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            clientUsername = in.readLine();
            System.out.println("[" + clientUsername + "] has entered the chat lobby.");
            ChatServer.broadcastMessage("System Notification: " + clientUsername + " joined the server!", this);

            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                if (inputLine.equalsIgnoreCase("/quit")) {
                    break;
                }
                
                // --- SENIOR LEVEL ADDITION: COMMAND PARSING ---
                if (inputLine.startsWith("/msg ")) {
                    handlePrivateMessage(inputLine);
                } else if (inputLine.equalsIgnoreCase("/history")) {
                    handleHistoryRequest();
                } else {
                    // Standard message: Log to SQLite database and broadcast
                    System.out.println("[" + clientUsername + "]: " + inputLine);
                    DatabaseManager.logMessage(clientUsername, inputLine);
                    ChatServer.broadcastMessage(clientUsername + ": " + inputLine, this);
                }
            }
        } catch (IOException e) {
            System.err.println("Error managing connection for client: " + e.getMessage());
        } finally {
            try {
                ChatServer.activeClients.remove(this);
                System.out.println(clientUsername + " disconnected safely.");
                ChatServer.broadcastMessage("System Notification: " + clientUsername + " has left the room.", this);
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void handlePrivateMessage(String rawMessage) {
        // Expected format: /msg username your message here
        String[] parts = rawMessage.split(" ", 3);
        if (parts.length < 3) {
            sendMessage("System Error: Invalid format. Use /msg <username> <message>");
            return;
        }

        String targetUser = parts[1];
        String privateMsg = parts[2];
        boolean found = false;

        synchronized (ChatServer.activeClients) {
            for (ClientHandler client : ChatServer.activeClients) {
                if (client.getUsername().equalsIgnoreCase(targetUser)) {
                    client.sendMessage("[PM from " + clientUsername + "]: " + privateMsg);
                    this.sendMessage("[PM to " + targetUser + "]: " + privateMsg);
                    found = true;
                    break;
                }
            }
        }

        if (!found) {
            sendMessage("System Error: User '" + targetUser + "' is not online.");
        }
    }

    private void handleHistoryRequest() {
        sendMessage("--- Fetching Last 10 Public Messages From SQL Database ---");
        List<String> logs = DatabaseManager.getChatHistory(10);
        for (String log : logs) {
            sendMessage(log);
        }
        sendMessage("---------------------------------------------------------");
    }

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }
}