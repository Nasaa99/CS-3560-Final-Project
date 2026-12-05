import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;

/** Shows the player's supplies, the legend and the latest events. */
public class SidePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private WSS game;
    private JLabel turnLabel = new JLabel();
    private JLabel goldLabel = new JLabel();
    private JLabel resultLabel = new JLabel(" ");
    private JProgressBar strengthBar = makeBar(new Color(200, 60, 60));
    private JProgressBar waterBar = makeBar(new Color(30, 110, 220));
    private JProgressBar foodBar = makeBar(new Color(210, 120, 40));
    private JTextArea latest = new JTextArea(12, 30);

    public SidePanel(WSS game) {
        this.game = game;
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        setPreferredSize(new Dimension(430, 10));

        JPanel stats = new JPanel();
        stats.setLayout(new BoxLayout(stats, BoxLayout.Y_AXIS));
        Player p = game.getPlayer();
        addRow(stats, bold(new JLabel(p.getVision().getName() + " + " + p.getBrain().getName())));
        addRow(stats, turnLabel);
        addRow(stats, strengthBar);
        addRow(stats, waterBar);
        addRow(stats, foodBar);
        addRow(stats, goldLabel);
        addRow(stats, bold(resultLabel));
        addRow(stats, new JLabel(legend()));
        add(stats, BorderLayout.NORTH);

        latest.setEditable(false);
        latest.setLineWrap(true);
        latest.setWrapStyleWord(true);
        latest.setFont(new Font("Monospaced", Font.PLAIN, 12));
        latest.setBorder(BorderFactory.createTitledBorder("Latest events"));
        add(latest, BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        Player p = game.getPlayer();
        turnLabel.setText("Turn " + p.getTurn());
        setBar(strengthBar, "Strength", p.getStrength(), p.getMaxStrength());
        setBar(waterBar, "Water", p.getWater(), p.getMaxWater());
        setBar(foodBar, "Food", p.getFood(), p.getMaxFood());
        goldLabel.setText("Gold: " + p.getGold());
        resultLabel.setText(game.isOver() ? game.getResult() : " ");
        String text = p.getTurn() == 0 ? "Press Step or Play to start.\n" : "Turn " + p.getTurn() + ":\n";
        for (String event : p.getEvents()) {
            text += event + "\n";
        }
        latest.setText(text);
    }

    private String legend() {
        Terrain[] terrains = { Terrain.PLAINS, Terrain.FOREST, Terrain.DESERT, Terrain.SWAMP, Terrain.MOUNTAIN };
        String html = "<html>";
        for (Terrain t : terrains) {
            html += swatch(MapPanel.terrainColor(t), "&#9632;") + " " + t.getName() + "&nbsp; ";
        }
        html += "<br>" + swatch(new Color(30, 110, 220), "W") + " water&nbsp; "
                + swatch(new Color(210, 80, 40), "F") + " food&nbsp; "
                + swatch(new Color(200, 160, 0), "G") + " gold&nbsp; "
                + swatch(new Color(130, 50, 170), "T") + " trader&nbsp; (ring = repeating)</html>";
        return html;
    }

    private String swatch(Color c, String text) {
        return String.format("<b><font color=#%02x%02x%02x>%s</font></b>",
                c.getRed(), c.getGreen(), c.getBlue(), text);
    }

    private void addRow(JPanel panel, JComponent row) {
        row.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(row);
        panel.add(Box.createVerticalStrut(6));
    }

    private void setBar(JProgressBar bar, String name, int value, int max) {
        bar.setMaximum(max);
        bar.setValue(value);
        bar.setString(name + " " + value + "/" + max);
    }

    private static JProgressBar makeBar(Color color) {
        JProgressBar bar = new JProgressBar();
        bar.setStringPainted(true);
        bar.setForeground(color);
        return bar;
    }

    private JLabel bold(JLabel label) {
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        return label;
    }
}
