
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Server {

    // Function to check CRC
    static boolean checkCRC(String codeword, String generator) {

        char[] bits = codeword.toCharArray();
        int n = bits.length;
        int m = generator.length();

        // Modulo-2 division using XOR
        for (int i = 0; i <= n - m; i++) {

            if (bits[i] == '1') {

                for (int j = 0; j < m; j++) {

                    bits[i + j] =
                        bits[i + j] == generator.charAt(j) ? '0' : '1';
                }
            }
        }

        // Check whether remainder is zero
        for (char bit : bits) {
            if (bit == '1') {
                return false;
            }
        }

        return true;
    }

    // Convert binary data into text
    static String binaryToText(String binary) {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i + 8 <= binary.length(); i += 8) {

            int value = Integer.parseInt(
                binary.substring(i, i + 8), 2
            );

            result.append((char) value);
        }

        return result.toString();
    }

    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(5004);

        System.out.println("CRC Server waiting on port 5004...");

        byte[] buffer = new byte[65507];

        DatagramPacket packet =
            new DatagramPacket(buffer, buffer.length);

        socket.receive(packet);

        String received = new String(
            packet.getData(), 0, packet.getLength(),
            StandardCharsets.UTF_8
        );

        String[] parts = received.split("\\|", 3);

        if (parts.length != 3 || !parts[0].equals("CRC")) {
            System.out.println("Invalid packet received.");
            socket.close();
            return;
        }

        String generator = parts[1];
        String codeword = parts[2];

        System.out.println("Received Codeword: " + codeword);
        System.out.println("Generator: " + generator);

        if (checkCRC(codeword, generator)) {

            System.out.println("No Error Detected!");

            int dataLength =
                codeword.length() - generator.length() + 1;

            String dataBits = codeword.substring(0, dataLength);

            System.out.println(
                "Received Message: " + binaryToText(dataBits)
            );

        } else {

            System.out.println("Error Detected in Received Data!");
        }

        socket.close();
    }
}
