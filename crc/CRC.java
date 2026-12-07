
import java.util.Scanner;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;

public class CRC {

    static final int PORT = 5000;

    // Check whether the input contains only 0s and 1s
    static boolean isBinary(String data) {
        return data != null && data.matches("[01]+");
    }

    // Check whether the generator is valid
    static boolean isValidGenerator(String generator) {
        return isBinary(generator)
                && generator.length() >= 2
                && generator.length() <= 16
                && generator.charAt(0) == '1'
                && generator.charAt(generator.length() - 1) == '1';
    }

    // Perform binary division using XOR
    static String divide(String data, String generator) {

        char[] result = data.toCharArray();
        int generatorLength = generator.length();

        for (int i = 0; i <= result.length - generatorLength; i++) {

            // Divide only when the current bit is 1
            if (result[i] == '1') {

                for (int j = 0; j < generatorLength; j++) {

                    // XOR: same bits give 0, different bits give 1
                    result[i + j] =
                            (result[i + j] == generator.charAt(j))
                            ? '0' : '1';
                }
            }
        }

        // Return the last generatorLength - 1 bits
        return new String(result, result.length - generatorLength + 1,
                generatorLength - 1);
    }

    // Start the receiver computer
    static void startReceiver() {

        try (ServerSocket server = new ServerSocket(PORT)) {

            System.out.println("\nReceiver is waiting for sender...");
            System.out.println("Port: " + PORT);

            // Accept connection from sender
            try (Socket socket = server.accept()) {

                System.out.println("Sender connected!");

                BufferedReader input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                PrintWriter output = new PrintWriter(
                        socket.getOutputStream(), true);

                // Receive generator and codeword
                String generator = input.readLine();
                String receivedCode = input.readLine();

                // Check whether data was received
                if (generator == null || receivedCode == null) {
                    System.out.println("No data received!");
                    return;
                }

                // Validate received generator
                if (!isValidGenerator(generator)) {
                    System.out.println("Invalid generator received!");
                    output.println("Invalid generator!");
                    return;
                }

                // Validate received codeword
                if (!isBinary(receivedCode)
                        || receivedCode.length() < generator.length()
                        || receivedCode.length() > 79) {

                    System.out.println("Invalid codeword received!");
                    output.println("Invalid codeword!");
                    return;
                }

                System.out.println("\nGenerator      : " + generator);
                System.out.println("Received code  : " + receivedCode);

                // Check the received codeword using CRC
                String remainder = divide(receivedCode, generator);

                System.out.println("Remainder      : " + remainder);

                // A zero remainder means no error was detected
                if (remainder.matches("0+")) {

                    System.out.println("Result: No error detected.");
                    output.println("No error detected.");

                } else {

                    System.out.println("Result: Error detected!");
                    output.println("Error detected!");
                }
            }

        } catch (IOException e) {

            System.out.println("Receiver error: " + e.getMessage());
        }
    }

    // Start the sender computer
    static void startSender(Scanner sc) {

        System.out.print("\nEnter binary data: ");
        String data = sc.nextLine().trim();

        // Validate data
        if (!isBinary(data) || data.length() > 64) {
            System.out.println("Invalid data! Enter 1 to 64 binary bits.");
            return;
        }

        System.out.print("Enter generator: ");
        String generator = sc.nextLine().trim();

        // Validate generator
        if (!isValidGenerator(generator)) {
            System.out.println("Invalid generator!");
            System.out.println("It must contain 2 to 16 binary bits,");
            System.out.println("and must start and end with 1.");
            return;
        }

        // Append zeros to the original data
        String paddedData = data + "0".repeat(generator.length() - 1);

        // Calculate CRC remainder
        String remainder = divide(paddedData, generator);

        // Attach remainder to original data
        String codeword = data + remainder;

        System.out.println("\nOriginal data : " + data);
        System.out.println("CRC remainder : " + remainder);
        System.out.println("Codeword      : " + codeword);

        // Ask whether to simulate a transmission error
        System.out.print("\nEnter error position (0 for no error): ");

        String positionInput = sc.nextLine().trim();
        int errorPosition;

        try {
            errorPosition = Integer.parseInt(positionInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid position! Enter a number.");
            return;
        }

        // Validate error position
        if (errorPosition < 0 || errorPosition > codeword.length()) {
            System.out.println("Invalid error position!");
            return;
        }

        char[] sentData = codeword.toCharArray();

        // Flip the selected bit to simulate an error
        if (errorPosition != 0) {

            int index = errorPosition - 1;

            sentData[index] = (sentData[index] == '0') ? '1' : '0';
        }

        String transmittedCode = new String(sentData);

        System.out.println("\nTransmitted code: " + transmittedCode);

        // Connect to the receiver computer
        System.out.print("Enter receiver IP address: ");
        String receiverIP = sc.nextLine().trim();

        if (receiverIP.isEmpty()) {
            System.out.println("IP address cannot be empty!");
            return;
        }

        try (Socket socket = new Socket(receiverIP, PORT)) {

            PrintWriter output = new PrintWriter(
                    socket.getOutputStream(), true);

            BufferedReader input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            // Send generator and transmitted codeword
            output.println(generator);
            output.println(transmittedCode);

            System.out.println("\nData sent successfully!");

            // Receive the receiver's result
            String response = input.readLine();

            System.out.println("Receiver response: " + response);

        } catch (IOException e) {

            System.out.println("Connection failed!");
            System.out.println("Check receiver IP and whether server is running.");
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("===== CRC ERROR DETECTION =====");
        System.out.println("1. Sender");
        System.out.println("2. Receiver");

        System.out.print("Enter your choice: ");

        String choice = sc.nextLine().trim();

        if (choice.equals("1")) {

            startSender(sc);

        } else if (choice.equals("2")) {

            startReceiver();

        } else {

            System.out.println("Invalid choice!");
        }

        sc.close();
    }
}

/*
TEST CASES:

A. NORMAL INPUT TESTS

1. Data = 1101, Generator = 1011, Error position = 0
   Expected remainder = 001
   Expected codeword = 1101001
   Expected result = No error detected.

2. Data = 1010, Generator = 1101, Error position = 0
   Expected: Valid codeword and no error detected.

3. Data = 1, Generator = 11, Error position = 0
   Expected: Valid input and successful CRC check.

B. ERROR TESTS

4. Data = 1101, Generator = 1011, Error position = 3
   Expected transmitted code = 1111001
   Expected result = Error detected.

5. Data = 1101, Generator = 1011, Error position = 1
   Expected: Error detected.

6. Data = 1101, Generator = 1011, Error position = 7
   Expected: Error detected.

7. Error position = 0
   Expected: No bit is changed.

C. INVALID DATA TESTS

8. Data = empty
   Expected: Invalid data.

9. Data = 1234
   Expected: Invalid data.

10. Data = 110A
    Expected: Invalid data.

11. Data containing spaces or special characters
    Expected: Invalid data.

12. Data containing more than 64 bits
    Expected: Invalid data.

D. INVALID GENERATOR TESTS

13. Generator = 1
    Expected: Invalid generator because length is less than 2.

14. Generator = 0101
    Expected: Invalid generator because it starts with 0.

15. Generator = 1010
    Expected: Invalid generator because it ends with 0.

16. Generator = 10A1
    Expected: Invalid generator because it contains a letter.

17. Generator containing more than 16 bits
    Expected: Invalid generator.

E. INVALID ERROR POSITION TESTS

18. Error position = -1
    Expected: Invalid error position.

19. Error position greater than codeword length
    Expected: Invalid error position.

20. Error position = abc
    Expected: Invalid position.

F. NETWORK TESTS

21. Receiver is not running.
    Expected: Connection failed.

22. Wrong receiver IP address.
    Expected: Connection failed.

23. Both computers connected to the same network.
    Expected: Sender connects to receiver.

24. Invalid generator or codeword received.
    Expected: Receiver rejects the input.

NOTE:
CRC detects errors but does not correct the original data.
A zero remainder means no error was detected, not a guarantee
that the data is error-free. Some error patterns can go undetected.
*/
