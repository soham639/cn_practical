
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Client {

    static String encode(int value) {

        int[] b = new int[13];

        int[] data = {3, 5, 6, 7, 9, 10, 11, 12};

        for (int i = 0; i < 8; i++) {
            b[data[i]] = (value >> (7 - i)) & 1;
        }

        int[] parity = {1, 2, 4, 8};

        for (int p : parity) {

            int xor = 0;

            for (int i = 1; i <= 12; i++) {
                if ((i & p) != 0 && i != p) {
                    xor ^= b[i];
                }
            }

            b[p] = xor;
        }

        StringBuilder result = new StringBuilder();

        for (int i = 1; i <= 12; i++) {
            result.append(b[i]);
        }

        return result.toString();
    }

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        DatagramSocket socket = new DatagramSocket();

        InetAddress ip = InetAddress.getByName(
            args.length > 0 ? args[0] : "127.0.0.1"
        );

        System.out.print("Enter message: ");
        String message = sc.nextLine();

        StringBuilder encoded = new StringBuilder();

        for (byte b : message.getBytes(StandardCharsets.UTF_8)) {

            encoded.append(encode(b & 255));
            encoded.append(",");
        }

        String data = encoded.substring(0, encoded.length() - 1);

        System.out.println("Encoded Hamming Code: " + data);

        System.out.print("Introduce one-bit error? (y/n): ");
        String choice = sc.nextLine();

        if (choice.equalsIgnoreCase("y")) {

            char bit = data.charAt(2);

            data = data.substring(0, 2)
                + (bit == '0' ? '1' : '0')
                + data.substring(3);

            System.out.println("One bit error introduced.");
        }

        String packetData = "HAM|" + data;

        byte[] sendData =
            packetData.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet = new DatagramPacket(
            sendData, sendData.length, ip, 5003
        );

        socket.send(packet);

        System.out.println("Data sent successfully!");

        socket.close();
    }
}
