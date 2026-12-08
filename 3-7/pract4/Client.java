
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Client {

    // Convert text into binary
    static String textToBinary(String message) {

        StringBuilder binary = new StringBuilder();

        for (byte b : message.getBytes(StandardCharsets.UTF_8)) {

            binary.append(
                String.format("%8s",
                    Integer.toBinaryString(b & 255))
                    .replace(' ', '0')
            );
        }

        return binary.toString();
    }

    // Calculate CRC remainder
    static String calculateCRC(String data, String generator) {

        String dividend = data +
            "0".repeat(generator.length() - 1);

        char[] bits = dividend.toCharArray();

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

        return new String(bits, n - m + 1, m - 1);
    }

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        DatagramSocket socket = new DatagramSocket();

        InetAddress ip = InetAddress.getByName(
            args.length > 0 ? args[0] : "127.0.0.1"
        );

        System.out.print("Enter message: ");
        String message = sc.nextLine();

        System.out.print("Enter generator (binary): ");
        String generator = sc.nextLine().trim();

        if (!generator.matches("[01]{2,}") ||
            generator.charAt(0) != '1' ||
            generator.charAt(generator.length() - 1) != '1') {

            System.out.println("Invalid generator polynomial!");
            socket.close();
            return;
        }

        // Convert message into binary
        String data = textToBinary(message);

        // Calculate CRC
        String crc = calculateCRC(data, generator);

        // Append CRC to original data
        String codeword = data + crc;

        System.out.println("Data Bits: " + data);
        System.out.println("CRC Remainder: " + crc);
        System.out.println("Transmitted Codeword: " + codeword);

        System.out.print("Introduce error? (y/n): ");
        String choice = sc.nextLine();

        if (choice.equalsIgnoreCase("y")) {

            int position = codeword.length() / 2;

            char bit = codeword.charAt(position);

            codeword = codeword.substring(0, position)
                + (bit == '0' ? '1' : '0')
                + codeword.substring(position + 1);

            System.out.println("One bit error introduced!");
        }

        // Prepare UDP packet
        String sendData =
            "CRC|" + generator + "|" + codeword;

        byte[] bytes = sendData.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet = new DatagramPacket(
            bytes, bytes.length, ip, 5004
        );

        socket.send(packet);

        System.out.println("CRC packet sent successfully!");

        socket.close();
    }
}
