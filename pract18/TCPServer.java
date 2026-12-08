
import java.net.*;
import java.io.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class TCPServer {

    static CopyOnWriteArrayList<PrintWriter> clients =
            new CopyOnWriteArrayList<>();

    public static void broadcast(String message) {

        for (PrintWriter writer : clients) {
            writer.println(message);
        }
    }

    public static void main(String[] args) {

        try {
            ServerSocket server = new ServerSocket(5019);

            System.out.println("TCP Chat Server started...");
            System.out.println("Waiting for clients...");

            while (true) {

                Socket socket = server.accept();

                System.out.println("New client connected!");

                ClientHandler handler = new ClientHandler(socket);

                Thread thread = new Thread(handler);
                thread.start();
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
