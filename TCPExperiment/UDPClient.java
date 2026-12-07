
import java.net.*;
import java.io.*;

public class UDPClient {
    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket();

        InetAddress address =
            InetAddress.getByName("localhost");

        FileInputStream file =
            new FileInputStream("sample.txt");

        byte[] buffer = new byte[1024];
        int bytes;

        while ((bytes = file.read(buffer)) != -1) {

            DatagramPacket packet =
                new DatagramPacket(
                    buffer, bytes, address, 5000);

            socket.send(packet);
        }

        byte[] end = "END".getBytes();

        DatagramPacket packet =
            new DatagramPacket(
                end, end.length, address, 5000);

        socket.send(packet);

        System.out.println("File sent successfully!");

        file.close();
        socket.close();
    }
}
