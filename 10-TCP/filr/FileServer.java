
import java.net.*;
import java.io.*;
import java.nio.file.*;

public class FileServer {

    public static void main(String[] args) {

        int port = 5001;
        long maxFileSize = 100L * 1024 * 1024; // Maximum 100 MB

        try {
            // Start the server on port 5001.
            ServerSocket serverSocket = new ServerSocket(port);

            System.out.println("File server waiting for client...");

            // Accept the client's connection.
            Socket socket = serverSocket.accept();

            System.out.println("Client connected!");

            DataInputStream input = new DataInputStream(
                    socket.getInputStream());

            DataOutputStream output = new DataOutputStream(
                    socket.getOutputStream());

            // Receive the file name and file size.
            String fileName = input.readUTF();
            long fileSize = input.readLong();

            // Check that the received file name is safe.
            if (fileName.isEmpty() ||
                    !Paths.get(fileName).getFileName().toString().equals(fileName)) {

                output.writeUTF("ERROR: Invalid file name.");
                output.flush();

                socket.close();
                serverSocket.close();
                return;
            }

            // Check the file size.
            if (fileSize < 0 || fileSize > maxFileSize) {

                output.writeUTF("ERROR: Invalid file size.");
                output.flush();

                socket.close();
                serverSocket.close();
                return;
            }

            // Create the folder for received files.
            Path folder = Paths.get("received_files");
            Files.createDirectories(folder);

            // Create the destination file path.
            Path filePath = folder.resolve(fileName);

            // Do not overwrite an existing file.
            if (Files.exists(filePath)) {

                output.writeUTF("ERROR: File already exists.");
                output.flush();

                socket.close();
                serverSocket.close();
                return;
            }

            // Tell the client that the server is ready.
            output.writeUTF("READY");
            output.flush();

            System.out.println("Receiving file: " + fileName);
            System.out.println("File size: " + fileSize + " bytes");

            long remainingBytes = fileSize;
            byte[] buffer = new byte[4096];

            boolean transferComplete = false;

            // Receive exactly the announced number of bytes.
            try (OutputStream fileOutput =
                    Files.newOutputStream(filePath, StandardOpenOption.CREATE_NEW)) {

                while (remainingBytes > 0) {

                    int bytesToRead = (int) Math.min(
                            buffer.length, remainingBytes);

                    int bytesRead = input.read(buffer, 0, bytesToRead);

                    // Stop if the connection closes before the file is complete.
                    if (bytesRead == -1) {
                        throw new EOFException("Connection ended early.");
                    }

                    fileOutput.write(buffer, 0, bytesRead);

                    remainingBytes -= bytesRead;
                }

                transferComplete = true;

            } finally {

                // Delete an incomplete file if transfer fails.
                if (!transferComplete) {
                    Files.deleteIfExists(filePath);
                }
            }

            // Confirm successful transfer.
            output.writeUTF("SUCCESS");
            output.flush();

            System.out.println("File received successfully!");
            System.out.println("Saved at: " + filePath.toAbsolutePath());

            socket.close();
            serverSocket.close();

        } catch (BindException e) {
            System.out.println("Port 5001 is already in use.");

        } catch (EOFException e) {
            System.out.println("File transfer interrupted.");

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}

/*
====================== TEST CASES ======================

TEST 1: Normal text file
File: sample.txt
Expected: File received successfully.

TEST 2: Image file
File: photo.jpg
Expected: Image transferred without changing bytes.

TEST 3: PDF file
File: notes.pdf
Expected: PDF transferred successfully.

TEST 4: Empty file
File size: 0 bytes
Expected: Empty file transferred successfully.

TEST 5: Large file
File size: 10 MB
Expected: File transferred in multiple chunks.

TEST 6: Invalid file name
Expected: Server rejects unsafe file names.

TEST 7: Negative file size
Expected: Server rejects the transfer.

TEST 8: File size above 100 MB
Expected: Server rejects the transfer.

TEST 9: File already exists
Expected: Server does not overwrite the old file.

TEST 10: Connection interrupted
Expected: Incomplete file is deleted.

TEST 11: Client not started
Expected: Server waits for a connection.

TEST 12: Port already occupied
Expected: Display port already in use.

=======================================================
*/
