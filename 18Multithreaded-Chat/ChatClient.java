
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {

    // Change this IP when connecting to another computer.
    static final String SERVER_IP = "127.0.0.1";

    static final int PORT = 5006;

    public static void main(String[] args) {

        try (
            Socket socket = new Socket(SERVER_IP, PORT);

            BufferedReader input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter output = new PrintWriter(
                    socket.getOutputStream(), true);

            Scanner scanner = new Scanner(System.in)
        ) {

            System.out.println("Connected to chat server.");

            // Ask the user for a username.
            System.out.print("Enter username: ");
            String username = scanner.nextLine().trim();

            // Send username to the server.
            output.println(username);

            // Read server's username acceptance or rejection.
            String response = input.readLine();

            if (response == null || !response.startsWith("OK:")) {
                System.out.println(response == null
                        ? "Server disconnected."
                        : response);
                return;
            }

            System.out.println(response);
            System.out.println("Type /exit to leave the chat.");

            // Separate thread continuously receives messages.
            Thread receiveThread = new Thread(() -> {

                try {

                    String message;

                    while ((message = input.readLine()) != null) {
                        System.out.println("\n" + message);
                        System.out.print("You: ");
                    }

                    System.out.println("\nDisconnected from server.");

                } catch (IOException e) {
                    System.out.println("\nConnection closed.");
                }
            });

            receiveThread.setDaemon(true);
            receiveThread.start();

            // Main thread continuously sends messages.
            while (scanner.hasNextLine()) {

                System.out.print("You: ");

                String message = scanner.nextLine();

                // Ignore empty messages.
                if (message.trim().isEmpty()) {
                    continue;
                }

                // Send the message to the server.
                output.println(message);

                // Exit the chat when /exit is entered.
                if (message.equalsIgnoreCase("/exit")) {
                    break;
                }
            }

        } catch (ConnectException e) {

            System.out.println("Cannot connect. Start the server first.");

        } catch (IOException e) {

            System.out.println("Client error: " + e.getMessage());
        }
    }
}

// TEST CASES:
// 1. Connect using a valid username.
// 2. Send messages to other connected clients.
// 3. Receive messages while typing another message.
// 4. Send an empty message. It should not be sent.
// 5. Send /exit to disconnect.
// 6. Try connecting when the server is stopped. A connection error should appear.
// 7. Try a username already in use. The server should reject it.
