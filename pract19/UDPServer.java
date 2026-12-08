
import java.net.*;
import java.io.*;
import java.util.concurrent.ConcurrentHashMap;

public class UDPServer {

    static ConcurrentHashMap<String, InetSocketAddress> clients =
            new ConcurrentHashMap<>();

    public static void main(String[] args) {

        try {
            DatagramSocket serverSocket = new DatagramSocket(5020);

            System.out.println("UDP Chat Server started...");
            System.out.println("Waiting for clients...");

            byte[] buffer = new byte[1024];

            while (true) {

                DatagramPacket receivePacket =
                    new DatagramPacket(buffer, buffer.length);

                serverSocket.receive(receivePacket);

                String message = new String(
                    receivePacket.getData(),
                    0,
                    receivePacket.getLength()
                );

                InetAddress address = receivePacket.getAddress();
                int port = receivePacket.getPort();

                String clientKey = address.toString() + ":" + port;

                if (message.startsWith("JOIN:")) {

                    clients.put(
                        clientKey,
                        new InetSocketAddress(address, port)
                    );

                    String name = message.substring(5);

                    System.out.println(name + " joined the chat!");

                    broadcast(serverSocket, name + " joined the chat!");

                }
                else if (message.startsWith("MSG:")) {

                    String chatMessage = message.substring(4);

                    System.out.println(chatMessage);

                    broadcast(serverSocket, chatMessage);

                }
                else if (message.startsWith("EXIT:")) {

                    clients.remove(clientKey);

                    String name = message.substring(5);

                    System.out.println(name + " left the chat!");

                    broadcast(serverSocket, name + " left the chat!");
                }
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    static void broadcast(DatagramSocket socket, String message)
            throws IOException {

        byte[] data = message.getBytes();

        for (InetSocketAddress client : clients.values()) {

            DatagramPacket packet = new DatagramPacket(
                data,
                data.length,
                client.getAddress(),
                client.getPort()
            );

            socket.send(packet);
        }
    }
}
