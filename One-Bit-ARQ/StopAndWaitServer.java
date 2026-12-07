
import java.net.DatagramSocket;
import java.net.DatagramPacket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class StopAndWaitServer {

    static final int PORT = 5000;

    // Send a message to the client
    static void sendMessage(DatagramSocket socket,
                            String message,
                            DatagramPacket receivedPacket) throws Exception {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet = new DatagramPacket(
                data, data.length,
                receivedPacket.getAddress(),
                receivedPacket.getPort());

        socket.send(packet);
    }

    // Receive a message from the client
    static String receiveMessage(DatagramSocket socket,
                                 DatagramPacket packet) throws Exception {

        byte[] data = new byte[2048];

        packet.setData(data);
        packet.setLength(data.length);

        socket.receive(packet);

        return new String(packet.getData(), 0,
                packet.getLength(), StandardCharsets.UTF_8);
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("===== STOP AND WAIT ARQ SERVER =====");

        System.out.print("Simulate loss of the first ACK? (yes/no): ");
        String choice = sc.nextLine().trim();

        boolean dropFirstAck = choice.equalsIgnoreCase("yes");

        try (DatagramSocket server = new DatagramSocket(PORT)) {

            System.out.println("\nServer started on port " + PORT);
            System.out.println("Waiting for client...");

            DatagramPacket packet = new DatagramPacket(
                    new byte[2048], 2048);

            int totalFrames = 0;

            // Wait for the client's starting message
            while (true) {

                String message = receiveMessage(server, packet);
                String[] parts = message.split("\\|", 2);

                if (parts.length == 2 && parts[0].equals("START")) {

                    try {
                        totalFrames = Integer.parseInt(parts[1]);
                    } catch (NumberFormatException e) {
                        continue;
                    }

                    if (totalFrames < 1 || totalFrames > 20) {
                        continue;
                    }

                    sendMessage(server, "READY", packet);

                    System.out.println("Client connected!");
                    System.out.println("Total frames: " + totalFrames);

                    break;
                }
            }

            int expectedSequence = 0;
            int receivedFrames = 0;
            boolean ackDropped = false;

            // Receive frames until all frames are delivered
            while (receivedFrames < totalFrames) {

                String message;

                try {
                    message = receiveMessage(server, packet);
                } catch (SocketTimeoutException e) {
                    System.out.println("Client timed out. Server stopped.");
                    break;
                }

                String[] parts = message.split("\\|", 3);

                if (parts.length != 3 || !parts[0].equals("DATA")) {
                    System.out.println("Invalid frame received!");
                    continue;
                }

                int sequence;

                try {
                    sequence = Integer.parseInt(parts[1]);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid sequence number!");
                    continue;
                }

                if (sequence != 0 && sequence != 1) {
                    System.out.println("Invalid sequence number!");
                    continue;
                }

                String data = parts[2];

                System.out.println("\nFrame received: " + sequence);

                // Accept only the expected frame
                if (sequence == expectedSequence) {

                    System.out.println("New data received: " + data);

                    receivedFrames++;

                    // Change expected sequence number
                    expectedSequence = 1 - expectedSequence;

                } else {

                    // This is a duplicate frame
                    System.out.println("Duplicate frame received!");
                    System.out.println("Data will not be delivered again.");
                }

                // Simulate losing the first ACK
                if (dropFirstAck && !ackDropped
                        && sequence == 0 && receivedFrames == 1) {

                    System.out.println("ACK " + sequence + " lost!");
                    ackDropped = true;

                    continue;
                }

                // Send acknowledgement
                sendMessage(server, "ACK|" + sequence, packet);

                System.out.println("ACK " + sequence + " sent.");
            }

            if (receivedFrames == totalFrames) {
                System.out.println("\nAll frames received successfully!");
            }

        } catch (Exception e) {

            System.out.println("Server error: " + e.getMessage());

        } finally {
            sc.close();
        }
    }
}
