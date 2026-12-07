
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.Scanner;

public class VideoClient {

    public static void main(String[] args) {

        String serverIP = "127.0.0.1";
        int port = 5005;

        long maxFileSize = 100 * 1024 * 1024; // Maximum 100 MB

        Scanner scanner = new Scanner(System.in);

        try {
            // Read video file path
            System.out.print("Enter video file path: ");
            String fileName = scanner.nextLine().trim();

            Path filePath = Paths.get(fileName);

            // Check whether file exists
            if (!Files.exists(filePath) ||
                !Files.isRegularFile(filePath)) {

                System.out.println("Video file not found!");
                return;
            }

            // Get the actual file name
            String name = filePath.getFileName().toString();
            String lowerName = name.toLowerCase();

            // Validate video extension
            if (!(lowerName.endsWith(".mp4") ||
                  lowerName.endsWith(".mkv") ||
                  lowerName.endsWith(".avi") ||
                  lowerName.endsWith(".mov") ||
                  lowerName.endsWith(".webm"))) {

                System.out.println("Unsupported video format!");
                return;
            }

            // Read video file size
            long fileSize = Files.size(filePath);

            if (fileSize > maxFileSize) {
                System.out.println("File exceeds 100 MB!");
                return;
            }

            // Connect to the video server
            Socket socket = new Socket(serverIP, port);

            System.out.println("Connected to Video Server!");

            // Create input and output streams
            DataOutputStream output =
                new DataOutputStream(socket.getOutputStream());

            DataInputStream input =
                new DataInputStream(socket.getInputStream());

            // Send video file name and size
            output.writeUTF(name);
            output.writeLong(fileSize);
            output.flush();

            // Wait for server permission
            String response = input.readUTF();

            if (!response.equals("READY")) {
                System.out.println(response);
                socket.close();
                return;
            }

            System.out.println("Sending video file...");

            // Read and send video in binary chunks
            try (InputStream fileInput =
                     Files.newInputStream(filePath)) {

                byte[] buffer = new byte[4096];
                int bytesRead;

                while ((bytesRead = fileInput.read(buffer)) != -1) {

                    // Send each chunk to server
                    output.write(buffer, 0, bytesRead);
                }

                output.flush();
            }

            // Receive final server confirmation
            String result = input.readUTF();

            System.out.println(result);

            // Close socket
            socket.close();

        } catch (ConnectException e) {
            System.out.println("Video Server is not running!");

        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());

        } finally {
            scanner.close();
        }
    }
}

/*
TEST CASES:

1. Existing sample.mp4 -> Successful transfer
2. Existing sample.mkv -> Successful transfer
3. Existing sample.avi -> Successful transfer
4. Empty video file -> Successful transfer
5. Missing file -> Video file not found
6. document.pdf -> Unsupported video format
7. File larger than 100 MB -> Rejected
8. Server not running -> Connection error
9. File path containing spaces -> Should work
10. Existing destination filename -> Server rejects overwrite
*/
