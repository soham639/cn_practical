
import java.io.*;
import java.net.*;

public class TCPServer {

    public static void main(String[] args) {

        try {
            ServerSocket server = new ServerSocket(5017);

            System.out.println("TCP Server waiting for client...");

            Socket socket = server.accept();

            System.out.println("Client connected!");

            BufferedReader input = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            String message = input.readLine();

            System.out.println("Received from client: " + message);

            PrintWriter output = new PrintWriter(
                socket.getOutputStream(), true
            );

            output.println("Message received successfully!");

            socket.close();
            server.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
