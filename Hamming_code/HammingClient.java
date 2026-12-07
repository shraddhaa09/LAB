
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.util.Scanner;

public class HammingClient {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {

            // Take binary data from the user.
            System.out.print("Enter 7-bit or 8-bit data: ");
            String data = sc.nextLine().trim();

            // Check whether data contains exactly 7 or 8 bits.
            if (data.length() != 7 && data.length() != 8) {
                System.out.println("Enter exactly 7 or 8 bits!");
                return;
            }

            // Check whether input contains only 0 and 1.
            if (!HammingUtil.isBinary(data)) {
                System.out.println("Only 0 and 1 are allowed!");
                return;
            }

            // Generate Hamming Code.
            String codeword = HammingUtil.encode(data);

            System.out.println("Original data: " + data);
            System.out.println("Hamming code: " + codeword);

            // Ask user for an error position.
            System.out.print("Enter error position (0 for no error): ");
            String errorInput = sc.nextLine().trim();

            int errorPosition;

            // Check whether the position is a valid integer.
            try {
                errorPosition = Integer.parseInt(errorInput);
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number!");
                return;
            }

            // Check whether the position is within the codeword.
            if (errorPosition < 0 || errorPosition > codeword.length()) {
                System.out.println("Invalid error position!");
                return;
            }

            // Flip the selected bit to simulate an error.
            if (errorPosition != 0) {

                char[] changedCode = codeword.toCharArray();

                int index = errorPosition - 1;

                changedCode[index] =
                        (changedCode[index] == '0') ? '1' : '0';

                codeword = new String(changedCode);

                System.out.println("Code after error: " + codeword);

            } else {
                System.out.println("No error added.");
            }

            // Ask for the server IP address.
            System.out.print("Enter server IP (localhost for same PC): ");
            String serverIP = sc.nextLine().trim();

            // Check that server IP is not empty.
            if (serverIP.isEmpty()) {
                System.out.println("Server IP cannot be empty!");
                return;
            }

            int port = 5000;

            // Connect to server and send the codeword.
            try (Socket socket = new Socket(serverIP, port);

                 DataOutputStream output =
                         new DataOutputStream(socket.getOutputStream());

                 DataInputStream input =
                         new DataInputStream(socket.getInputStream())) {

                // Send original data length.
                output.writeInt(data.length());

                // Send Hamming codeword.
                output.writeUTF(codeword);

                output.flush();

                // Receive the result from server.
                String result = input.readUTF();

                System.out.println("\nServer response:");
                System.out.println(result);

            } catch (Exception e) {
                System.out.println("Connection failed: " + e.getMessage());
                System.out.println("Check server IP and whether server is running.");
            }

        } finally {
            sc.close();
        }
    }

    /*
     * TEST CASES
     *
     * 1. Valid 7-bit data: 1000001
     *    Error position: 0
     *    Expected: No error detected.
     *
     * 2. Valid 7-bit data: 1000001
     *    Error position: 1
     *    Expected: Error at position 1 corrected.
     *
     * 3. Valid 7-bit data: 1000001
     *    Error position: 11
     *    Expected: Error at position 11 corrected.
     *
     * 4. Valid 8-bit data: 01000001
     *    Error position: 0
     *    Expected: Original data recovered.
     *
     * 5. Valid 8-bit data: 01000001
     *    Error position: 5
     *    Expected: Error at position 5 corrected.
     *
     * 6. Input shorter than 7 bits: 10101
     *    Expected: Rejected.
     *
     * 7. Input longer than 8 bits: 010000010
     *    Expected: Rejected.
     *
     * 8. Invalid input: 01010A01
     *    Expected: Rejected because A is not binary.
     *
     * 9. Empty input.
     *    Expected: Rejected.
     *
     * 10. Error position: -1
     *     Expected: Rejected.
     *
     * 11. Error position: 12 for 7-bit data.
     *     Expected: Rejected because codeword length is 11.
     *
     * 12. Error position: abc
     *     Expected: Rejected because it is not a number.
     *
     * 13. Server is not running.
     *     Expected: Connection failed message.
     *
     * 14. Wrong server IP.
     *     Expected: Connection failed message.
     *
     * 15. Two bits changed.
     *     Expected: Standard Hamming Code does not guarantee
     *     correct detection and correction of two-bit errors.
     *
     * 16. Try every bit position individually:
     *     7-bit data: positions 1 to 11.
     *     8-bit data: positions 1 to 12.
     *     Expected: Every single-bit error is corrected.
     */
}
