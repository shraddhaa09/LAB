
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class HelloClient {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int port = 5000;

        // Read the server's IP address.
        System.out.print("Enter server IP address: ");
        String serverIP = sc.nextLine().trim();

        // Read the greeting.
        System.out.print("Enter your message: ");
        String message = sc.nextLine();

        // Reject an empty greeting.
        if (message.trim().isEmpty()) {
            System.out.println("Message cannot be empty.");
            return;
        }

        try {
            // Connect to the server.
            Socket socket = new Socket(serverIP, port);

            System.out.println("Connected to server!");

            // Create input and output streams.
            DataOutputStream output = new DataOutputStream(
                    socket.getOutputStream());

            DataInputStream input = new DataInputStream(
                    socket.getInputStream());

            // Send the greeting to the server.
            output.writeUTF(message);
            output.flush();

            System.out.println("Message sent.");

            // Receive the server's reply.
            String reply = input.readUTF();

            System.out.println("Server says: " + reply);

            // Close the connection.
            socket.close();

        } catch (UnknownHostException e) {
            System.out.println("Invalid server IP address.");

        } catch (ConnectException e) {
            System.out.println("Server is not running.");

        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }
}

/*
====================== TEST CASES ======================

TEST 1:
Server IP: 127.0.0.1
Message: Hello Server!
Expected: Receives server greeting.

TEST 2:
Server IP: 127.0.0.1
Message: Hi!
Expected: Receives server greeting.

TEST 3:
Message: Empty
Expected: Client rejects empty message.

TEST 4:
Server is not running
Expected: Connection error is displayed.

TEST 5:
Invalid server IP
Expected: Invalid IP address message.

TEST 6:
Wrong server IP on another computer
Expected: Connection failure or timeout.

=======================================================
*/
