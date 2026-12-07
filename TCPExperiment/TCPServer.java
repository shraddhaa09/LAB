
import java.net.*;
import java.io.*;

public class TCPServer {

    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(5000);

        System.out.println("Server is waiting for client...");

        Socket socket = server.accept();

        System.out.println("Client connected!");

        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream())
        );

        String message;

        while ((message = in.readLine()) != null) {

            if (message.equalsIgnoreCase("exit")) {
                System.out.println("Client disconnected.");
                break;
            }

            System.out.println("Received: " + message);
        }

        in.close();
        socket.close();
        server.close();
    }
}
