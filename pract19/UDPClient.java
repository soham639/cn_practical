
import java.net.*;
import java.io.*;

public class UDPClient {

    public static void main(String[] args) {

        try {
            DatagramSocket socket = new DatagramSocket();

            InetAddress serverAddress =
                InetAddress.getByName("localhost");

            BufferedReader keyboard = new BufferedReader(
                new InputStreamReader(System.in)
            );

            System.out.print("Enter your name: ");
            String name = keyboard.readLine();

            // Register with the server
            sendMessage(socket, serverAddress, "JOIN:" + name);

            System.out.println("Connected to UDP Chat!");
            System.out.println("Type messages (type exit to leave):");

            // Thread 1: Receive messages
            Thread receiveThread = new Thread(() -> {

                try {
                    while (!socket.isClosed()) {

                        byte[] buffer = new byte[1024];

                        DatagramPacket packet =
                            new DatagramPacket(buffer, buffer.length);

                        socket.receive(packet);

                        String message = new String(
                            packet.getData(),
                            0,
                            packet.getLength()
                        );

                        System.out.println("\n" + message);
                    }

                } catch (Exception e) {
                    if (!socket.isClosed()) {
                        System.out.println("Receiving stopped.");
                    }
                }
            });

            receiveThread.setDaemon(true);
            receiveThread.start();

            // Thread 2: Send messages
            String message;

            while ((message = keyboard.readLine()) != null) {

                if (message.equalsIgnoreCase("exit")) {

                    sendMessage(
                        socket,
                        serverAddress,
                        "EXIT:" + name
                    );

                    break;
                }

                sendMessage(
                    socket,
                    serverAddress,
                    "MSG:" + name + ": " + message
                );
            }

            socket.close();

            System.out.println("Disconnected from chat.");

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    static void sendMessage(
            DatagramSocket socket,
            InetAddress address,
            String message) throws IOException {

        byte[] data = message.getBytes();

        DatagramPacket packet = new DatagramPacket(
            data,
            data.length,
            address,
            5020
        );

        socket.send(packet);
    }
}
