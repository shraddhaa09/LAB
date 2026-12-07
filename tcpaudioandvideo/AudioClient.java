
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.Scanner;

public class AudioClient {

    public static void main(String[] args) {

        String serverIP = "127.0.0.1";
        int port = 5004;

        long maxFileSize = 100 * 1024 * 1024;

        Scanner scanner = new Scanner(System.in);

        try {
            // Read audio file path
            System.out.print("Enter audio file path: ");
            String fileName = scanner.nextLine().trim();

            Path filePath = Paths.get(fileName);

            // Check whether the file exists
            if (!Files.exists(filePath) ||
                !Files.isRegularFile(filePath)) {

                System.out.println("Audio file not found!");
                return;
            }

            // Check supported audio extensions
            String name = filePath.getFileName().toString();
            String lowerName = name.toLowerCase();

            if (!(lowerName.endsWith(".mp3") ||
                  lowerName.endsWith(".wav") ||
                  lowerName.endsWith(".aac") ||
                  lowerName.endsWith(".m4a") ||
                  lowerName.endsWith(".ogg"))) {

                System.out.println("Unsupported audio format!");
                return;
            }

            // Read file size
            long fileSize = Files.size(filePath);

            if (fileSize > maxFileSize) {
                System.out.println("File exceeds 100 MB!");
                return;
            }

            // Connect to the audio server
            Socket socket = new Socket(serverIP, port);

            System.out.println("Connected to Audio Server!");

            DataOutputStream output =
                new DataOutputStream(socket.getOutputStream());

            DataInputStream input =
                new DataInputStream(socket.getInputStream());

            // Send file name and size
            output.writeUTF(name);
            output.writeLong(fileSize);
            output.flush();

            // Wait until server is ready
            String response = input.readUTF();

            if (!response.equals("READY")) {
                System.out.println(response);
                socket.close();
                return;
            }

            System.out.println("Sending audio file...");

            // Send the audio file as binary data
            try (InputStream fileInput =
                     Files.newInputStream(filePath)) {

                byte[] buffer = new byte[4096];
                int bytesRead;

                while ((bytesRead = fileInput.read(buffer)) != -1) {
                    output.write(buffer, 0, bytesRead);
                }

                output.flush();
            }

            // Receive final confirmation
            String result = input.readUTF();

            System.out.println(result);

            socket.close();

        } catch (ConnectException e) {
            System.out.println("Audio Server is not running!");
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}

/*
TEST CASES:

1. Existing song.mp3 -> Transfer successfully
2. Existing music.wav -> Transfer successfully
3. Empty audio file -> Transfer successfully
4. Missing file -> Audio file not found
5. notes.txt -> Unsupported audio format
6. File above 100 MB -> Reject transfer
7. Server not running -> Audio Server is not running
8. File path containing spaces -> Should work
9. Server rejects existing destination file -> Display server error
*/
