
import java.net.*;
import java.io.*;

public class TCPClient {

    public static void main(String[] args) {

        try {
            Socket socket = new Socket("localhost", 5019);

            System.out.println("Connected to Chat Server!");
            System.out.println("Type messages (type exit to leave):");

            BufferedReader input = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            PrintWriter output = new PrintWriter(
                socket.getOutputStream(), true
            );

            // Thread 1: Receive messages from server
            Thread receiveThread = new Thread(() -> {

                try {
                    String message;

                    while ((message = input.readLine()) != null) {
                        System.out.println("\n" + message);
                    }

                } catch (Exception e) {
                    System.out.println("Disconnected from server.");
                }
            });

            // Thread 2: Send messages to server
            Thread sendThread = new Thread(() -> {

                try {
                    BufferedReader keyboard = new BufferedReader(
                        new InputStreamReader(System.in)
                    );

                    String message;

                    while ((message = keyboard.readLine()) != null) {

                        output.println(message);

                        if (message.equalsIgnoreCase("exit")) {
                            break;
                        }
                    }

                    socket.close();

                } catch (Exception e) {
                    System.out.println("Connection closed.");
                }
            });

            receiveThread.start();
            sendThread.start();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
