import java.io.*;
import java.net.*;
import java.util.Scanner;

public class CalculatorClient{
    public static void main(String[] args)throws Exception{
        Socket socket=new Socket("localhost",5001);

        System.out.println("Connected to Calculator Server!");

        BufferedReader in=new BufferedReader(new InputStreamReader(socket.getInputStream()));

        PrintWriter out=new PrintWriter(socket.getOutputStream(),true);

        Scanner sc = new Scanner(System.in);

        while(true){
            System.out.println("\n1. Addition");
            System.out.println("2. Subtraction");
            System.out.println("3. Multiplication");
            System.out.println("4. Division");
            System.out.println("5. Sine");
            System.out.println("6. Cosine");
            System.out.println("7. Tangent");
            System.out.println("0. Exit");
            
            System.out.println("Enter Choice: ");
            int choice = sc.nextInt();

            if(choice == 0){
                out.println("exit");
                break;
            }
            String operation = "";

             switch (choice) {
                case 1: operation = "ADD"; break;
                case 2: operation = "SUB"; break;
                case 3: operation = "MUL"; break;
                case 4: operation = "DIV"; break;
                case 5: operation = "SIN"; break;
                case 6: operation = "COS"; break;
                case 7: operation = "TAN"; break;
                default:
                    System.out.println("Invalid choice!");
                    continue;
            }
            System.out.println("Enter first number/angle:");
            double a= sc.nextDouble();

            String request = operation+ " "+a;

            if(choice>=1 && choice<=4){
                System.out.println("Enter second number: ");
                double b=sc.nextDouble();
                request += " "+b;

            }
            out.println(request);

            String result= in.readLine();
            
            System.out.println(result);
        }

        socket.close();
        sc.close();
    }
}