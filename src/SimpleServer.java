import java.io.*;
import java.net.*;

public class SimpleServer {
    public static void main(String[] args){
        int port = 5000;

        try{
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Server is waiting for a client on port "+ port + "...");

            Socket socket = serverSocket.accept();
            System.out.println("Client connected!");

            BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            String clientMessage = input.readLine();
            System.out.println("Message from client: "+ clientMessage);

            socket.close();
            serverSocket.close();
        }catch (IOException e){
            System.out.println("Error: "+e.getMessage());
        }
    }
}
