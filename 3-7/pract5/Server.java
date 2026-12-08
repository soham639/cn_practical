import java.net.*;
import java.nio.charset.StandardCharsets;

public class Server {
    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(5005);
        byte[] buffer = new byte[1024];

        int expectedSeq = 0;

        System.out.println("One Bit ARQ Server Started...");
        System.out.println("Waiting for frames...\n");

        while (true) {

            DatagramPacket packet =
                new DatagramPacket(buffer, buffer.length);

            socket.receive(packet);

            String received = new String(
                packet.getData(), 0,
                packet.getLength(),
                StandardCharsets.UTF_8
            );

            String[] parts = received.split("\\|", 3);

            if (parts.length < 3 || !parts[0].equals("DATA")) {
                continue;
            }

            int seq = Integer.parseInt(parts[1]);
            String message = parts[2];

            System.out.println("Received Frame: " + seq);

            if (seq == expectedSeq) {
                System.out.println("Data: " + message);
                System.out.println("Frame accepted.");

                expectedSeq = 1 - expectedSeq;
            } else {
                System.out.println("Duplicate frame received.");
            }

            // Acknowledge the received sequence number
            String ack = "ACK|" + seq;

            byte[] ackData = ack.getBytes(StandardCharsets.UTF_8);

            DatagramPacket ackPacket = new DatagramPacket(
                ackData,
                ackData.length,
                packet.getAddress(),
                packet.getPort()
            );

            socket.send(ackPacket);

            System.out.println("Sent ACK: " + seq + "\n");

            if (message.equals("BYE")) {
                System.out.println("Communication ended.");
                break;
            }
        }

        socket.close();
    }
}
