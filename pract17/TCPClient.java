
import java.io.*;
import java.net.*;

public class TCPClient {

    public static void main(String[] args) {

        try {
            Socket socket = new Socket("localhost", 5017);

            System.out.println("Connected to TCP Server!");

            PrintWriter output = new PrintWriter(
                socket.getOutputStream(), true
            );

            BufferedReader input = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            output.println("Hello from TCP Client!");

            String response = input.readLine();

            System.out.println("Server response: " + response);

            socket.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
