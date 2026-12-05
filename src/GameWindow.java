import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.UIManager;

/** The optional Swing window. It only displays the game; all the rules stay in the model classes. */
public class GameWindow extends JFrame {
    private static final long serialVersionUID = 1L;

    private WSS game;
    private MapPanel mapPanel;
    private SidePanel sidePanel;
    private JButton stepButton = new JButton("Step");
    private JButton playButton = new JButton("Play");
    private Timer timer = new Timer(400, e -> step());

    public GameWindow(WSS game) {
        this(game, true);
    }

    public GameWindow(WSS game, boolean show) {
        super("Wilderness Survival System");
        this.game = game;
        UIManager.put("ProgressBar.selectionForeground", Color.WHITE);
        UIManager.put("ProgressBar.selectionBackground", Color.BLACK);
        mapPanel = new MapPanel(game);
        sidePanel = new SidePanel(game);

        JPanel buttons = new JPanel();
        buttons.add(stepButton);
        buttons.add(playButton);
        stepButton.addActionListener(e -> step());
        playButton.addActionListener(e -> togglePlay());

        add(mapPanel, BorderLayout.CENTER);
        add(sidePanel, BorderLayout.EAST);
        add(buttons, BorderLayout.SOUTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setVisible(show);
    }

    public void step() {
        game.step();
        mapPanel.repaint();
        sidePanel.refresh();
        if (game.isOver()) {
            timer.stop();
            stepButton.setEnabled(false);
            playButton.setEnabled(false);
        }
    }

    private void togglePlay() {
        if (timer.isRunning()) {
            timer.stop();
            playButton.setText("Play");
        } else {
            timer.start();
            playButton.setText("Pause");
        }
    }

    /** Paints the window contents into an image file, no screen capture needed. */
    public void saveImage(String file) throws IOException {
        validate();
        BufferedImage image = new BufferedImage(getContentPane().getWidth(), getContentPane().getHeight(),
                BufferedImage.TYPE_INT_RGB);
        getContentPane().printAll(image.getGraphics());
        ImageIO.write(image, "png", new File(file));
    }
}
