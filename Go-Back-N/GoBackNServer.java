
import java.net.*;
import java.util.Scanner;

public class GoBackNServer {

    public static void main(String[] args) {

        int port = 5000;
        int expectedFrame = 0;
        int lostFrame;
        boolean frameDropped = false;

        Scanner sc = new Scanner(System.in);

        System.out.println("Go-Back-N Receiver");
        System.out.print("Enter frame number to drop once (-1 for no loss): ");
        lostFrame = sc.nextInt();

        if (lostFrame < -1) {
            System.out.println("Invalid frame number.");
            return;
        }

        try {
            DatagramSocket serverSocket = new DatagramSocket(port);

            System.out.println("Server waiting on port " + port + "...");

            byte[] receiveData = new byte[1024];

            // Receive the initial message from the client.
            DatagramPacket startPacket =
                    new DatagramPacket(receiveData, receiveData.length);

            serverSocket.receive(startPacket);

            String startMessage =
                    new String(startPacket.getData(), 0, startPacket.getLength());

            String[] startParts = startMessage.split("\\|");

            if (startParts.length != 3 || !startParts[0].equals("START")) {
                System.out.println("Invalid start message.");
                serverSocket.close();
                return;
            }

            int totalFrames = Integer.parseInt(startParts[1]);
            int windowSize = Integer.parseInt(startParts[2]);

            if (totalFrames < 1 || totalFrames > 1000 ||
                    windowSize < 1 || windowSize > totalFrames) {
                System.out.println("Invalid frame or window settings.");
                serverSocket.close();
                return;
            }

            if (lostFrame >= totalFrames) {
                System.out.println("Invalid lost frame number. No frame will be dropped.");
                lostFrame = -1;
            }

            InetAddress clientAddress = startPacket.getAddress();
            int clientPort = startPacket.getPort();

            System.out.println("Total frames: " + totalFrames);
            System.out.println("Window size: " + windowSize);

            // Tell the client that the receiver is ready.
            byte[] readyData = "READY".getBytes();

            DatagramPacket readyPacket = new DatagramPacket(
                    readyData, readyData.length, clientAddress, clientPort);

            serverSocket.send(readyPacket);

            System.out.println("\nReceiver is ready.\n");

            // Receive frames until every frame is accepted in order.
            while (expectedFrame < totalFrames) {

                byte[] frameData = new byte[1024];

                DatagramPacket framePacket =
                        new DatagramPacket(frameData, frameData.length);

                serverSocket.receive(framePacket);

                String message =
                        new String(framePacket.getData(), 0, framePacket.getLength());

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

                // Ignore frame numbers outside the valid range.
                if (frameNumber < 0 || frameNumber >= totalFrames) {
                    System.out.println("Invalid frame number: " + frameNumber);
                    continue;
                }

                // Simulate losing the selected frame only once.
                if (frameNumber == lostFrame && !frameDropped) {
                    System.out.println("Frame " + frameNumber + " lost intentionally.");
                    frameDropped = true;
                    continue;
                }

                // Accept only the next expected frame.
                if (frameNumber == expectedFrame) {

                    System.out.println("Frame " + frameNumber + " received.");

                    expectedFrame++;

                } else {

                    // Discard an out-of-order or duplicate frame.
                    System.out.println("Frame " + frameNumber +
                            " discarded. Expected frame " + expectedFrame);
                }

                // Send the last correctly received frame as cumulative ACK.
                int ackNumber = expectedFrame - 1;

                String ackMessage = "ACK|" + ackNumber;
                byte[] ackData = ackMessage.getBytes();

                DatagramPacket ackPacket = new DatagramPacket(
                        ackData, ackData.length,
                        framePacket.getAddress(), framePacket.getPort());

                serverSocket.send(ackPacket);

                System.out.println("ACK " + ackNumber + " sent.\n");
            }

            System.out.println("All frames received successfully.");
            serverSocket.close();

        } catch (SocketException e) {
            System.out.println("Server socket error: " + e.getMessage());

        } catch (Exception e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}

/*
====================== TEST CASES ======================

TEST 1: No frame loss
Total frames: 5
Window size: 3
Lost frame: -1
Expected: All frames received in order.

TEST 2: Frame loss
Total frames: 6
Window size: 4
Lost frame: 2
Expected: Frame 2 is dropped once.
          Out-of-order frames are discarded.
          Retransmitted frames are accepted.

TEST 3: First frame loss
Total frames: 5
Window size: 3
Lost frame: 0
Expected: Frames 1 and 2 are discarded until frame 0 is resent.

TEST 4: Last frame loss
Total frames: 5
Window size: 3
Lost frame: 4
Expected: Frame 4 is retransmitted and accepted.

TEST 5: Invalid loss setting
Lost frame: -2
Expected: Invalid frame number message.

TEST 6: Loss setting outside frame range
Total frames: 5
Lost frame: 8
Expected: No frame is dropped.

TEST 7: Invalid start message
Expected: Server rejects the message.

TEST 8: Invalid frame number
Expected: Server ignores a frame outside the valid range.

=======================================================
*/
