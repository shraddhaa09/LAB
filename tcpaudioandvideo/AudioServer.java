
import java.io.*;
import java.net.*;
import java.nio.file.*;

public class AudioServer {

    public static void main(String[] args) {

        int port = 5004;
        long maxFileSize = 100 * 1024 * 1024; // 100 MB

        try {
            // Start the server
            ServerSocket serverSocket = new ServerSocket(port);

            System.out.println("Audio Server started...");
            System.out.println("Waiting for client...");

            // Accept client connection
            Socket socket = serverSocket.accept();

            System.out.println("Client connected!");

            // Receive file details
            DataInputStream input =
                new DataInputStream(socket.getInputStream());

            DataOutputStream output =
                new DataOutputStream(socket.getOutputStream());

            String fileName = input.readUTF();
            long fileSize = input.readLong();

            // Validate the received file name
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

            // Accept only supported audio extensions
            String lowerName = fileName.toLowerCase();

            if (!(lowerName.endsWith(".mp3") ||
                  lowerName.endsWith(".wav") ||
                  lowerName.endsWith(".aac") ||
                  lowerName.endsWith(".m4a") ||
                  lowerName.endsWith(".ogg"))) {

                output.writeUTF("ERROR: Unsupported audio file!");
                output.flush();
                socket.close();
                serverSocket.close();
                return;
            }

            // Create the folder to store received files
            Path folder = Paths.get("received_files");
            Files.createDirectories(folder);

            Path filePath = folder.resolve(fileName);

            // Do not overwrite an existing file
            if (Files.exists(filePath)) {

                output.writeUTF("ERROR: File already exists!");
                output.flush();
                socket.close();
                serverSocket.close();
                return;
            }

            // Tell client that the server is ready
            output.writeUTF("READY");
            output.flush();

            boolean transferComplete = false;

            try {
                // Create a new file without overwriting
                try (OutputStream fileOutput =
                         Files.newOutputStream(filePath,
                             StandardOpenOption.CREATE_NEW)) {

                    byte[] buffer = new byte[4096];
                    long remainingBytes = fileSize;

                    // Receive exactly the announced file size
                    while (remainingBytes > 0) {

                        int bytesToRead =
                            (int) Math.min(buffer.length, remainingBytes);

                        int bytesRead =
                            input.read(buffer, 0, bytesToRead);

                        if (bytesRead == -1) {
                            throw new EOFException("Transfer interrupted!");
                        }

                        fileOutput.write(buffer, 0, bytesRead);
                        remainingBytes -= bytesRead;
                    }
                }

                transferComplete = true;

                output.writeUTF("SUCCESS: Audio file received!");
                output.flush();

                System.out.println("Audio file received: " + fileName);
                System.out.println("File size: " + fileSize + " bytes");
            }
            finally {
                // Remove incomplete files after a failed transfer
                if (!transferComplete) {
                    Files.deleteIfExists(filePath);
                }
            }

            socket.close();
            serverSocket.close();

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}

/*
TEST CASES:

1. Valid song.mp3 -> Transfer successfully
2. Valid sound.wav -> Transfer successfully
3. Empty audio file -> Transfer successfully
4. Missing file on client -> Client displays error
5. Unsupported file such as notes.txt -> Server rejects it
6. File larger than 100 MB -> Server rejects it
7. Existing destination filename -> Server refuses overwrite
8. Invalid filename/path -> Server rejects it
9. Client disconnects during transfer -> Incomplete file is deleted
10. Server unavailable -> Client displays connection error
*/
