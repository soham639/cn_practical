import java.io.*;
import java.net.*;

public class FileServer{
    public static void main(String[] args) throws Exception{
        ServerSocket server = new ServerSocket(5002);

        System.out.println("Server waiting for client...");
        
        Socket socket = server.accept();
        System.out.println("Client connected!");

        DataInputStream dis = new DataInputStream(socket.getInputStream());

        //Receive file name
        String fileName= dis.readUTF();

        //Receive file size
        long fileSize=dis.readLong();

        System.out.println("Receiving "+fileName);
        System.out.println("File Size "+fileSize+" bytes");

        FileOutputStream fos=new FileOutputStream("received_"+fileName);

        byte[] buffer = new byte[4096];

        int bytesRead;
        long remaining = fileSize;

        while(remaining>0 && (bytesRead=dis.read(buffer,0,(int)Math.min(buffer.length,remaining))) != -1){
            fos.write(buffer,0,bytesRead);
            remaining-= bytesRead;
        }
        fos.close();

        System.out.println("File received successfully");

        socket.close();
        server.close();
    }
}