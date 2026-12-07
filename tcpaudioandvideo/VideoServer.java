
import java.io.*;
import java.net.*;
import java.nio.file.*;

public class VideoServer {

    public static void main(String[] args) {

        int port = 5005;
        long maxFileSize = 100 * 1024 * 1024; // Maximum 100 MB

        try {
            // Start the server
            ServerSocket serverSocket = new ServerSocket(port);

            System.out.println("Video Server started...");
            System.out.println("Waiting for client...");

            // Accept client connection
            Socket socket = serverSocket.accept();

            System.out.println("Client connected!");

            // Create input and output streams
            DataInputStream input =
                new DataInputStream(socket.getInputStream());

            DataOutputStream output =
                new DataOutputStream(socket.getOutputStream());

            // Receive file name and size
            String fileName = input.readUTF();
            long fileSize = input.readLong();

            // Validate file name to prevent directory traversal
            if (fileName.isEmpty() ||
                !Paths.get(fileName).getFileName().toString().equals(fileName)) {

                output.writeUTF("ERROR: Invalid file name!");
                output.flush();
                socket.close();
                serverSocket.close();
                return;
            }

            // Validate file size
            if (fileSize < 0 || fileSize > maxFileSize) {

                output.writeUTF("ERROR: Invalid file size!");
                output.flush();
                socket.close();
                serverSocket.close();
                return;
            }

            // Check supported video formats
            String lowerName = fileName.toLowerCase();

            if (!(lowerName.endsWith(".mp4") ||
                  lowerName.endsWith(".mkv") ||
                  lowerName.endsWith(".avi") ||
                  lowerName.endsWith(".mov") ||
                  lowerName.endsWith(".webm"))) {

                output.writeUTF("ERROR: Unsupported video format!");
                output.flush();
                socket.close();
                serverSocket.close();
                return;
            }

            // Create folder for received videos
            Path folder = Paths.get("received_files");
            Files.createDirectories(folder);

            Path filePath = folder.resolve(fileName);

            // Prevent overwriting an existing file
            if (Files.exists(filePath)) {

                output.writeUTF("ERROR: File already exists!");
                output.flush();
                socket.close();
                serverSocket.close();
                return;
            }

            // Tell client that server is ready
            output.writeUTF("READY");
            output.flush();

            boolean transferComplete = false;

            try {
                // Create destination file
                try (OutputStream fileOutput =
                         Files.newOutputStream(filePath,
                             StandardOpenOption.CREATE_NEW)) {

                    byte[] buffer = new byte[4096];
                    long remainingBytes = fileSize;

                    // Receive the exact number of file bytes
                    while (remainingBytes > 0) {

                        int bytesToRead =
                            (int) Math.min(buffer.length, remainingBytes);

                        int bytesRead =
                            input.read(buffer, 0, bytesToRead);

                        if (bytesRead == -1) {
                            throw new EOFException("Transfer interrupted!");
                        }

                        // Write received bytes into the video file
                        fileOutput.write(buffer, 0, bytesRead);

                        remainingBytes -= bytesRead;
                    }
                }

                transferComplete = true;

                // Send successful transfer message
                output.writeUTF("SUCCESS: Video file received!");
                output.flush();

                System.out.println("Video file received: " + fileName);
                System.out.println("File size: " + fileSize + " bytes");

            } finally {
                // Delete incomplete file if transfer fails
                if (!transferComplete) {
                    Files.deleteIfExists(filePath);
                }
            }

            // Close connections
            socket.close();
            serverSocket.close();

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}

/*
TEST CASES:

1. sample.mp4 -> Successful transfer
2. sample.mkv -> Successful transfer
3. sample.avi -> Successful transfer
4. Empty video file -> Successful transfer
5. Invalid extension document.pdf -> Rejected
6. File larger than 100 MB -> Rejected
7. Negative file size -> Rejected
8. Existing destination file -> Rejected
9. Invalid file name/path -> Rejected
10. Interrupted transfer -> Incomplete file deleted
*/
