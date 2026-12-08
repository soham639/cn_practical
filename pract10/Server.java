
import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(5000);

        System.out.println("Server Waiting for Client");

        Socket socket = server.accept();

        System.out.println("Client connected!");

        // Send Hello Message
        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true);

        out.println("Hello Client");

        // Receive Hello Message
        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream())
        );

        String message = in.readLine();

        System.out.println("Client says: " + message);

        // Receive file
        DataInputStream dis =
            new DataInputStream(socket.getInputStream());

        FileOutputStream fos =
            new FileOutputStream("received.txt");

        byte[] buffer = new byte[4096];
        int bytesRead;

        while ((bytesRead = dis.read(buffer)) != -1) {
            fos.write(buffer, 0, bytesRead);
        }

        fos.close();

        System.out.println("File Received Successfully");

        socket.close();
        server.close();
    }
}
