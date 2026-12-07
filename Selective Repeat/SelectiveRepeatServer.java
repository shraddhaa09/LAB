
import java.net.*;
import java.util.Scanner;

public class SelectiveRepeatServer {

    public static void main(String[] args) {

        int port = 5000;
        int receiverBase = 0;
        int lostFrame;
        boolean frameDropped = false;

        Scanner sc = new Scanner(System.in);

        System.out.println("Selective Repeat Receiver");

        System.out.print("Enter frame number to drop once (-1 for no loss): ");

        if (!sc.hasNextInt()) {
            System.out.println("Invalid input. Enter a whole number.");
            return;
        }

        lostFrame = sc.nextInt();

        if (lostFrame < -1) {
            System.out.println("Invalid frame number.");
            return;
        }

        try {
            DatagramSocket serverSocket = new DatagramSocket(port);

            System.out.println("Server waiting on port " + port + "...");

            byte[] startData = new byte[1024];

            // Wait for the sender's starting message.
            DatagramPacket startPacket =
                    new DatagramPacket(startData, startData.length);

            serverSocket.setSoTimeout(15000);
            serverSocket.receive(startPacket);

            String startMessage = new String(
                    startPacket.getData(), 0, startPacket.getLength());

            String[] startParts = startMessage.split("\\|");

            // Check whether the starting message is valid.
            if (startParts.length != 3 || !startParts[0].equals("START")) {
                System.out.println("Invalid start message.");
                serverSocket.close();
                return;
            }

            int totalFrames;
            int windowSize;

            try {
                totalFrames = Integer.parseInt(startParts[1]);
                windowSize = Integer.parseInt(startParts[2]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid frame or window values.");
                serverSocket.close();
                return;
            }

            // Validate the frame count and window size.
            if (totalFrames < 1 || totalFrames > 1000 ||
                    windowSize < 1 || windowSize > totalFrames) {
                System.out.println("Invalid frame or window settings.");
                serverSocket.close();
                return;
            }

            // Validate the selected frame to be dropped.
            if (lostFrame >= totalFrames) {
                System.out.println("Invalid lost frame number.");
                serverSocket.close();
                return;
            }

            InetAddress clientAddress = startPacket.getAddress();
            int clientPort = startPacket.getPort();

            // Store which frames have been received.
            boolean[] received = new boolean[totalFrames];

            System.out.println("Total frames: " + totalFrames);
            System.out.println("Window size: " + windowSize);

            // Inform the sender that the receiver is ready.
            byte[] readyData = "READY".getBytes();

            DatagramPacket readyPacket = new DatagramPacket(
                    readyData, readyData.length, clientAddress, clientPort);

            serverSocket.send(readyPacket);

            System.out.println("\nReceiver is ready.\n");

            // Receive frames until all frames are collected.
            while (receiverBase < totalFrames) {

                byte[] frameData = new byte[1024];

                DatagramPacket framePacket =
                        new DatagramPacket(frameData, frameData.length);

                serverSocket.receive(framePacket);

                // Accept messages only from the sender.
                if (!framePacket.getAddress().equals(clientAddress) ||
                        framePacket.getPort() != clientPort) {
                    continue;
                }

                String message = new String(
                        framePacket.getData(), 0, framePacket.getLength());

                String[] parts = message.split("\\|");

                if (parts.length != 2 || !parts[0].equals("FRAME")) {
                    System.out.println("Invalid frame message. Ignored.");
                    continue;
                }

                int frameNumber;

                try {
                    frameNumber = Integer.parseInt(parts[1]);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid frame number. Ignored.");
                    continue;
                }

                // Reject frame numbers outside the valid range.
                if (frameNumber < 0 || frameNumber >= totalFrames) {
                    System.out.println("Invalid frame number: " + frameNumber);
                    continue;
                }

                // Simulate losing the selected frame only once.
                if (frameNumber == lostFrame && !frameDropped) {
                    System.out.println("Frame " + frameNumber +
                            " lost intentionally.");
                    frameDropped = true;
                    continue;
                }

                // Check whether the frame is inside the current receiving window.
                if (frameNumber >= receiverBase &&
                        frameNumber < receiverBase + windowSize) {

                    if (!received[frameNumber]) {

                        // Store the frame, even if earlier frames are missing.
                        received[frameNumber] = true;

                        System.out.println("Frame " + frameNumber +
                                " received and buffered.");

                    } else {

                        System.out.println("Duplicate frame " + frameNumber +
                                " received.");
                    }

                } else if (frameNumber < receiverBase) {

                    // Acknowledge an old duplicate frame again.
                    System.out.println("Old duplicate frame " +
                            frameNumber + " received.");

                } else {

                    // Discard a frame outside the receiving window.
                    System.out.println("Frame " + frameNumber +
                            " is outside the receiving window.");
                    continue;
                }

                // Send an individual ACK for this frame.
                String ackMessage = "ACK|" + frameNumber;
                byte[] ackData = ackMessage.getBytes();

                DatagramPacket ackPacket = new DatagramPacket(
                        ackData, ackData.length,
                        framePacket.getAddress(), framePacket.getPort());

                serverSocket.send(ackPacket);

                System.out.println("ACK " + frameNumber + " sent.");

                // Move the receiving window over consecutive received frames.
                while (receiverBase < totalFrames &&
                        received[receiverBase]) {
                    receiverBase++;
                }

                System.out.println("Receiver window starts at: "
                        + receiverBase + "\n");
            }

            System.out.println("All frames received successfully.");

            serverSocket.close();

        } catch (SocketTimeoutException e) {
            System.out.println("No communication received. Server stopped.");

        } catch (SocketException e) {
            System.out.println("Server socket error: " + e.getMessage());

        } catch (Exception e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}

/*
====================== TEST CASES ======================

TEST 1: Normal transmission
Total frames: 5
Window size: 3
Lost frame: -1
Expected: Every frame is received and individually ACKed.

TEST 2: Middle frame loss
Total frames: 6
Window size: 4
Lost frame: 2
Expected: Frames 0, 1 and 3 are received.
          Frame 3 is buffered.
          Only frame 2 is retransmitted.

TEST 3: First frame loss
Total frames: 5
Window size: 3
Lost frame: 0
Expected: Frames 1 and 2 are buffered.
          Frame 0 is retransmitted.
          Receiver window then advances.

TEST 4: Last frame loss
Total frames: 5
Window size: 3
Lost frame: 4
Expected: Only frame 4 is retransmitted.

TEST 5: One frame only
Total frames: 1
Window size: 1
Lost frame: -1
Expected: Frame 0 is received and ACKed.

TEST 6: Invalid lost frame
Lost frame: -2
Expected: Rejected.

TEST 7: Lost frame outside range
Total frames: 5
Lost frame: 8
Expected: Rejected.

TEST 8: Invalid start message
Expected: Server rejects the message.

TEST 9: Invalid frame number
Expected: Server discards the invalid frame.

TEST 10: Duplicate frame
Expected: Server does not store it twice.
          Server sends its ACK again.

TEST 11: Frame outside receiving window
Expected: Server discards the frame.

=======================================================
*/
