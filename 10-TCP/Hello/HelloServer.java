
import java.net.*;
import java.io.*;

public class HelloServer {

    public static void main(String[] args) {

        int port = 5000;

        try {
            // Create a server socket that waits on port 5000.
            ServerSocket serverSocket = new ServerSocket(port);

            System.out.println("Server waiting for client...");

            // Accept the client's connection.
            Socket socket = serverSocket.accept();

            System.out.println("Client connected!");

            // Create input and output streams.
            DataInputStream input = new DataInputStream(
                    socket.getInputStream());

            DataOutputStream output = new DataOutputStream(
                    socket.getOutputStream());

            // Receive the client's greeting.
            String message = input.readUTF();

            if (message.trim().isEmpty()) {
                System.out.println("Empty message received.");
                output.writeUTF("Please send a valid greeting.");
            } else {
                System.out.println("Client says: " + message);

                // Send a greeting back to the client.
                output.writeUTF("Hello Client! Nice to meet you.");
            }

            output.flush();

            System.out.println("Reply sent.");

            // Close the connection and server socket.
            socket.close();
            serverSocket.close();

        } catch (BindException e) {
            System.out.println("Port 5000 is already in use.");

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}

/*
====================== TEST CASES ======================

TEST 1:
Client message: Hello Server!
Expected: Server receives the greeting and replies.

TEST 2:
Client message: Hi!
Expected: Server receives Hi! and replies.

TEST 3:
Client message: Empty message
Expected: Server sends a request for a valid greeting.

TEST 4:
Client not started
Expected: Server waits for the connection.

TEST 5:
Client disconnects unexpectedly
Expected: Server handles the connection error.

TEST 6:
Port 5000 already occupied
Expected: Display port already in use.

=======================================================
*/
