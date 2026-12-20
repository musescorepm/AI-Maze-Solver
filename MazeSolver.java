import java.awt.Color;
import java.util.Random;
import javax.swing.JSlider;
import javax.swing.Timer;

public class MazeSolver {
    private int moveX = 100;
    private int moveY = 100;
    private int dir = 1;
    private int steps = 0;
    private final Random rand = new Random();
    private final Timer timer;

    public MazeSolver(Main frame, Main.MazePanel panel, JSlider speedSlider) {
        timer = new Timer(10, e -> {
            int stepsPerFrame = Math.max(1, 21 - speedSlider.getValue());

            for (int i = 0; i < stepsPerFrame; i++) {
                int checkX = moveX + 10;
                int checkY = moveY + 10;

                if (dir == 1) checkX = moveX + 21;
                if (dir == 2) checkX = moveX - 1;
                if (dir == 3) checkY = moveY + 21;
                if (dir == 4) checkY = moveY - 1;

                Color color = panel.getColorAt(checkX, checkY);

                if (color.getGreen() > 150 && color.getRed() < 100 && color.getBlue() < 100) {
                    panel.recordStep(moveX, moveY);
                    panel.repaint();
                    stop();
                    frame.onMazeSolved(steps);
                    return;
                } else if (color.getRed() < 50 && color.getGreen() < 50 && color.getBlue() < 50) {
                    dir = rand.nextInt(4) + 1;
                } else {
                    switch (dir) {
                        case 1 -> moveX += 2;
                        case 2 -> moveX -= 2;
                        case 3 -> moveY += 2;
                        case 4 -> moveY -= 2;
                    }
                    steps++;
                    panel.recordStep(moveX, moveY);
                }
            }
            panel.repaint();
        });
    }

    public void start() { timer.start(); }
    public void stop() { timer.stop(); }
}
