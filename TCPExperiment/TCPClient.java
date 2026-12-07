
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class TCPClient {

    public static void main(String[] args) throws Exception {

        Socket socket = new Socket("localhost", 5000);

        System.out.println("Connected to server!");

        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true
        );

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.print("Enter message: ");
            String message = sc.nextLine();

            out.println(message);

            if (message.equalsIgnoreCase("exit")) {
                break;
            }
        }

        sc.close();
        out.close();
        socket.close();
    }
}
