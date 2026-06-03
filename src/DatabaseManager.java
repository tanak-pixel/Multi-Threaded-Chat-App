import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:chat_history.db";
    private static boolean databaseAvailable = false;

    public static void initializeDatabase() {
        try {
            try (Connection conn = DriverManager.getConnection(URL);
                 Statement stmt = conn.createStatement()) {
                String createTableSQL = "CREATE TABLE IF NOT EXISTS ChatLogs (" +
                        "Id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "Sender TEXT NOT NULL, " +
                        "Message TEXT NOT NULL, " +
                        "Timestamp DATETIME DEFAULT CURRENT_TIMESTAMP" +
                        ");";
                stmt.execute(createTableSQL);
                databaseAvailable = true;
                System.out.println("✓ SQLite database initialized successfully.");
            } catch (SQLException e) {
                System.out.println("⚠ Database initialization failed: " + e.getMessage());
                databaseAvailable = false;
            }
        } catch (Exception e) {
            System.out.println("⚠ Unexpected error initializing database: " + e.getMessage());
            databaseAvailable = false;
        }
    }

    public static void logMessage(String sender, String message) {
        if (!databaseAvailable) return;
        
        String insertSQL = "INSERT INTO ChatLogs(Sender, Message) VALUES(?, ?)";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
            pstmt.setString(1, sender);
            pstmt.setString(2, message);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Warning: Failed to log message: " + e.getMessage());
            databaseAvailable = false;
        }
    }

    public static List<String> getChatHistory(int limit) {
        List<String> history = new ArrayList<>();
        if (!databaseAvailable) {
            history.add("Database is unavailable. No history available.");
            return history;
        }
        
        String querySQL = "SELECT Sender, Message, Timestamp FROM ChatLogs ORDER BY Id DESC LIMIT ?";
        
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(querySQL)) {
            pstmt.setInt(1, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String log = "[" + rs.getString("Timestamp") + "] " + 
                                 rs.getString("Sender") + ": " + rs.getString("Message");
                    history.add(0, log);
                }
            }
        } catch (SQLException e) {
            System.out.println("Warning: Failed to retrieve history: " + e.getMessage());
            history.add("Error retrieving chat history: " + e.getMessage());
            databaseAvailable = false;
        }
        return history;
    }
}