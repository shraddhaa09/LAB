
import java.net.*;
import java.io.*;

public class UDPServer {
    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(5000);

        FileOutputStream file =
            new FileOutputStream("received.txt");

        byte[] buffer = new byte[1024];

        System.out.println("Server waiting...");

        while (true) {

            DatagramPacket packet =
                new DatagramPacket(buffer, buffer.length);

            socket.receive(packet);

            String message = new String(
                packet.getData(), 0, packet.getLength());

            if (message.equals("END")) {
                break;
            }

            file.write(
                packet.getData(), 0, packet.getLength());
        }

        file.close();
        socket.close();

        System.out.println("File received successfully!");
    }
}
