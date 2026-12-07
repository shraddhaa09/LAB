
import java.io.*;
import java.net.*;

public class TrigonometryServer {

    public static void main(String[] args) {

        int port = 5003;

        try {
            // Create server socket
            ServerSocket serverSocket = new ServerSocket(port);

            System.out.println("Trigonometry Server started...");
            System.out.println("Waiting for client...");

            // Accept client connection
            Socket socket = serverSocket.accept();

            System.out.println("Client connected!");

            // Receive data from the client
            DataInputStream input =
                new DataInputStream(socket.getInputStream());

            // Send response to the client
            DataOutputStream output =
                new DataOutputStream(socket.getOutputStream());

            // Read operation and angle
            String operation = input.readUTF();
            double degree = input.readDouble();

            double radians = Math.toRadians(degree);
            double result = 0;
            String message = "";

            // Perform the selected trigonometric operation
            switch (operation) {

                case "sin":
                    result = Math.sin(radians);
                    break;

                case "cos":
                    result = Math.cos(radians);
                    break;

                case "tan":

                    // Tangent is undefined at 90 + 180k degrees
                    double normalizedAngle = degree % 180;

                    if (Math.abs(normalizedAngle) == 90) {
                        message = "Error: Tangent is undefined at this angle!";
                    } else {
                        result = Math.tan(radians);
                    }
                    break;

                default:
                    message = "Error: Invalid operation!";
            }

            // Prepare the response
            if (message.isEmpty()) {
                if (Double.isNaN(result) ||
                    Double.isInfinite(result)) {
                    message = "Error: Result is not finite!";
                } else {
                    message = "Result: " + result;
                }
            }

            // Send result to the client
            output.writeUTF(message);
            output.flush();

            System.out.println("Calculation completed.");
            System.out.println(message);

            // Close connection
            socket.close();
            serverSocket.close();

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}

/*
TEST CASES:

1. sin, 30 degrees  -> Result: 0.5
2. cos, 60 degrees  -> Result: 0.5
3. tan, 45 degrees  -> Approximately 1.0
4. sin, 90 degrees  -> Approximately 1.0
5. cos, 180 degrees -> -1.0
6. tan, 90 degrees  -> Tangent undefined error
7. tan, 270 degrees -> Tangent undefined error
8. sin, -30 degrees -> Approximately -0.5
9. sin, 390 degrees -> Approximately 0.5
10. Invalid operation -> Invalid operation error
*/
