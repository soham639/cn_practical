
import java.io.*;
import java.net.*;

public class UDPServer {

    static void sendAck(DatagramSocket socket, InetAddress address,
                        int port, int seq) throws IOException {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        dos.writeInt(seq);

        byte[] ack = baos.toByteArray();

        DatagramPacket packet =
            new DatagramPacket(ack, ack.length, address, port);

        socket.send(packet);
    }

    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(5003);

        System.out.println("UDP Server running...");

        while (true) {

            byte[] buffer = new byte[2048];

            DatagramPacket packet =
                new DatagramPacket(buffer, buffer.length);

            socket.receive(packet);

            InetAddress address = packet.getAddress();
            int port = packet.getPort();

            DataInputStream metadata = new DataInputStream(
                new ByteArrayInputStream(
                    packet.getData(), 0, packet.getLength()
                )
            );

            int type = metadata.readInt();

            if (type == -1) {

                String fileName = metadata.readUTF();
                long fileSize = metadata.readLong();

                System.out.println("Receiving " + fileName);

                sendAck(socket, address, port, -1);

                long received = 0;
                int expectedSeq = 0;

                try (FileOutputStream fos =
                     new FileOutputStream("received_" + fileName)) {

                    while (received < fileSize) {

                        byte[] dataBuffer = new byte[2048];

                        DatagramPacket dataPacket =
                            new DatagramPacket(dataBuffer, dataBuffer.length);

                        socket.receive(dataPacket);

                        DataInputStream dis = new DataInputStream(
                            new ByteArrayInputStream(
                                dataPacket.getData(), 0,
                                dataPacket.getLength()
                            )
                        );

                        int seq = dis.readInt();
                        int length = dis.readInt();

                        if (seq == expectedSeq) {

                            byte[] data = new byte[length];
                            dis.readFully(data);

                            fos.write(data);

                            received += length;
                            expectedSeq++;
                        }

                        if (seq < expectedSeq) {
                            sendAck(socket, dataPacket.getAddress(),
                                    dataPacket.getPort(), seq);
                        }
                    }
                }

                System.out.println("File received successfully!");
                System.out.println("Saved as: received_" + fileName);
                System.out.println("Waiting for next file...\n");
            }
        }
    }
}
