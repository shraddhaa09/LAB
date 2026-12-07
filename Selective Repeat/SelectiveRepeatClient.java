
import java.net.*;
import java.util.Scanner;

public class SelectiveRepeatClient {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int port = 5000;
        int totalFrames;
        int windowSize;

        final int TIMEOUT = 1000;
        final int MAX_RETRIES = 5;

        System.out.println("Selective Repeat Sender");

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

        // Read the window size.
        System.out.print("Enter window size: ");

        if (!sc.hasNextInt()) {
            System.out.println("Invalid input. Enter a whole number.");
            return;
        }

        windowSize = sc.nextInt();

        // Validate the total number of frames.
        if (totalFrames < 1 || totalFrames > 1000) {
            System.out.println("Total frames must be between 1 and 1000.");
            return;
        }

        // Validate the window size.
        if (windowSize < 1 || windowSize > totalFrames) {
            System.out.println("Window size must be between 1 and total frames.");
            return;
        }

        try {
            InetAddress serverAddress = InetAddress.getByName(serverIP);

            DatagramSocket clientSocket = new DatagramSocket();

            // Set a timeout while waiting for the receiver.
            clientSocket.setSoTimeout(5000);

            // Send the starting information to the receiver.
            String startMessage =
                    "START|" + totalFrames + "|" + windowSize;

            byte[] startData = startMessage.getBytes();

            DatagramPacket startPacket = new DatagramPacket(
                    startData, startData.length, serverAddress, port);

            clientSocket.send(startPacket);

            // Wait for the receiver's ready message.
            byte[] readyData = new byte[1024];

            DatagramPacket readyPacket =
                    new DatagramPacket(readyData, readyData.length);

            clientSocket.receive(readyPacket);

            if (!readyPacket.getAddress().equals(serverAddress) ||
                    readyPacket.getPort() != port) {
                System.out.println("Invalid receiver response.");
                clientSocket.close();
                return;
            }

            String readyMessage = new String(
                    readyPacket.getData(), 0, readyPacket.getLength());

            if (!readyMessage.equals("READY")) {
                System.out.println("Receiver is not ready.");
                clientSocket.close();
                return;
            }

            System.out.println("\nReceiver is ready.");
            System.out.println("Starting transmission...\n");

            // Track the status of every frame.
            boolean[] sent = new boolean[totalFrames];
            boolean[] acknowledged = new boolean[totalFrames];

            // Store the time when each frame was last sent.
            long[] lastSentTime = new long[totalFrames];

            // Count retransmission attempts for each frame.
            int[] retries = new int[totalFrames];

            int base = 0;
            int nextFrame = 0;

            clientSocket.setSoTimeout(200);

            // Continue until every frame has been acknowledged.
            while (base < totalFrames) {

                // Send new frames that fit inside the current window.
                while (nextFrame < totalFrames &&
                        nextFrame < base + windowSize) {

                    String frameMessage = "FRAME|" + nextFrame;
                    byte[] frameData = frameMessage.getBytes();

                    DatagramPacket framePacket = new DatagramPacket(
                            frameData, frameData.length,
                            serverAddress, port);

                    clientSocket.send(framePacket);

                    sent[nextFrame] = true;
                    lastSentTime[nextFrame] = System.currentTimeMillis();

                    System.out.println("Frame " + nextFrame + " sent.");

                    nextFrame++;
                }

                try {
                    // Wait for an individual frame acknowledgement.
                    byte[] ackData = new byte[1024];

                    DatagramPacket ackPacket =
                            new DatagramPacket(ackData, ackData.length);

                    clientSocket.receive(ackPacket);

                    // Ignore ACKs from unexpected addresses or ports.
                    if (!ackPacket.getAddress().equals(serverAddress) ||
                            ackPacket.getPort() != port) {
                        continue;
                    }

                    String ackMessage = new String(
                            ackPacket.getData(), 0, ackPacket.getLength());

                    String[] ackParts = ackMessage.split("\\|");

                    if (ackParts.length != 2 ||
                            !ackParts[0].equals("ACK")) {
                        System.out.println("Invalid ACK. Ignored.");
                        continue;
                    }

                    int ackNumber;

                    try {
                        ackNumber = Integer.parseInt(ackParts[1]);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid ACK number. Ignored.");
                        continue;
                    }

                    // Check whether the ACK belongs to a valid sent frame.
                    if (ackNumber >= 0 && ackNumber < totalFrames &&
                            sent[ackNumber]) {

                        if (!acknowledged[ackNumber]) {

                            acknowledged[ackNumber] = true;

                            System.out.println("ACK " + ackNumber +
                                    " received.");

                        } else {

                            System.out.println("Duplicate ACK " +
                                    ackNumber + " received.");
                        }

                        // Move the sender window over consecutively ACKed frames.
                        while (base < totalFrames &&
                                acknowledged[base]) {
                            base++;
                        }

                    } else {

                        System.out.println("Unexpected ACK " +
                                ackNumber + " ignored.");
                    }

                } catch (SocketTimeoutException e) {

                    // Check each outstanding frame separately.
                    long currentTime = System.currentTimeMillis();

                    for (int i = base; i < nextFrame; i++) {

                        // Retransmit only frames that have not been ACKed.
                        if (sent[i] && !acknowledged[i] &&
                                currentTime - lastSentTime[i] >= TIMEOUT) {

                            // Stop if the retry limit has been reached.
                            if (retries[i] >= MAX_RETRIES) {

                                System.out.println("\nMaximum retries reached for frame "
                                        + i + ".");

                                System.out.println("Transmission failed.");

                                clientSocket.close();
                                return;
                            }

                            String frameMessage = "FRAME|" + i;
                            byte[] frameData = frameMessage.getBytes();

                            DatagramPacket framePacket = new DatagramPacket(
                                    frameData, frameData.length,
                                    serverAddress, port);

                            clientSocket.send(framePacket);

                            retries[i]++;
                            lastSentTime[i] = currentTime;

                            System.out.println("Timeout! Retransmitting only frame "
                                    + i + ".");
                        }
                    }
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
Expected: All frames are sent and individually ACKed.

TEST 2: Middle frame loss
Total frames: 6
Window size: 4
Server lost frame: 2
Expected: Frame 2 is retransmitted.
          Frames 0, 1 and 3 are not retransmitted.

TEST 3: First frame loss
Total frames: 5
Window size: 3
Server lost frame: 0
Expected: Only frame 0 is retransmitted.

TEST 4: Last frame loss
Total frames: 5
Window size: 3
Server lost frame: 4
Expected: Only frame 4 is retransmitted.

TEST 5: One frame
Total frames: 1
Window size: 1
Server lost frame: -1
Expected: Frame 0 is sent and ACKed.

TEST 6: All zeros or negative frame count
Total frames: 0 or -2
Expected: Rejected.

TEST 7: Zero window
Window size: 0
Expected: Rejected.

TEST 8: Window larger than frame count
Total frames: 5
Window size: 6
Expected: Rejected.

TEST 9: Alphabetic input
Total frames: abc
Expected: Rejected.

TEST 10: Invalid IP
Server IP: invalid-address
Expected: Invalid server IP address.

TEST 11: Server not running
Expected: Client reports that receiver did not respond.

TEST 12: ACK not received
Expected: Only the frame without an ACK is retransmitted.

TEST 13: Duplicate ACK
Expected: Already acknowledged frame remains acknowledged.

TEST 14: Retry limit reached
Expected: Client reports transmission failure.

=======================================================
*/
