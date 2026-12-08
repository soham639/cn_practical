
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Server {
    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(5006);
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter frame number to simulate loss (-1 for none): ");
        int dropFrame = sc.nextInt();

        boolean dropped = false;
        int expectedSeq = 0;

        byte[] buffer = new byte[1024];

        System.out.println("\nGo-Back-N Server Started...");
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

            if (received.equals("END")) {

                byte[] ackData = "END_ACK".getBytes(
                    StandardCharsets.UTF_8
                );

                socket.send(new DatagramPacket(
                    ackData, ackData.length,
                    packet.getAddress(), packet.getPort()
                ));

                System.out.println("Communication ended.");
                break;
            }

            String[] parts = received.split("\\|", 3);

            if (parts.length < 3 || !parts[0].equals("DATA")) {
                continue;
            }

            int seq = Integer.parseInt(parts[1]);
            String message = parts[2];

            System.out.println("Received Frame: " + seq);

            // Simulate loss of one frame
            if (seq == dropFrame && !dropped) {
                System.out.println("Frame " + seq + " lost (simulated).");
                dropped = true;
                continue;
            }

            if (seq == expectedSeq) {

                System.out.println("Data: " + message);
                System.out.println("Frame accepted.");

                expectedSeq++;

            } else {

                System.out.println("Out of order frame. Discarded.");
            }

            // Cumulative acknowledgement
            String ack = "ACK|" + (expectedSeq - 1);

            byte[] ackData = ack.getBytes(
                StandardCharsets.UTF_8
            );

            DatagramPacket ackPacket = new DatagramPacket(
                ackData, ackData.length,
                packet.getAddress(), packet.getPort()
            );

            socket.send(ackPacket);

            System.out.println("Sent " + ack + "\n");
        }

        socket.close();
        sc.close();
    }
}
