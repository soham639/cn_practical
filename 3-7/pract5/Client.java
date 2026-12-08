import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws Exception {

        String host = args.length > 0 ? args[0] : "127.0.0.1";

        DatagramSocket socket = new DatagramSocket();
        socket.setSoTimeout(2000);

        InetAddress address = InetAddress.getByName(host);

        Scanner sc = new Scanner(System.in);

        int seq = 0;
        int maxRetries = 5;

        System.out.println("One Bit ARQ Client Started...");

        while (true) {

            System.out.print("\nEnter message (BYE to exit): ");
            String message = sc.nextLine();

            String data = "DATA|" + seq + "|" + message;

            byte[] sendData = data.getBytes(StandardCharsets.UTF_8);

            DatagramPacket sendPacket = new DatagramPacket(
                sendData, sendData.length, address, 5005
            );

            boolean acknowledged = false;

            for (int attempt = 1; attempt <= maxRetries; attempt++) {

                socket.send(sendPacket);

                System.out.println(
                    "Sent Frame: " + seq + " (Attempt " + attempt + ")"
                );

                try {
                    byte[] ackBuffer = new byte[1024];

                    DatagramPacket ackPacket = new DatagramPacket(
                        ackBuffer, ackBuffer.length
                    );

                    socket.receive(ackPacket);

                    String ack = new String(
                        ackPacket.getData(), 0,
                        ackPacket.getLength(),
                        StandardCharsets.UTF_8
                    );

                    if (ack.equals("ACK|" + seq)) {
                        System.out.println("Received " + ack);
                        acknowledged = true;
                        break;
                    }

                } catch (SocketTimeoutException e) {
                    System.out.println("ACK not received. Retrying...");
                }
            }

            if (!acknowledged) {
                System.out.println("Transmission failed after 5 attempts.");
                break;
            }

            if (message.equals("BYE")) {
                System.out.println("Communication completed.");
                break;
            }

            // Toggle sequence number between 0 and 1
            seq = 1 - seq;
        }

        socket.close();
        sc.close();
    }
}