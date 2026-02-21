import java.io.*;
import java.net.*;

public class SimpleServer {
    public static void main(String[] args){
        int port = 5000;

        try{
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Multi-threaded Server started on port "+ port + "...");

            // This loop allows the server to stay open forever
            while (true) {
                // Wait for a new client
                Socket socket = serverSocket.accept();
                System.out.println("New client connected: " + socket.getInetAddress());

                // Create a NEW THREAD for this specific client
                // This prevents the server from freezing for other players
                Thread clientThread = new Thread(new ClientHandler(socket));
                clientThread.start();
            }
        }catch (IOException e){
            System.out.println("Error: "+e.getMessage());
        }
    }
}
// This class handles the "conversation" with ONE specific client
class ClientHandler implements Runnable {
    private Socket socket;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter output = new PrintWriter(socket.getOutputStream(), true)) {

            String message;
            // Keep listening to this client until they say "exit"
            while ((message = input.readLine()) != null) {
                if (message.equalsIgnoreCase("exit")) break;

                System.out.println("Received: " + message);
                output.println("Server Echo: " + message);
            }

        } catch (IOException e) {
            System.out.println("Client disconnected or error: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException e) { e.printStackTrace(); }
        }
    }
}