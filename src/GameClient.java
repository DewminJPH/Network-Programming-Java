import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.HashMap;

public class GameClient extends JPanel implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private HashMap<Integer, Player> players = new HashMap<>();
    private int myId;

    public GameClient(String host, int port) throws IOException {
        socket = new Socket(host, port);
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // Listen for keys
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_LEFT) out.println("MOVE:-10,0");
                if (e.getKeyCode() == KeyEvent.VK_RIGHT) out.println("MOVE:10,0");
                if (e.getKeyCode() == KeyEvent.VK_UP) out.println("MOVE:0,-10");
                if (e.getKeyCode() == KeyEvent.VK_DOWN) out.println("MOVE:0,10");
            }
        });

        new Thread(this).start(); // Start network listener thread
    }

    @Override
    public void run() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                // Example line: "UPDATE:1:120:150" (ID:X:Y)
                String[] parts = line.split(":");
                if (parts[0].equals("UPDATE")) {
                    int id = Integer.parseInt(parts[1]);
                    int x = Integer.parseInt(parts[2]);
                    int y = Integer.parseInt(parts[3]);

                    Player p = players.getOrDefault(id, new Player(id));
                    p.x = x; p.y = y;
                    players.put(id, p);
                    repaint(); // Redraw the screen
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (Player p : players.values()) {
            g.setColor(Color.BLUE);
            g.fillRect(p.x, p.y, 30, 30);
            g.drawString("Player " + p.id, p.x, p.y - 5);
        }
    }

    public static void main(String[] args) throws IOException {
        JFrame frame = new JFrame("Multiplayer Square Tag");
        GameClient game = new GameClient("localhost", 5000);
        frame.add(game);
        frame.setSize(400, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}
