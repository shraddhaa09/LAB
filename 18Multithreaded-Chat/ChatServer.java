
import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {

    static final int PORT = 5006;

    // Stores all connected clients.
    static Set<ClientHandler> clients = new HashSet<>();

    // Stores usernames to prevent duplicate names.
    static Set<String> usernames = new HashSet<>();

    public static void main(String[] args) {

        System.out.println("Chat server starting...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Server waiting on port " + PORT);

            while (true) {

                // Wait until a new client connects.
                Socket socket = serverSocket.accept();

                System.out.println("New client connected: "
                        + socket.getInetAddress());

                // Create a separate handler thread for this client.
                ClientHandler client = new ClientHandler(socket);

                Thread thread = new Thread(client);
                thread.start();
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    // Sends a message to every connected client.
    static void broadcast(String message) {

        synchronized (clients) {

            for (ClientHandler client : clients) {
                client.sendMessage(message);
            }
        }
    }

    // Handles one connected client.
    static class ClientHandler implements Runnable {

        Socket socket;
        BufferedReader input;
        PrintWriter output;
        String username;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {

            boolean registered = false;

            try {

                // Create input and output streams.
                input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                output = new PrintWriter(
                        socket.getOutputStream(), true);

                // First message from client must be its username.
                username = input.readLine();

                if (username == null
                        || !username.matches("[A-Za-z0-9_]{1,20}")) {

                    output.println("ERROR: Use 1-20 letters, numbers or underscores.");
                    return;
                }

                // Register the username only if it is not already used.
                synchronized (clients) {

                    if (usernames.contains(username)) {
                        output.println("ERROR: Username already taken.");
                        return;
                    }

                    usernames.add(username);
                    clients.add(this);
                    registered = true;
                }

                output.println("OK: Welcome to the chat, " + username);

                System.out.println(username + " joined the chat.");

                broadcast(username + " joined the chat.");

                String message;

                // Keep receiving messages until the client exits.
                while ((message = input.readLine()) != null) {

                    message = message.trim();

                    // Ignore empty messages.
                    if (message.isEmpty()) {
                        continue;
                    }

                    // Disconnect this client when it sends /exit.
                    if (message.equalsIgnoreCase("/exit")) {
                        break;
                    }

                    // Forward the message to all connected clients.
                    broadcast(username + ": " + message);
                }

            } catch (IOException e) {

                System.out.println("Connection lost: " + username);

            } finally {

                // Remove the client and username when disconnected.
                if (registered) {

                    synchronized (clients) {
                        clients.remove(this);
                        usernames.remove(username);
                    }

                    System.out.println(username + " left the chat.");

                    broadcast(username + " left the chat.");
                }

                try {
                    socket.close();
                } catch (IOException e) {
                    System.out.println("Could not close client socket.");
                }
            }
        }

        // Sends one message to this particular client.
        void sendMessage(String message) {

            if (output != null) {
                output.println(message);
            }
        }
    }
}

// TEST CASES:
// 1. Start the server. It should listen on port 5006.
// 2. Connect multiple clients using different usernames.
// 3. Send a message from Client 1. All connected clients should receive it.
// 4. Connect two clients using the same username. The second should be rejected.
// 5. Send an empty message. It should be ignored.
// 6. Send /exit. That client should disconnect.
// 7. Close a client window unexpectedly. Other clients should continue chatting.
// 8. Try an invalid username containing spaces or special characters. It should be rejected.
