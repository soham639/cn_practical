import java.io.*;
import java.net.*;
import java.util.Scanner;

public class FileClient{
    public static void main(String[] args) throws Exception{
        Scanner sc=new Scanner(System.in);

        System.out.println("1.Send Audio File");
        System.out.println("2.Send Video File");
        System.out.println("Enter choice: ");
        
        int choice=sc.nextInt();

        String fileName="";

        switch(choice){
            case 1:
                fileName="sample.mp3";
                break;
            case 2: 
                fileName="sample.mp4";
                break;
            
            default:
                System.out.println("Invalid Choice ");
                sc.close();
                return;

        }

        Socket socket=new Socket("localhost",5002);
    
        System.out.println("Connected to server");

        File file=new File(fileName);

         if (!file.exists()) {
            System.out.println("File not found!");
            socket.close();
            sc.close();
            return;
        }
        long fileSize = file.length();

        DataOutputStream dos=new DataOutputStream(socket.getOutputStream());

        //send filename and file size
        dos.writeUTF(file.getName());
        dos.writeLong(fileSize);

        //send file bytes
        FileInputStream fis=new FileInputStream(file);

        byte[] buffer=new byte[4096];
        int bytesRead;

        while((bytesRead = fis.read(buffer)) != -1){
            dos.write(buffer,0,bytesRead);
        }

        fis.close();
        System.out.println("File sent successfully");

        socket.close();
        sc.close();

    }
}