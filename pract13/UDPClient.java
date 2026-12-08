
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class UDPClient {

    static final int PORT = 5003;
    static final int CHUNK_SIZE = 1024;
    static final int TIMEOUT = 1000;

    // Convert received ACK bytes into sequence number
    static int receiveAck(DatagramSocket socket) throws IOException {

        byte[] buffer = new byte[100];

        DatagramPacket packet =
            new DatagramPacket(buffer, buffer.length);

        socket.receive(packet);

        DataInputStream dis = new DataInputStream(
            new ByteArrayInputStream(
                packet.getData(), 0, packet.getLength()
            )
        );

        return dis.readInt();
    }

    // Send a packet and wait for its ACK
    static void sendAndWait(DatagramSocket socket,
                            DatagramPacket packet,
                            int expectedAck) throws IOException {

        int attempts = 0;

        while (true) {

            socket.send(packet);

            try {
                int ack = receiveAck(socket);

                if (ack == expectedAck) {
                    System.out.println("ACK received: " + ack);
                    return;
                }

            } catch (SocketTimeoutException e) {
                System.out.println("Timeout! Resending packet...");
            }

            attempts++;

            if (attempts >= 10) {
                throw new IOException("Maximum retries reached!");
            }
        }
    }

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.println("1. Python Script");
        System.out.println("2. Text File");
        System.out.println("3. Audio File");
        System.out.println("4. Video File");

        System.out.print("Enter choice: ");
        int choice = sc.nextInt();

        String fileName = "";

        switch (choice) {
            case 1: fileName = "sample.py"; break;
            case 2: fileName = "sample.txt"; break;
            case 3: fileName = "sample.mp3"; break;
            case 4: fileName = "sample.mp4"; break;

            default:
                System.out.println("Invalid choice!");
                sc.close();
                return;
        }

        File file = new File(fileName);

        if (!file.exists()) {
            System.out.println("File not found!");
            sc.close();
            return;
        }

        InetAddress address = InetAddress.getByName("localhost");

        DatagramSocket socket = new DatagramSocket();
        socket.setSoTimeout(TIMEOUT);

        long fileSize = file.length();

        // STEP 1: Send file information

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);

        dos.writeInt(-1);
        dos.writeUTF(file.getName());
        dos.writeLong(fileSize);

        byte[] metadata = baos.toByteArray();

        DatagramPacket infoPacket =
            new DatagramPacket(metadata, metadata.length, address, PORT);

        sendAndWait(socket, infoPacket, -1);

        System.out.println("File information sent!");

        // STEP 2: Send file in chunks

        FileInputStream fis = new FileInputStream(file);

        byte[] buffer = new byte[CHUNK_SIZE];

        int bytesRead;
        int seq = 0;

        while ((bytesRead = fis.read(buffer)) != -1) {

            ByteArrayOutputStream dataBaos =
                new ByteArrayOutputStream();

            DataOutputStream dataDos =
                new DataOutputStream(dataBaos);

            dataDos.writeInt(seq);
            dataDos.writeInt(bytesRead);
            dataDos.write(buffer, 0, bytesRead);

            byte[] data = dataBaos.toByteArray();

            DatagramPacket dataPacket =
                new DatagramPacket(data, data.length, address, PORT);

            sendAndWait(socket, dataPacket, seq);

            seq++;
        }

        fis.close();

        System.out.println("File transfer successful!");

        socket.close();
        sc.close();
    }
}
