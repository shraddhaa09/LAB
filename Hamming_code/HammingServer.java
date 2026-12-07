
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class HammingServer {

    public static void main(String[] args) {

        int port = 5000;

        // Start the server and wait for a client.
        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("Server waiting on port " + port);

            // Accept the client connection.
            try (Socket socket = serverSocket.accept();

                 DataInputStream input =
                         new DataInputStream(socket.getInputStream());

                 DataOutputStream output =
                         new DataOutputStream(socket.getOutputStream())) {

                System.out.println("Client connected!");

                // Receive original data length and Hamming code.
                int dataLength = input.readInt();
                String receivedCode = input.readUTF();

                // Validate data length.
                if (dataLength != 7 && dataLength != 8) {
                    output.writeUTF("Invalid data length!");
                    return;
                }

                int parityCount = HammingUtil.getParityCount(dataLength);
                int expectedLength = dataLength + parityCount;

                // Validate codeword length.
                if (receivedCode.length() != expectedLength) {
                    output.writeUTF("Invalid codeword length!");
                    return;
                }

                // Validate binary input.
                if (!HammingUtil.isBinary(receivedCode)) {
                    output.writeUTF("Codeword must contain only 0 and 1!");
                    return;
                }

                // Detect and correct the received codeword.
                String[] result =
                        HammingUtil.decode(receivedCode, dataLength);

                String correctedCode = result[0];
                String originalData = result[1];

                int errorPosition = Integer.parseInt(result[2]);

                System.out.println("Received code: " + receivedCode);

                String message;

                if (errorPosition == 0) {
                    message = "No error detected!";
                } else {
                    message = "Error detected and corrected at position "
                            + errorPosition;
                }

                System.out.println(message);
                System.out.println("Corrected code: " + correctedCode);
                System.out.println("Original data: " + originalData);

                // Send correction result back to client.
                output.writeUTF(message
                        + "\nCorrected code: " + correctedCode
                        + "\nOriginal data: " + originalData);

                output.flush();
            }

        } catch (Exception e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}
