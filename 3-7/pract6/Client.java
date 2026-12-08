
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Client {

    static void sendFrame(
        DatagramSocket socket,
        InetAddress address,
        int seq,
        String message
    ) throws Exception {

        String data = "DATA|" + seq + "|" + message;

        byte[] buffer = data.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet = new DatagramPacket(
            buffer, buffer.length, address, 5006
        );

        socket.send(packet);

        System.out.println("Sent Frame: " + seq);
    }

    public static void main(String[] args) throws Exception {

        String host = args.length > 0 ? args[0] : "127.0.0.1";

        DatagramSocket socket = new DatagramSocket();
        socket.setSoTimeout(2000);

        InetAddress address = InetAddress.getByName(host);

        Scanner sc = new Scanner(System.in);

        int windowSize = 4;
        int base = 0;
        int nextSeq = 0;
        int maxRetries = 5;
        int retries = 0;

        System.out.println("Go-Back-N Client Started...");
        System.out.println("Window Size: " + windowSize);

        System.out.print("Enter number of frames: ");
        int n = Integer.parseInt(sc.nextLine());

        String[] messages = new String[n];

        for (int i = 0; i < n; i++) {
            System.out.print("Enter message for Frame " + i + ": ");
            messages[i] = sc.nextLine();
        }

        while (base < n) {

            // Send frames within the window
            while (nextSeq < base + windowSize && nextSeq < n) {

                sendFrame(
                    socket, address,
                    nextSeq, messages[nextSeq]
                );

                nextSeq++;
            }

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

                if (ack.startsWith("ACK|")) {

                    int ackNo = Integer.parseInt(
                        ack.substring(4)
                    );

                    System.out.println("Received " + ack);

                    if (ackNo >= base && ackNo < nextSeq) {
                        base = ackNo + 1;
                        retries = 0;
                    }
                }

            } catch (SocketTimeoutException e) {

                System.out.println("\nTimeout occurred!");

                if (retries >= maxRetries) {
                    System.out.println("Transmission failed.");
                    socket.close();
                    sc.close();
                    return;
                }

                retries++;

                System.out.println(
                    "Retransmitting outstanding frames..."
                );

                // Go back and resend all unacknowledged frames
                for (int i = base; i < nextSeq; i++) {

                    sendFrame(
                        socket, address,
                        i, messages[i]
                    );
                }
            }
        }

        // End communication
        byte[] endData = "END".getBytes(StandardCharsets.UTF_8);

        DatagramPacket endPacket = new DatagramPacket(
            endData, endData.length, address, 5006
        );

        socket.send(endPacket);

        byte[] ackBuffer = new byte[1024];

        DatagramPacket ackPacket = new DatagramPacket(
            ackBuffer, ackBuffer.length
        );

        socket.receive(ackPacket);

        String response = new String(
            ackPacket.getData(), 0,
            ackPacket.getLength(),
            StandardCharsets.UTF_8
        );

        System.out.println("Server response: " + response);
        System.out.println("All frames transmitted successfully.");

        socket.close();
        sc.close();
    }
}
