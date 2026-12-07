
import java.net.*;
import java.util.Scanner;

public class GoBackNClient {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int port = 5000;
        int totalFrames;
        int windowSize;

        System.out.println("Go-Back-N Sender");

        // Read the receiver's IP address.
        System.out.print("Enter server IP address: ");
        String serverIP = sc.nextLine().trim();

        // Read the total number of frames.
        System.out.print("Enter total number of frames: ");
        if (!sc.hasNextInt()) {
            System.out.println("Invalid input. Enter a whole number.");
            return;
        }
        totalFrames = sc.nextInt();

        // Read the sliding window size.
        System.out.print("Enter window size: ");
        if (!sc.hasNextInt()) {
            System.out.println("Invalid input. Enter a whole number.");
            return;
        }
        windowSize = sc.nextInt();

        // Validate the frame and window values.
        if (totalFrames < 1 || totalFrames > 1000) {
            System.out.println("Total frames must be between 1 and 1000.");
            return;
        }

        if (windowSize < 1 || windowSize > totalFrames) {
            System.out.println("Window size must be between 1 and total frames.");
            return;
        }

        try {
            InetAddress serverAddress = InetAddress.getByName(serverIP);

            DatagramSocket clientSocket = new DatagramSocket();

            // Give the receiver time to respond to the start message.
            clientSocket.setSoTimeout(5000);

            // Send the total frames and window size to the receiver.
            String startMessage =
                    "START|" + totalFrames + "|" + windowSize;

            byte[] startData = startMessage.getBytes();

            DatagramPacket startPacket = new DatagramPacket(
                    startData, startData.length, serverAddress, port);

            clientSocket.send(startPacket);

            // Wait until the receiver confirms that it is ready.
            byte[] readyData = new byte[1024];

            DatagramPacket readyPacket =
                    new DatagramPacket(readyData, readyData.length);

            clientSocket.receive(readyPacket);

            String readyMessage =
                    new String(readyPacket.getData(), 0, readyPacket.getLength());

            if (!readyMessage.equals("READY")) {
                System.out.println("Receiver did not become ready.");
                clientSocket.close();
                return;
            }

            System.out.println("\nReceiver is ready.");
            System.out.println("Starting frame transmission...\n");

            clientSocket.setSoTimeout(1500);

            int base = 0;
            int nextFrame = 0;
            int retries = 0;
            int maxRetries = 5;

            // Continue until every frame is acknowledged.
            while (base < totalFrames) {

                // Send frames that fit inside the current window.
                while (nextFrame < base + windowSize &&
                        nextFrame < totalFrames) {

                    String frameMessage = "FRAME|" + nextFrame;
                    byte[] frameData = frameMessage.getBytes();

                    DatagramPacket framePacket = new DatagramPacket(
                            frameData, frameData.length, serverAddress, port);

                    clientSocket.send(framePacket);

                    System.out.println("Frame " + nextFrame + " sent.");

                    nextFrame++;
                }

                try {
                    // Wait for an acknowledgement from the receiver.
                    byte[] ackData = new byte[1024];

                    DatagramPacket ackPacket =
                            new DatagramPacket(ackData, ackData.length);

                    clientSocket.receive(ackPacket);

                    // Ignore packets from an unexpected address or port.
                    if (!ackPacket.getAddress().equals(serverAddress) ||
                            ackPacket.getPort() != port) {
                        continue;
                    }

                    String ackMessage =
                            new String(ackPacket.getData(), 0, ackPacket.getLength());

                    String[] ackParts = ackMessage.split("\\|");

                    if (ackParts.length != 2 ||
                            !ackParts[0].equals("ACK")) {
                        System.out.println("Invalid ACK received. Ignored.");
                        continue;
                    }

                    int ackNumber;

                    try {
                        ackNumber = Integer.parseInt(ackParts[1]);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid ACK number. Ignored.");
                        continue;
                    }

                    // Accept only an ACK that advances the current window.
                    if (ackNumber >= base && ackNumber < nextFrame) {

                        System.out.println("ACK " + ackNumber + " received.");

                        base = ackNumber + 1;
                        retries = 0;

                    } else {

                        System.out.println("Duplicate or unexpected ACK "
                                + ackNumber + " received.");
                    }

                } catch (SocketTimeoutException e) {

                    // Stop if the maximum number of retransmission attempts is reached.
                    retries++;

                    if (retries > maxRetries) {
                        System.out.println("\nMaximum retries reached.");
                        System.out.println("Transmission failed.");
                        clientSocket.close();
                        return;
                    }

                    System.out.println("\nTimeout! No new ACK received.");
                    System.out.println("Going back to frame " + base);

                    // Reset the next frame to resend all unacknowledged frames.
                    nextFrame = base;
                }
            }

            System.out.println("\nAll frames acknowledged successfully.");
            clientSocket.close();

        } catch (SocketTimeoutException e) {
            System.out.println("Receiver did not respond. Start the server first.");

        } catch (UnknownHostException e) {
            System.out.println("Invalid server IP address.");

        } catch (SocketException e) {
            System.out.println("Socket error: " + e.getMessage());

        } catch (Exception e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }
}

/*
====================== TEST CASES ======================

TEST 1: Normal transmission
Server IP: 127.0.0.1
Total frames: 5
Window size: 3
Server lost frame: -1
Expected: All frames are sent and acknowledged.

TEST 2: Frame loss in the middle
Total frames: 6
Window size: 4
Server lost frame: 2
Expected: Sender goes back to frame 2 and resends
          frames 2 and 3.

TEST 3: First frame lost
Total frames: 5
Window size: 3
Server lost frame: 0
Expected: Sender retransmits frames 0, 1 and 2.

TEST 4: Last frame lost
Total frames: 5
Window size: 3
Server lost frame: 4
Expected: Sender retransmits frame 4.

TEST 5: Only one frame
Total frames: 1
Window size: 1
Server lost frame: -1
Expected: Frame 0 is sent and acknowledged.

TEST 6: All frames lost once is not supported by this
single-drop demonstration. The server drops only the
selected frame's first occurrence.

TEST 7: Zero frames
Total frames: 0
Expected: Rejected.

TEST 8: Negative frames
Total frames: -2
Expected: Rejected.

TEST 9: Zero window size
Window size: 0
Expected: Rejected.

TEST 10: Window larger than total frames
Total frames: 5
Window size: 6
Expected: Rejected.

TEST 11: Alphabetic input
Total frames: abc
Expected: Rejected.

TEST 12: Server not running
Expected: Client reports that receiver did not respond.

TEST 13: Invalid IP address
Server IP: invalid-address
Expected: Invalid server IP address.

TEST 14: Receiver stops responding
Expected: Sender retries up to the configured limit,
          then reports transmission failure.

=======================================================
*/
