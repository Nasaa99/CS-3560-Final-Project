import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JPanel;

/** Draws the map as colored terrain squares with item icons, the player and the path so far. */
public class MapPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int CELL = 40;

    private WSS game;

    public MapPanel(WSS game) {
        this.game = game;
        Map map = game.getMap();
        setPreferredSize(new Dimension(map.getWidth() * CELL + 1, map.getHeight() * CELL + 1));
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Map map = game.getMap();
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                drawSquare(g2, map.getSquare(x, y));
            }
        }
        drawTrail(g2);
        drawPlayer(g2);
    }

    private void drawSquare(Graphics2D g2, Square square) {
        int px = square.getX() * CELL;
        int py = square.getY() * CELL;
        g2.setColor(terrainColor(square.getTerrain()));
        g2.fillRect(px, py, CELL, CELL);
        g2.setColor(new Color(0, 0, 0, 40));
        g2.drawRect(px, py, CELL, CELL);
        int slot = 0;
        for (Item item : square.getItems()) {
            if (!item.isGone()) {
                drawItem(g2, item, px + 3 + slot * 18, py + 3);
                slot++;
            }
        }
    }

    private void drawItem(Graphics2D g2, Item item, int px, int py) {
        g2.setColor(itemColor(item));
        g2.fillOval(px, py, 17, 17);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString(String.valueOf(item.getSymbol()), px + 5, py + 13);
        if (item.isRepeating() && item.getSymbol() != 'T') {
            // a small ring marks a repeating bonus
            g2.setColor(Color.WHITE);
            g2.drawOval(px - 1, py - 1, 19, 19);
        }
    }

    private void drawTrail(Graphics2D g2) {
        List<Square> trail = game.getPlayer().getTrail();
        g2.setColor(new Color(200, 30, 30));
        g2.setStroke(new BasicStroke(3));
        for (int i = 1; i < trail.size(); i++) {
            Square a = trail.get(i - 1);
            Square b = trail.get(i);
            g2.drawLine(center(a.getX()), center(a.getY()), center(b.getX()), center(b.getY()));
        }
        g2.setStroke(new BasicStroke(1));
    }

    private void drawPlayer(Graphics2D g2) {
        Player p = game.getPlayer();
        int px = p.getX() * CELL + 9;
        int py = p.getY() * CELL + 9;
        g2.setColor(Color.BLACK);
        g2.fillOval(px, py, 22, 22);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.drawString("P", px + 7, py + 16);
    }

    private int center(int cell) {
        return cell * CELL + CELL / 2;
    }

    public static Color terrainColor(Terrain t) {
        if (t == Terrain.PLAINS) {
            return new Color(190, 225, 140);
        } else if (t == Terrain.FOREST) {
            return new Color(90, 160, 80);
        } else if (t == Terrain.DESERT) {
            return new Color(238, 214, 150);
        } else if (t == Terrain.SWAMP) {
            return new Color(80, 135, 145);
        }
        return new Color(140, 115, 100);
    }

    public static Color itemColor(Item item) {
        char symbol = item.getSymbol();
        if (symbol == 'W') {
            return new Color(30, 110, 220);
        } else if (symbol == 'F') {
            return new Color(210, 80, 40);
        } else if (symbol == 'G') {
            return new Color(200, 160, 0);
        }
        return new Color(130, 50, 170);
    }
}
