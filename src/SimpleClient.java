import java.io.*;
import java.net.*;

public class SimpleClient {
    public static void main(String[] args) {
        String serverAddress = "192.168.8.101";
        int port = 5000;

        try{
            System.out.println("Connecting to server...");
            Socket socket = new Socket(serverAddress, port);
            System.out.println("Connected successfully!");

            PrintWriter output = new PrintWriter(socket.getOutputStream(), true);

            String message = "Hello Server! This is the Client.";
            output.println(message);
            System.out.println("Sent: "+ message);

            socket.close();
        }catch (IOException e){
            System.out.println("Error: "+ e.getMessage());
        }
    }
}
