
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class UDPChatClient {

    // Change this IP for another computer.
    static final String SERVER_IP = "127.0.0.1";

    static final int SERVER_PORT = 5007;
    static final int BUFFER_SIZE = 1024;

    public static void main(String[] args) {

        try (
            DatagramSocket clientSocket = new DatagramSocket();
            Scanner scanner = new Scanner(System.in)
        ) {

            InetAddress serverAddress =
                    InetAddress.getByName(SERVER_IP);

            System.out.println("UDP Chat Client Started");

            // Read username.
            System.out.print("Enter username: ");
            String username = scanner.nextLine().trim();

            // Validate username.
            if (!username.matches("[A-Za-z0-9_]{1,20}")) {

                System.out.println("Invalid username.");
                return;
            }

            // Send registration request.
            sendMessage(clientSocket, serverAddress,
                    "REGISTER|" + username);

            // Wait up to five seconds for registration response.
            clientSocket.setSoTimeout(5000);

            byte[] buffer = new byte[BUFFER_SIZE];

            DatagramPacket responsePacket =
                    new DatagramPacket(buffer, buffer.length);

            clientSocket.receive(responsePacket);

            String response = new String(
                    responsePacket.getData(),
                    responsePacket.getOffset(),
                    responsePacket.getLength(),
                    StandardCharsets.UTF_8
            );

            // Stop if registration failed.
            if (!response.startsWith("OK|")) {

                System.out.println(response);
                return;
            }

            System.out.println(response.substring(3));
            System.out.println("Type /exit to leave.");

            // Remove timeout for continuous receiving.
            clientSocket.setSoTimeout(0);

            // Receiver thread.
            Thread receiveThread = new Thread(() -> {

                try {

                    while (!clientSocket.isClosed()) {

                        byte[] receiveBuffer =
                                new byte[BUFFER_SIZE];

                        DatagramPacket receivePacket =
                                new DatagramPacket(
                                        receiveBuffer,
                                        receiveBuffer.length
                                );

                        clientSocket.receive(receivePacket);

                        String receivedMessage = new String(
                                receivePacket.getData(),
                                receivePacket.getOffset(),
                                receivePacket.getLength(),
                                StandardCharsets.UTF_8
                        );

                        System.out.println("\n" + receivedMessage);
                    }

                } catch (SocketException e) {

                    // Socket closed when user exits.

                } catch (Exception e) {

                    System.out.println("Receive error: "
                            + e.getMessage());
                }
            });

            receiveThread.setDaemon(true);
            receiveThread.start();

            // Main thread sends messages.
            while (true) {

                System.out.print("You: ");

                String message = scanner.nextLine().trim();

                // Ignore empty messages.
                if (message.isEmpty()) {
                    continue;
                }

                // Exit request.
                if (message.equalsIgnoreCase("/exit")) {

                    sendMessage(clientSocket, serverAddress, "EXIT");
                    break;
                }

                String outgoingMessage = "MSG|" + message;

                // Limit message size.
                if (outgoingMessage.getBytes(
                        StandardCharsets.UTF_8).length > 900) {

                    System.out.println("Message is too long.");
                    continue;
                }

                // Send chat message.
                sendMessage(clientSocket, serverAddress,
                        outgoingMessage);
            }

        } catch (SocketTimeoutException e) {

            System.out.println("Server did not respond.");

        } catch (Exception e) {

            System.out.println("Client error: " + e.getMessage());
        }
    }

    // Converts text into bytes and sends a UDP packet.
    static void sendMessage(
            DatagramSocket socket,
            InetAddress address,
            String message) throws Exception {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet = new DatagramPacket(
                data,
                data.length,
                address,
                SERVER_PORT
        );

        socket.send(packet);
    }
}

// TEST CASES:
// 1. Connect when server is running.
// 2. Register with a valid username.
// 3. Send messages and verify other clients receive them.
// 4. Enter an invalid username.
// 5. Try registering an existing username.
// 6. Send an empty message.
// 7. Enter /exit to leave.
// 8. Stop server and try connecting. A timeout should appear.
// 9. Send a message longer than 900 bytes. It should be rejected.
