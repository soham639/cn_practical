import java.io.*;
import java.net.*;

public class Client{
    public static void main(String[] args)throws Exception{
        Socket socket = new Socket("localhost",5000);

        System.out.println("Connected to Server!");

        //Receive Hello Message
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        String message = in.readLine();

        System.out.println("Server says: "+message);

        //Send Hello Message
        PrintWriter out=new PrintWriter(socket.getOutputStream(),true);

        out.println("Hello Server");

        //Send file 
        FileInputStream fis=new FileInputStream("sample.txt");

        DataOutputStream dos=new DataOutputStream(socket.getOutputStream());

        byte[] buffer=new byte[4096];
        int bytesRead;

        while((bytesRead=fis.read(buffer)) != -1){
            dos.write(buffer,0,bytesRead);
        }

        fis.close();

        //Tell server that file transfer is complete 
        socket.shutdownOutput();

        System.out.println("File sent successfully");

        socket.close();
        
    }
}