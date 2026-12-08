import java.net.*;
import java.util.*;

public class Server {
    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(5007);
        Scanner sc = new Scanner(System.in);

        int n;
        System.out.print("Enter frame number to simulate loss (-1 for none): ");
        n = sc.nextInt();

        boolean[] received = new boolean[100];
        boolean dropped = false;

        System.out.println("Selective Repeat Server Started...");

        while (true) {
            byte[] buffer = new byte[1024];
            DatagramPacket packet =
                new DatagramPacket(buffer, buffer.length);

            socket.receive(packet);

            String data = new String(
                packet.getData(), 0, packet.getLength()
            );

            InetAddress address = packet.getAddress();
            int port = packet.getPort();

            if (data.equals("END")) {
                String reply = "END_ACK";
                byte[] ack = reply.getBytes();

                socket.send(new DatagramPacket(
                    ack, ack.length, address, port
                ));
                break;
            }

            String[] parts = data.split("\\|", 3);

            int seq = Integer.parseInt(parts[1]);
            String message = parts[2];

            if (seq == n && !dropped) {
                System.out.println("Frame " + seq + " Lost!");
                dropped = true;
                continue;
            }

            if (!received[seq]) {
                received[seq] = true;
                System.out.println(
                    "Received Frame " + seq + ": " + message
                );
            } else {
                System.out.println("Duplicate Frame " + seq);
            }

            String reply = "ACK|" + seq;
            byte[] ack = reply.getBytes();

            socket.send(new DatagramPacket(
                ack, ack.length, address, port
            ));

            System.out.println("Sent ACK: " + seq);
        }

        socket.close();
        sc.close();
    }
}