import java.awt.*;
import javax.swing.*;

public class Main extends JFrame {
    public static void main(String[] args) {
        new Main();
    }

    public Main() {
        setTitle("AI Maze Solver");
        setSize(620, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel maze = new JLabel(rescale("Assets/maze.png", 600, 600));
        

        maze.setLayout(null);
        setContentPane(maze);

        setVisible(true);

        new ai(this);
    }

    public static ImageIcon rescale(String path, int width, int height) {
        ImageIcon old = new ImageIcon(path);
        Image news = old.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(news);
    }

    public void swapmaze() {
        JLabel maze2 = new JLabel(rescale("Assets/maze2.png", 600, 600));
        maze2.setLayout(null);
        setContentPane(maze2);
        revalidate();
        repaint();
        new ai(this);
    }
}
