
import java.io.*;
import java.net.*;

public class ArithmeticServer {

    public static void main(String[] args) {

        int port = 5002;

        try {
            // Create server socket and wait for a client
            ServerSocket serverSocket = new ServerSocket(port);

            System.out.println("Arithmetic Server started...");
            System.out.println("Waiting for client...");

            // Accept the client's connection
            Socket socket = serverSocket.accept();

            System.out.println("Client connected!");

            // Receive data from the client
            DataInputStream input =
                new DataInputStream(socket.getInputStream());

            // Send result to the client
            DataOutputStream output =
                new DataOutputStream(socket.getOutputStream());

            // Read the operator and two numbers
            String operator = input.readUTF();
            double number1 = input.readDouble();
            double number2 = input.readDouble();

            double result = 0;
            String message = "";

            // Perform the selected arithmetic operation
            switch (operator) {

                case "+":
                    result = number1 + number2;
                    break;

                case "-":
                    result = number1 - number2;
                    break;

                case "*":
                    result = number1 * number2;
                    break;

                case "/":
                    if (number2 == 0) {
                        message = "Error: Division by zero!";
                    } else {
                        result = number1 / number2;
                    }
                    break;

                case "%":
                    if (number2 == 0) {
                        message = "Error: Modulus by zero!";
                    } else {
                        result = number1 % number2;
                    }
                    break;

                default:
                    message = "Error: Invalid operator!";
            }

            // Reject results that overflow to infinity or become NaN
            if (message.isEmpty()) {
                if (Double.isNaN(result) ||
                    Double.isInfinite(result)) {
                    message = "Error: Result is not finite!";
                } else {
                    message = "Result: " + result;
                }
            }

            // Send the result or error message to the client
            output.writeUTF(message);
            output.flush();

            System.out.println("Calculation completed.");
            System.out.println(message);

            // Close the connection
            socket.close();
            serverSocket.close();

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}

/*
TEST CASES:

1. 10 + 5       -> Result: 15.0
2. 10 - 20      -> Result: -10.0
3. 5 * 4        -> Result: 20.0
4. 20 / 4       -> Result: 5.0
5. 10 / 0       -> Error: Division by zero!
6. 10 % 3       -> Result: 1.0
7. 10 % 0       -> Error: Modulus by zero!
8. Invalid operator -> Error: Invalid operator!
9. Very large inputs causing overflow -> Error: Result is not finite!

Note: The client also validates numeric input before sending it.
*/
