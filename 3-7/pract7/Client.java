import java.net.*;
import java.util.*;

public class Client {
    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket();
        socket.setSoTimeout(2000);

        InetAddress address = InetAddress.getByName("localhost");
        int port = 5007;

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of frames: ");
        int n = sc.nextInt();
        sc.nextLine();

        String[] messages = new String[n];
        boolean[] acked = new boolean[n];
        int[] attempts = new int[n];

        for (int i = 0; i < n; i++) {
            System.out.print("Enter message for frame " + i + ": ");
            messages[i] = sc.nextLine();
        }

        int windowSize = 4;
        int base = 0;

        while (base < n) {

            // Send frames within the window
            for (int i = base;
                 i < Math.min(base + windowSize, n); i++) {

                if (!acked[i] && attempts[i] < 5) {
                    String data = "DATA|" + i + "|" + messages[i];
                    byte[] sendData = data.getBytes();

                    DatagramPacket packet = new DatagramPacket(
                        sendData, sendData.length, address, port
                    );

                    socket.send(packet);
                    attempts[i]++;

                    System.out.println(
                        "Sent Frame " + i +
                        " (Attempt " + attempts[i] + ")"
                    );
                }
            }

            // Receive ACKs
            long start = System.currentTimeMillis();

            while (System.currentTimeMillis() - start < 2000) {
                try {
                    byte[] buffer = new byte[1024];
                    DatagramPacket packet =
                        new DatagramPacket(buffer, buffer.length);

                    socket.receive(packet);

                    String reply = new String(
                        packet.getData(), 0, packet.getLength()
                    );

                    String[] parts = reply.split("\\|");
                    int ackNo = Integer.parseInt(parts[1]);

                    if (ackNo >= 0 && ackNo < n) {
                        acked[ackNo] = true;
                        System.out.println("Received ACK: " + ackNo);
                    }

                } catch (SocketTimeoutException e) {
                    break;
                }
            }

            // Move base past consecutively acknowledged frames
            while (base < n && acked[base]) {
                base++;
            }

            // Stop if any unacknowledged frame has exhausted retries
            for (int i = base;
                 i < Math.min(base + windowSize, n); i++) {
                if (!acked[i] && attempts[i] >= 5) {
                    System.out.println("Maximum retries reached.");
                    socket.close();
                    sc.close();
                    return;
                }
            }
        }

        System.out.println("All frames acknowledged!");

        byte[] end = "END".getBytes();
        socket.send(new DatagramPacket(
            end, end.length, address, port
        ));

        socket.close();
        sc.close();
    }
}