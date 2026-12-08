
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Server {

    static int decode(String word) {
        int[] b = new int[13];

        for (int i = 1; i <= 12; i++) {
            b[i] = word.charAt(i - 1) - '0';
        }

        int errorPosition = 0;
        int[] parity = {1, 2, 4, 8};

        for (int p : parity) {
            int xor = 0;

            for (int i = 1; i <= 12; i++) {
                if ((i & p) != 0) {
                    xor ^= b[i];
                }
            }

            if (xor != 0) {
                errorPosition += p;
            }
        }

        if (errorPosition >= 1 && errorPosition <= 12) {
            System.out.println("Error at bit position: " + errorPosition);
            b[errorPosition] ^= 1;
            System.out.println("Error corrected!");
        }

        int value = 0;
        int[] data = {3, 5, 6, 7, 9, 10, 11, 12};

        for (int p : data) {
            value = (value << 1) | b[p];
        }

        return value;
    }

    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(5003);

        System.out.println("Server waiting on port 5003...");

        byte[] buffer = new byte[65507];

        DatagramPacket packet =
            new DatagramPacket(buffer, buffer.length);

        socket.receive(packet);

        String received = new String(
            packet.getData(), 0, packet.getLength(),
            StandardCharsets.UTF_8
        );

        String[] words = received.substring(4).split(",");

        StringBuilder message = new StringBuilder();

        System.out.println("Received Hamming Code:");

        for (String word : words) {
            System.out.println(word);

            int value = decode(word);
            message.append((char) value);
        }

        System.out.println("Decoded Message: " + message);

        socket.close();
    }
}
