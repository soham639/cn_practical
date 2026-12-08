
import java.io.*;
import java.net.*;

public class CalculatorServer {

    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(5001);

        System.out.println("Calculator Server Waiting...");

        Socket socket = server.accept();

        System.out.println("Client Connected");

        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream())
        );

        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true
        );

        String request;

        while ((request = in.readLine()) != null) {

            if (request.equalsIgnoreCase("exit"))
                break;

            String[] parts = request.split(" ");

            String operation = parts[0].toUpperCase();

            double a = Double.parseDouble(parts[1]);
            double result = 0;

            switch (operation) {

                case "ADD":
                    result = a + Double.parseDouble(parts[2]);
                    break;

                case "SUB":
                    result = a - Double.parseDouble(parts[2]);
                    break;

                case "MUL":
                    result = a * Double.parseDouble(parts[2]);
                    break;

                case "DIV":
                    double b = Double.parseDouble(parts[2]);

                    if (b == 0) {
                        out.println("Error: Division by zero");
                        continue;
                    }

                    result = a / b;
                    break;

                case "SIN":
                    result = Math.sin(Math.toRadians(a));
                    break;

                case "COS":
                    result = Math.cos(Math.toRadians(a));
                    break;

                case "TAN":
                    result = Math.tan(Math.toRadians(a));
                    break;

                default:
                    out.println("Invalid Operation");
                    continue;
            }

            out.println("Result: " + result);
            System.out.println("Request: " + request);
        }

        socket.close();
        server.close();
    }
}
