import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;

public class Main extends JFrame {
    private MazePanel mazePanel;
    private JLabel statusLabel;
    private MazeSolver currentSolver;
    private JSlider speedSlider;
    private JComboBox<String> mazeSelector;
    private JCheckBox autoAdvanceBox;

    private static final String[] MAZE_LABELS = {
        "Maze 1 (Very Easy)",
        "Maze 2 (Easy)",
        "Maze 3 (Easy+)",
        "Maze 4 (Medium-)",
        "Maze 5 (Medium)",
        "Maze 6 (Medium+)",
        "Maze 7 (Hard-)",
        "Maze 8 (Hard)",
        "Maze 9 (Expert)"
    };

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(Main::new);
    }

    public Main() {
        setTitle("AI Maze Solver");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        statusLabel = new JLabel("Ready - Select a maze and click Start", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        add(statusLabel, BorderLayout.NORTH);

        mazePanel = new MazePanel(getMazePath(0));
        add(mazePanel, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        mazeSelector = new JComboBox<>(MAZE_LABELS);
        mazeSelector.addActionListener(e -> loadSelectedMaze());

        JButton startBtn = new JButton("Start / Restart");
        startBtn.addActionListener(e -> startSolver());

        autoAdvanceBox = new JCheckBox("Auto-Next", true);
        autoAdvanceBox.setToolTipText("Automatically move to the next difficulty when solved");

        speedSlider = new JSlider(1, 20, 5);
        speedSlider.setInverted(true);
        speedSlider.setPreferredSize(new Dimension(100, 25));

        controls.add(mazeSelector);
        controls.add(startBtn);
        controls.add(autoAdvanceBox);
        controls.add(new JLabel("Speed:"));
        controls.add(speedSlider);

        add(controls, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    private String getMazePath(int index) {
        int mazeNumber = index + 1;
        return "Assets/" + mazeNumber + ".png";
    }

    private void loadSelectedMaze() {
        if (currentSolver != null) currentSolver.stop();
        int index = mazeSelector.getSelectedIndex();
        mazePanel.loadMaze(getMazePath(index));
        statusLabel.setText("Loaded: " + MAZE_LABELS[index]);
    }

    public void startSolver() {
        if (currentSolver != null) currentSolver.stop();
        mazePanel.clearTrail();
        int index = mazeSelector.getSelectedIndex();
        statusLabel.setText("Solving " + MAZE_LABELS[index] + "...");
        currentSolver = new MazeSolver(this, mazePanel, speedSlider);
        currentSolver.start();
    }

    public void onMazeSolved(int steps) {
        int currentIndex = mazeSelector.getSelectedIndex();
        statusLabel.setText(MAZE_LABELS[currentIndex] + " solved in " + steps + " steps!");

        if (autoAdvanceBox.isSelected() && currentIndex < MAZE_LABELS.length - 1) {
            Timer nextLevelDelay = new Timer(1000, e -> {
                mazeSelector.setSelectedIndex(currentIndex + 1);
                startSolver();
            });
            nextLevelDelay.setRepeats(false);
            nextLevelDelay.start();
        } else if (currentIndex == MAZE_LABELS.length - 1) {
            statusLabel.setText("All 9 mazes completed! Final maze solved in " + steps + " steps.");
        }
    }

    static class MazePanel extends JPanel {
        private BufferedImage mazeImage;
        private BufferedImage trailLayer;
        private Graphics2D trailG2;
        private Image dotImage;
        private int dotX = 100, dotY = 100;

        public MazePanel(String path) {
            setPreferredSize(new Dimension(600, 600));
            dotImage = new ImageIcon("Assets/dot.png").getImage()
                        .getScaledInstance(20, 20, Image.SCALE_SMOOTH);

            trailLayer = new BufferedImage(600, 600, BufferedImage.TYPE_INT_ARGB);
            trailG2 = trailLayer.createGraphics();
            trailG2.setColor(new Color(0, 150, 255, 60));

            loadMaze(path);
        }

        public void loadMaze(String path) {
            try {
                File file = new File(path);
                if (!file.exists()) {
                    System.err.println("Could not find maze file: " + file.getAbsolutePath());
                    return;
                }
                BufferedImage raw = ImageIO.read(file);
                mazeImage = new BufferedImage(600, 600, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2 = mazeImage.createGraphics();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(raw, 0, 0, 600, 600, null);
                g2.dispose();
            } catch (Exception e) {
                e.printStackTrace();
            }
            clearTrail();
        }

        public void recordStep(int x, int y) {
            this.dotX = x;
            this.dotY = y;
            trailG2.fillOval(x + 7, y + 7, 6, 6);
        }

        public void clearTrail() {
            trailG2.setComposite(AlphaComposite.Clear);
            trailG2.fillRect(0, 0, 600, 600);
            trailG2.setComposite(AlphaComposite.SrcOver);

            dotX = 100;
            dotY = 100;
            repaint();
        }

        public Color getColorAt(int x, int y) {
            if (mazeImage == null || x < 0 || y < 0 || x >= 600 || y >= 600) {
                return Color.BLACK;
            }
            return new Color(mazeImage.getRGB(x, y));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (mazeImage != null) g.drawImage(mazeImage, 0, 0, null);
            if (trailLayer != null) g.drawImage(trailLayer, 0, 0, null);
            if (dotImage != null) g.drawImage(dotImage, dotX, dotY, null);
        }
    }
}
