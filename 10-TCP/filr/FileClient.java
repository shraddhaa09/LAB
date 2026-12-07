
import java.net.*;
import java.io.*;
import java.nio.file.*;
import java.util.Scanner;

public class FileClient {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int port = 5001;
        long maxFileSize = 100L * 1024 * 1024;

        // Read the server's IP address.
        System.out.print("Enter server IP address: ");
        String serverIP = sc.nextLine().trim();

        // Read the file path.
        System.out.print("Enter file path: ");
        String fileName = sc.nextLine().trim();

        Path filePath = Paths.get(fileName);

        // Check whether the file exists.
        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            System.out.println("File does not exist.");
            return;
        }

        try {
            // Read the actual file name and its size.
            String actualFileName = filePath.getFileName().toString();
            long fileSize = Files.size(filePath);

            // Check the file size before sending.
            if (fileSize > maxFileSize) {
                System.out.println("File size cannot exceed 100 MB.");
                return;
            }

            // Connect to the server.
            Socket socket = new Socket(serverIP, port);

            System.out.println("Connected to file server.");

            DataOutputStream output = new DataOutputStream(
                    socket.getOutputStream());

            DataInputStream input = new DataInputStream(
                    socket.getInputStream());

            // Send the file name and size first.
            output.writeUTF(actualFileName);
            output.writeLong(fileSize);
            output.flush();

            // Wait for the server's permission to send the file.
            String response = input.readUTF();

            if (!response.equals("READY")) {
                System.out.println(response);
                socket.close();
                return;
            }

            System.out.println("Sending file: " + actualFileName);

            byte[] buffer = new byte[4096];
            long totalSent = 0;

            // Read the file and send it in small chunks.
            try (InputStream fileInput = Files.newInputStream(filePath)) {

                int bytesRead;

                while ((bytesRead = fileInput.read(buffer)) != -1) {

                    output.write(buffer, 0, bytesRead);

                    totalSent += bytesRead;
                }
            }

            output.flush();

            System.out.println("Bytes sent: " + totalSent);

            // Receive the server's final confirmation.
            String finalResponse = input.readUTF();

            if (finalResponse.equals("SUCCESS")) {
                System.out.println("File transferred successfully!");
            } else {
                System.out.println("Transfer failed: " + finalResponse);
            }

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

TEST 1: Existing text file
Server IP: 127.0.0.1
File: sample.txt
Expected: File transferred successfully.

TEST 2: Existing PDF
File: notes.pdf
Expected: PDF transferred successfully.

TEST 3: Existing image
File: photo.jpg
Expected: Image transferred successfully.

TEST 4: Empty file
Expected: Empty file transferred successfully.

TEST 5: File does not exist
File: missing.txt
Expected: File does not exist message.

TEST 6: Invalid server IP
Expected: Invalid server IP message.

TEST 7: Server not running
Expected: Connection error.

TEST 8: File larger than 100 MB
Expected: Client rejects the file.

TEST 9: File already exists at receiver
Expected: Server rejects the transfer.

TEST 10: File path contains spaces
File: C:\CN Lab\My Notes.txt
Expected: File path is accepted if it exists.

=======================================================
*/
