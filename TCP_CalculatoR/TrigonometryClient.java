
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TrigonometryClient {

    public static void main(String[] args) {

        String serverIP = "127.0.0.1";
        int port = 5003;

        Scanner scanner = new Scanner(System.in);

        try {
            // Connect to the trigonometry server
            Socket socket = new Socket(serverIP, port);

            System.out.println("Connected to Trigonometry Server!");

            // Create input and output streams
            DataOutputStream output =
                new DataOutputStream(socket.getOutputStream());

            DataInputStream input =
                new DataInputStream(socket.getInputStream());

            // Read the trigonometric operation
            System.out.print("Enter operation (sin, cos, tan): ");
            String operation = scanner.nextLine().trim().toLowerCase();

            // Validate the operation
            if (!operation.equals("sin") &&
                !operation.equals("cos") &&
                !operation.equals("tan")) {

                System.out.println("Invalid operation!");
                socket.close();
                return;
            }

            // Read angle in degrees
            System.out.print("Enter angle in degrees: ");
            String angleInput = scanner.nextLine().trim();

            double degree;

            // Convert and validate the angle
            try {
                degree = Double.parseDouble(angleInput);

                if (!Double.isFinite(degree)) {
                    System.out.println("Enter a finite angle!");
                    socket.close();
                    return;
                }

            } catch (NumberFormatException e) {
                System.out.println("Invalid angle entered!");
                socket.close();
                return;
            }

            // Send operation and angle to server
            output.writeUTF(operation);
            output.writeDouble(degree);
            output.flush();

            // Receive result from server
            String result = input.readUTF();

            System.out.println("\nServer Response: " + result);

            // Close connection
            socket.close();

        } catch (ConnectException e) {
            System.out.println("Server is not running!");
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }

        scanner.close();
    }
}

/*
TEST CASES:

1. sin, 30  -> 0.5
2. cos, 60  -> 0.5
3. tan, 45  -> Approximately 1.0
4. sin, 90  -> Approximately 1.0
5. cos, 180 -> -1.0
6. tan, 90  -> Tangent undefined error
7. tan, 270 -> Tangent undefined error
8. sin, -30 -> Approximately -0.5
9. sin, 390 -> Approximately 0.5
10. Operation xyz -> Invalid operation
11. Angle abc -> Invalid angle
12. Angle Infinity -> Enter a finite angle
*/
