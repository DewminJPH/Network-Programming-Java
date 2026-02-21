import java.io.Serializable;

public class Player implements Serializable {
    public int id;
    public int x = 100, y = 100;
    public Player(int id) { this.id = id; }
}