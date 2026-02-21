import java.io.*;
import java.net.*;
import java.util.*;

public class GameServer {
    private static int nextId = 1;
    private static Map<Integer, PlayerData> players = new HashMap<>();
    private static List<ClientHandler> clients = new ArrayList<>();

    public static void main(String[] args) {
        int port = 5000;
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Game Server started on port " + port);

            while (true) {
                Socket socket = serverSocket.accept();
                int id = nextId++;
                System.out.println("Player " + id + " joined.");

                PlayerData newPlayer = new PlayerData(id);
                players.put(id, newPlayer);

                ClientHandler handler = new ClientHandler(socket, id);
                clients.add(handler);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Sends a message to every single connected client
    public static synchronized void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    // Handles logic for one specific player
    static class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private int playerId;

        public ClientHandler(Socket socket, int id) {
            this.socket = socket;
            this.playerId = id;
        }

        public void sendMessage(String msg) {
            out.println(msg);
        }

        @Override
        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                String input;
                while ((input = in.readLine()) != null) {
                    if (input.startsWith("MOVE:")) {
                        // Parse "MOVE:dx,dy"
                        String[] parts = input.substring(5).split(",");
                        int dx = Integer.parseInt(parts[0]);
                        int dy = Integer.parseInt(parts[1]);

                        // Update this player's position
                        PlayerData p = players.get(playerId);
                        p.x += dx;
                        p.y += dy;

                        // Tell EVERYONE about the new position
                        broadcast("UPDATE:" + playerId + ":" + p.x + ":" + p.y);
                    }
                }
            } catch (IOException e) {
                System.out.println("Player " + playerId + " left.");
            }
        }
    }
}

class PlayerData {
    int id, x = 100, y = 100;
    PlayerData(int id) { this.id = id; }
}