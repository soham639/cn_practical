
import java.net.*;

public class UDPClient {

    public static void main(String[] args) {

        try {
            DatagramSocket clientSocket = new DatagramSocket();

            InetAddress serverAddress =
                InetAddress.getByName("localhost");

            String message = "Hello from UDP Client!";
            byte[] sendData = message.getBytes();

            DatagramPacket sendPacket = new DatagramPacket(
                sendData,
                sendData.length,
                serverAddress,
                5018
            );

            clientSocket.send(sendPacket);

            System.out.println("Message sent to UDP Server!");

            byte[] receiveData = new byte[1024];

            DatagramPacket receivePacket =
                new DatagramPacket(receiveData, receiveData.length);

            clientSocket.receive(receivePacket);

            String response = new String(
                receivePacket.getData(),
                0,
                receivePacket.getLength()
            );

            System.out.println("Server response: " + response);

            clientSocket.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
