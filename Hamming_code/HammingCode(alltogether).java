
import java.util.Scanner;

public class HammingCode {

    // Check whether a position is a parity-bit position (1, 2, 4, 8...)
    static boolean isParityPosition(int position) {
        return (position & (position - 1)) == 0;
    }

    // Find the number of parity bits required
    static int getParityCount(int dataLength) {
        int parityCount = 0;

        while ((1 << parityCount) < dataLength + parityCount + 1) {
            parityCount++;
        }

        return parityCount;
    }

    // Check whether the input contains only 0s and 1s
    static boolean isBinary(String data) {
        return data.matches("[01]+");
    }

    // Generate the Hamming code
    static String encode(String data) {

        int dataLength = data.length();
        int parityCount = getParityCount(dataLength);
        int totalLength = dataLength + parityCount;

        char[] code = new char[totalLength + 1];

        // Initially fill all positions with 0
        for (int i = 1; i <= totalLength; i++) {
            code[i] = '0';
        }

        // Place data bits in non-parity positions
        int dataIndex = 0;

        for (int i = 1; i <= totalLength; i++) {
            if (!isParityPosition(i)) {
                code[i] = data.charAt(dataIndex++);
            }
        }

        // Calculate even parity bits
        for (int i = 0; i < parityCount; i++) {

            int parityPosition = 1 << i;
            int count = 0;

            for (int j = 1; j <= totalLength; j++) {
                if ((j & parityPosition) != 0 && code[j] == '1') {
                    count++;
                }
            }

            // Set parity bit to make the number of 1s even
            code[parityPosition] = (count % 2 == 0) ? '0' : '1';
        }

        return new String(code, 1, totalLength);
    }

    // Detect and correct a single-bit error
    static String decode(String receivedCode, int dataLength) {

        char[] code = new char[receivedCode.length() + 1];

        for (int i = 1; i < code.length; i++) {
            code[i] = receivedCode.charAt(i - 1);
        }

        int totalLength = receivedCode.length();
        int parityCount = getParityCount(dataLength);
        int errorPosition = 0;

        // Calculate syndrome to find the error position
        for (int i = 0; i < parityCount; i++) {

            int parityPosition = 1 << i;
            int count = 0;

            for (int j = 1; j <= totalLength; j++) {
                if ((j & parityPosition) != 0 && code[j] == '1') {
                    count++;
                }
            }

            // A failed parity check sets the corresponding syndrome bit
            if (count % 2 != 0) {
                errorPosition += parityPosition;
            }
        }

        System.out.println("\nError position: " + errorPosition);

        // Correct the bit if the syndrome identifies a valid position
        if (errorPosition > 0 && errorPosition <= totalLength) {
            code[errorPosition] =
                    (code[errorPosition] == '0') ? '1' : '0';

            System.out.println("Single-bit error corrected.");
        } else if (errorPosition == 0) {
            System.out.println("No error detected.");
        } else {
            System.out.println("Invalid error position. Cannot correct.");
        }

        // Extract original data bits
        StringBuilder originalData = new StringBuilder();

        for (int i = 1; i <= totalLength; i++) {
            if (!isParityPosition(i)) {
                originalData.append(code[i]);
            }
        }

        return originalData.toString();
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // Accept only 7-bit or 8-bit binary ASCII data
        System.out.print("Enter 7-bit or 8-bit ASCII binary data: ");
        String data = sc.nextLine().trim();

        if ((data.length() != 7 && data.length() != 8)
                || !isBinary(data)) {
            System.out.println("Invalid input! Enter exactly 7 or 8 binary bits.");
            sc.close();
            return;
        }

        // Generate Hamming code
        String encodedCode = encode(data);

        System.out.println("\nOriginal data : " + data);
        System.out.println("Encoded code  : " + encodedCode);

        // Simulate a transmission error
        System.out.print("\nEnter bit position to change (0 for no error): ");

        if (!sc.hasNextInt()) {
            System.out.println("Invalid input! Enter a number.");
            sc.close();
            return;
        }

        int errorPosition = sc.nextInt();

        if (errorPosition < 0 || errorPosition > encodedCode.length()) {
            System.out.println("Invalid position!");
            sc.close();
            return;
        }

        char[] received = encodedCode.toCharArray();

        // Flip the selected bit
        if (errorPosition != 0) {
            int index = errorPosition - 1;
            received[index] = (received[index] == '0') ? '1' : '0';
        }

        String receivedCode = new String(received);

        System.out.println("\nReceived code : " + receivedCode);

        // Detect and correct the error
        String correctedData = decode(receivedCode, data.length());

        System.out.println("Corrected data: " + correctedData);

        sc.close();
    }
}

/*
TEST CASES:

1. 8-bit input: 01000001, error position: 0
   Expected: No error detected.

2. 8-bit input: 01000001, error position: 3
   Expected: Error at position 3, corrected data: 01000001.

3. 7-bit input: 1000001, error position: 5
   Expected: Error at position 5, corrected data: 1000001.

4. 7-bit input: 1000001, error position: 0
   Expected: No error detected.

5. Input: 01001
   Expected: Invalid input.

6. Input: 0100000A
   Expected: Invalid input.

7. Input: empty
   Expected: Invalid input.

8. Error position: -1
   Expected: Invalid position.

9. Error position: greater than codeword length
   Expected: Invalid position.

10. Error position: abc
    Expected: Invalid input.

11. Two-bit transmission error
    Expected: Basic Hamming code cannot reliably detect or correct
    all two-bit errors. It may incorrectly identify a bit to flip.
*/
