import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {
    private static final String SERVER_ADDRESS = "127.0.0.1"; // Localhost loopback IP
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {
        try {
            Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            System.out.println("Connected to the SFA Chat Server successfully!");

            BufferedReader consoleInput = new BufferedReader(new InputStreamReader(System.in));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            System.out.print("Enter your preferred chat username: ");
            String username = consoleInput.readLine();
            out.println(username); // Register username with server instantly

            // Start an asynchronous background thread tasked entirely with catching incoming texts
            Thread responseListener = new Thread(new Runnable() {
                @Override
                public void run() {
                    try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                        String serverResponse;
                        while ((serverResponse = in.readLine()) != null) {
                            System.out.println("\n" + serverResponse);
                            System.out.print("> "); // Keep a clean prompt indicator
                        }
                    } catch (IOException e) {
                        System.out.println("Disengaged from server connection.");
                    }
                }
            });
            responseListener.start();

            // The main thread controls scanning user terminal input to push up to the server
            String userInput;
            System.out.println("Type your messages below. Send '/quit' to close connection.");
            System.out.print("> ");
            while ((userInput = consoleInput.readLine()) != null) {
                out.println(userInput);
                if (userInput.equalsIgnoreCase("/quit")) {
                    break;
                }
                System.out.print("> ");
            }

            socket.close();
            System.exit(0);

        } catch (IOException e) {
            System.err.println("Unable to trace connection path to server: " + e.getMessage());
        }
    }
}