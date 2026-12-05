import java.util.ArrayList;
import java.util.List;

/** One cell of the map: its terrain and any items on it. */
public class Square {
    private final int x;
    private final int y;
    private Terrain terrain;
    private final List<Item> items = new ArrayList<>();

    public Square(int x, int y, Terrain terrain) {
        this.x = x;
        this.y = y;
        this.terrain = terrain;
    }

    public List<Item> getItems() {
        return items;
    }

    public void addItem(Item item) {
        items.add(item);
    }

    /** True if an item with this symbol is here and not used up. */
    public boolean has(char symbol) {
        for (Item item : items) {
            if (item.getSymbol() == symbol && !item.isGone()) {
                return true;
            }
        }
        return false;
    }

    public boolean hasRepeating(char symbol) {
        for (Item item : items) {
            if (item.getSymbol() == symbol && item.isRepeating()) {
                return true;
            }
        }
        return false;
    }

    /** The symbol shown on the text map: an item if there is one, otherwise the terrain. */
    public char getSymbol() {
        for (Item item : items) {
            if (!item.isGone()) {
                return item.getSymbol();
            }
        }
        return terrain.getSymbol();
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Terrain getTerrain() {
        return terrain;
    }

    public void setTerrain(Terrain terrain) {
        this.terrain = terrain;
    }
}
