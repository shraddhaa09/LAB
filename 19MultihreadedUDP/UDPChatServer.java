
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class UDPChatServer {

    static final int PORT = 5007;
    static final int BUFFER_SIZE = 1024;

    // Stores connected clients and their usernames.
    static Map<SocketAddress, String> clients = new HashMap<>();

    static DatagramSocket serverSocket;

    public static void main(String[] args) {

        System.out.println("UDP Chat Server Started");

        try {

            // Create UDP socket on port 5007.
            serverSocket = new DatagramSocket(PORT);

            System.out.println("Waiting for clients...");

            while (true) {

                byte[] buffer = new byte[BUFFER_SIZE];

                // Receive one UDP datagram.
                DatagramPacket packet =
                        new DatagramPacket(buffer, buffer.length);

                serverSocket.receive(packet);

                // Copy the message before receiving the next packet.
                String message = new String(
                        packet.getData(),
                        packet.getOffset(),
                        packet.getLength(),
                        StandardCharsets.UTF_8
                );

                SocketAddress clientAddress =
                        packet.getSocketAddress();

                // Process the received message in a separate thread.
                Thread thread = new Thread(() -> {
                    processMessage(message, clientAddress);
                });

                thread.start();
            }

        } catch (Exception e) {

            System.out.println("Server error: " + e.getMessage());

        } finally {

            if (serverSocket != null) {
                serverSocket.close();
            }
        }
    }

    // Processes registration, chat and exit requests.
    static synchronized void processMessage(
            String message, SocketAddress clientAddress) {

        try {

            if (message.startsWith("REGISTER|")) {

                String username = message.substring(9);

                // Validate username.
                if (!username.matches("[A-Za-z0-9_]{1,20}")) {
                    sendMessage("ERROR|Invalid username.", clientAddress);
                    return;
                }

                // Reject duplicate usernames.
                if (clients.containsValue(username)) {
                    sendMessage("ERROR|Username already taken.", clientAddress);
                    return;
                }

                // Register client.
                clients.put(clientAddress, username);

                System.out.println(username + " joined.");

                sendMessage("OK|Welcome " + username, clientAddress);

                broadcast(username + " joined the chat.", clientAddress);

            } else if (message.startsWith("MSG|")) {

                String username = clients.get(clientAddress);

                // Only registered clients can send messages.
                if (username == null) {
                    sendMessage("ERROR|Register first.", clientAddress);
                    return;
                }

                String chatMessage = message.substring(4).trim();

                // Ignore empty messages.
                if (chatMessage.isEmpty()) {
                    return;
                }

                System.out.println(username + ": " + chatMessage);

                // Forward message to other clients.
                broadcast(username + ": " + chatMessage, clientAddress);

            } else if (message.equals("EXIT")) {

                String username = clients.remove(clientAddress);

                if (username != null) {

                    System.out.println(username + " left.");

                    broadcast(username + " left the chat.", clientAddress);
                }
            }

        } catch (Exception e) {

            System.out.println("Processing error: " + e.getMessage());
        }
    }

    // Sends a UDP datagram to one client.
    static void sendMessage(String message, SocketAddress address)
            throws Exception {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet =
                new DatagramPacket(data, data.length, address);

        serverSocket.send(packet);
    }

    // Sends a message to all clients except the sender.
    static void broadcast(String message, SocketAddress sender) {

        for (SocketAddress address : clients.keySet()) {

            if (!address.equals(sender)) {

                try {

                    sendMessage(message, address);

                } catch (Exception e) {

                    System.out.println("Sending failed: " + address);
                }
            }
        }
    }
}

// TEST CASES:
// 1. Start server and check that it listens on port 5007.
// 2. Register two clients with different usernames.
// 3. Send a message from Client 1 and verify Client 2 receives it.
// 4. Register the same username twice. Second registration is rejected.
// 5. Enter a username containing spaces. It is rejected.
// 6. Send an empty message. It is ignored.
// 7. Send EXIT. The client is removed.
// 8. Send a message from an unregistered client. It is rejected.
// 9. Connect multiple clients and exchange messages.
