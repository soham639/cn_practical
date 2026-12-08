
import java.net.*;
import java.io.*;

public class ClientHandler implements Runnable {

    private Socket socket;
    private PrintWriter output;
    private BufferedReader input;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {

        try {
            input = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            output = new PrintWriter(
                socket.getOutputStream(), true
            );

            // Add this client to the server's client list
            TCPServer.clients.add(output);

            output.println("Welcome to TCP Group Chat!");

            String message;

            while ((message = input.readLine()) != null) {

                if (message.equalsIgnoreCase("exit")) {
                    break;
                }

                System.out.println("Received: " + message);

                // Broadcast message to all connected clients
                TCPServer.broadcast(message);
            }

        } catch (Exception e) {
            System.out.println("Client disconnected.");
        } finally {

            try {
                TCPServer.clients.remove(output);
                socket.close();
            } catch (Exception e) {
                System.out.println(e);
            }

            System.out.println("A client has left the chat.");
        }
    }
}
