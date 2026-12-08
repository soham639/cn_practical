
import java.net.*;

public class UDPServer {

    public static void main(String[] args) {

        try {
            DatagramSocket serverSocket = new DatagramSocket(5018);

            System.out.println("UDP Server waiting for messages...");

            byte[] receiveData = new byte[1024];

            DatagramPacket receivePacket =
                new DatagramPacket(receiveData, receiveData.length);

            serverSocket.receive(receivePacket);

            String message = new String(
                receivePacket.getData(),
                0,
                receivePacket.getLength()
            );

            System.out.println("Received from client: " + message);

            String response = "Message received successfully!";
            byte[] sendData = response.getBytes();

            DatagramPacket sendPacket = new DatagramPacket(
                sendData,
                sendData.length,
                receivePacket.getAddress(),
                receivePacket.getPort()
            );

            serverSocket.send(sendPacket);

            System.out.println("Response sent to client!");

            serverSocket.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
