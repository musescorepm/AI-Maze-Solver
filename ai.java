import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class ai {
    private int MoveX = 100;
    private int MoveY = 100;
    private int dir = 1;
    private boolean end = false;

    public ai(Main frame) {
        JLabel dot = new JLabel(Main.rescale("Assets/dot.png", 20, 20));
        dot.setBounds(MoveX, MoveY, 20, 20);
        frame.add(dot);
        frame.repaint();
        Random rand = new Random();

        try {
            Robot robot = new Robot();
            new Thread(() -> {
                do {
                    try {
                        Point pos = dot.getLocationOnScreen();
                        int checkX = pos.x + 10;
                        int checkY = pos.y + 10;
                        
                        if (dir == 1) {
                            checkX = pos.x + 21;
                        }

                        if (dir == 2) {
                            checkX = pos.x - 1;
                        }

                        if (dir == 3) {
                            checkY = pos.y + 21;
                        }

                        if (dir == 4) {
                            checkY = pos.y - 1;
                        }

                        Color color = robot.getPixelColor(checkX, checkY);

                        if (color.getGreen() > 150 && color.getRed() < 100 && color.getBlue() < 100) {
                            end = true;
                            frame.remove(dot);
                            frame.revalidate();
                            frame.repaint();

                            SwingUtilities.invokeLater(() -> {
                                frame.swapmaze();
                            });
                        } else if (color.getRed() < 50 && color.getGreen() < 50 && color.getBlue() < 50) {
                            dir = rand.nextInt(4) + 1;
                        } else {
                            switch (dir) {
                                case 1: MoveX += 2; break;
                                case 2: MoveX -= 2; break;
                                case 3: MoveY += 2; break;
                                case 4: MoveY -= 2; break;
                            }
                            dot.setLocation(MoveX, MoveY);
                        }

                        Thread.sleep(1);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                } while (!end);
            }).start();

        } catch (AWTException e) {
            e.printStackTrace();
        }
    }
}
