
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ArithmeticClient {

    public static void main(String[] args) {

        String serverIP = "127.0.0.1";
        int port = 5002;

        Scanner scanner = new Scanner(System.in);

        try {
            // Connect to the arithmetic server
            Socket socket = new Socket(serverIP, port);

            System.out.println("Connected to Arithmetic Server!");

            // Create input and output streams
            DataOutputStream output =
                new DataOutputStream(socket.getOutputStream());

            DataInputStream input =
                new DataInputStream(socket.getInputStream());

            // Read the operator
            System.out.print("Enter operator (+, -, *, /, %): ");
            String operator = scanner.nextLine().trim();

            // Validate the operator
            if (!operator.equals("+") &&
                !operator.equals("-") &&
                !operator.equals("*") &&
                !operator.equals("/") &&
                !operator.equals("%")) {

                System.out.println("Invalid operator!");
                socket.close();
                return;
            }

            // Read the first number
            System.out.print("Enter first number: ");
            String firstInput = scanner.nextLine().trim();

            // Read the second number
            System.out.print("Enter second number: ");
            String secondInput = scanner.nextLine().trim();

            double number1;
            double number2;

            // Convert and validate both numbers
            try {
                number1 = Double.parseDouble(firstInput);
                number2 = Double.parseDouble(secondInput);

                if (!Double.isFinite(number1) ||
                    !Double.isFinite(number2)) {
                    System.out.println("Enter finite numbers only!");
                    socket.close();
                    return;
                }

            } catch (NumberFormatException e) {
                System.out.println("Invalid number entered!");
                socket.close();
                return;
            }

            // Send the operator and numbers to the server
            output.writeUTF(operator);
            output.writeDouble(number1);
            output.writeDouble(number2);
            output.flush();

            // Receive the calculation result
            String result = input.readUTF();

            System.out.println("\nServer Response: " + result);

            // Close the connection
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

1. Operator +, numbers 10 and 5 -> 15.0
2. Operator -, numbers 10 and 20 -> -10.0
3. Operator *, numbers 5 and 4 -> 20.0
4. Operator /, numbers 20 and 4 -> 5.0
5. Operator /, numbers 10 and 0 -> Division by zero error
6. Operator %, numbers 10 and 3 -> 1.0
7. Operator &, numbers 10 and 5 -> Invalid operator
8. Number abc -> Invalid number
9. Number NaN -> Enter finite numbers only
10. Server unavailable -> Server is not running
*/
