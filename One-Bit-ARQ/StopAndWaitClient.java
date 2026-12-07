
import java.net.DatagramSocket;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class StopAndWaitClient {

    static final int PORT = 5000;
    static final int TIMEOUT = 2000;
    static final int MAX_ATTEMPTS = 5;

    // Send a message to the server
    static void sendMessage(DatagramSocket socket,
                            String message,
                            InetAddress serverIP) throws Exception {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet = new DatagramPacket(
                data, data.length, serverIP, PORT);

        socket.send(packet);
    }

    // Receive a message from the server
    static String receiveMessage(DatagramSocket socket) throws Exception {

        byte[] data = new byte[2048];

        DatagramPacket packet = new DatagramPacket(data, data.length);

        socket.receive(packet);

        return new String(packet.getData(), 0,
                packet.getLength(), StandardCharsets.UTF_8);
    }

    // Wait until the server is ready
    static boolean connectToServer(DatagramSocket socket,
                                   InetAddress serverIP,
                                   int totalFrames) throws Exception {

        for (int i = 1; i <= MAX_ATTEMPTS; i++) {

            sendMessage(socket, "START|" + totalFrames, serverIP);

            System.out.println("Sending connection request...");

            try {
                String response = receiveMessage(socket);

                if (response.equals("READY")) {
                    System.out.println("Server is ready!");
                    return true;
                }

            } catch (SocketTimeoutException e) {

                System.out.println("No response. Trying again...");
            }
        }

        return false;
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("===== STOP AND WAIT ARQ CLIENT =====");

        try {

            System.out.print("Enter server IP address: ");
            String ipAddress = sc.nextLine().trim();

            if (ipAddress.isEmpty()) {
                System.out.println("IP address cannot be empty!");
                return;
            }

            InetAddress serverIP = InetAddress.getByName(ipAddress);

            System.out.print("Enter number of frames (1 to 20): ");

            String countInput = sc.nextLine().trim();

            int totalFrames;

            try {
                totalFrames = Integer.parseInt(countInput);
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number!");
                return;
            }

            if (totalFrames < 1 || totalFrames > 20) {
                System.out.println("Number of frames must be 1 to 20!");
                return;
            }

            // Store all messages before sending
            String[] messages = new String[totalFrames];

            for (int i = 0; i < totalFrames; i++) {

                System.out.print("Enter data for frame " + (i + 1) + ": ");
                messages[i] = sc.nextLine();

                if (messages[i].isEmpty()
                        || messages[i].contains("|")) {

                    System.out.println("Invalid data! Empty data and | are not allowed.");
                    return;
                }
            }

            System.out.print("\nSimulate loss of the first data frame? (yes/no): ");
            boolean dropFirstData =
                    sc.nextLine().trim().equalsIgnoreCase("yes");

            try (DatagramSocket client = new DatagramSocket()) {

                client.setSoTimeout(TIMEOUT);

                // Connect to the receiver
                if (!connectToServer(client, serverIP, totalFrames)) {
                    System.out.println("Could not connect to server!");
                    return;
                }

                int sequence = 0;
                boolean dataDropped = false;

                // Send one frame at a time
                for (int i = 0; i < totalFrames; i++) {

                    String frame = "DATA|" + sequence + "|" + messages[i];

                    boolean ackReceived = false;

                    System.out.println("\nSending frame " + sequence);

                    // Retry until the correct ACK is received
                    for (int attempt = 1;
                         attempt <= MAX_ATTEMPTS;
                         attempt++) {

                        System.out.println("Attempt: " + attempt);

                        // Simulate losing the first data frame
                        if (dropFirstData && !dataDropped
                                && i == 0 && attempt == 1) {

                            System.out.println("Frame " + sequence + " lost!");
                            dataDropped = true;

                        } else {

                            sendMessage(client, frame, serverIP);
                            System.out.println("Frame " + sequence + " sent.");
                        }

                        try {

                            while (true) {

                                String response = receiveMessage(client);

                                if (response.equals("ACK|" + sequence)) {

                                    System.out.println("ACK " + sequence + " received.");

                                    ackReceived = true;
                                    break;
                                }

                                System.out.println("Wrong ACK received. Ignoring it.");
                            }

                        } catch (SocketTimeoutException e) {

                            System.out.println("Timeout! Retransmitting frame...");
                        }

                        if (ackReceived) {
                            break;
                        }
                    }

                    if (!ackReceived) {

                        System.out.println("Transmission failed after maximum attempts.");
                        return;
                    }

                    System.out.println("Frame " + sequence + " delivered successfully.");

                    // Alternate sequence number between 0 and 1
                    sequence = 1 - sequence;
                }

                System.out.println("\nAll frames sent successfully!");
            }

        } catch (Exception e) {

            System.out.println("Client error: " + e.getMessage());

        } finally {
            sc.close();
        }
    }
}

/*
TEST CASES:

1. One frame, no loss.
   Expected: Frame 0 sent and ACK 0 received.

2. Two frames, no loss.
   Expected: Frame 0, ACK 0, Frame 1, ACK 1.

3. Three frames, no loss.
   Expected: Sequence numbers 0, 1, 0.

4. Simulate first data frame loss.
   Expected: Timeout followed by retransmission.

5. Simulate first ACK loss on server.
   Expected: Sender retransmits the frame.
   Receiver identifies duplicate and sends ACK again.
   Data must not be delivered twice.

6. Simulate both first data frame and first ACK loss.
   Expected: Retransmission until correct ACK is received.

7. Enter zero frames.
   Expected: Invalid number of frames.

8. Enter negative number of frames.
   Expected: Invalid number of frames.

9. Enter more than 20 frames.
   Expected: Invalid number of frames.

10. Enter abc instead of frame count.
    Expected: Invalid number.

11. Enter empty data.
    Expected: Invalid data.

12. Enter data containing |.
    Expected: Invalid data.

13. Enter empty server IP.
    Expected: Invalid IP input.

14. Enter an invalid server address.
    Expected: Client error.

15. Server is not running.
    Expected: Connection request times out and eventually fails.

16. Wrong ACK received.
    Expected: Client ignores it and waits for the correct ACK.

17. ACK is lost repeatedly.
    Expected: Client stops after five attempts.

18. Duplicate frame received.
    Expected: Receiver does not deliver the data again.
    Receiver sends the same ACK again.
*/
