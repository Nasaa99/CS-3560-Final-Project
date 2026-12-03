/** Something on a square that the player can collect, either once or once per turn. */
public abstract class Item {
    protected int amount;
    protected boolean repeating;
    private boolean gone;
    private int lastTurn = -1;

    public Item(int amount, boolean repeating) {
        this.amount = amount;
        this.repeating = repeating;
    }

    public void collect(Player p) {
        if (gone || lastTurn == p.getTurn()) {
            return;
        }
        lastTurn = p.getTurn();
        if (!repeating) {
            gone = true;
        }
        give(p);
    }

    /** What actually happens when the player collects this item. */
    protected abstract void give(Player p);

    public abstract char getSymbol();

    public abstract String getName();

    public void reset() {
        gone = false;
        lastTurn = -1;
    }

    public boolean isGone() {
        return gone;
    }

    public boolean isRepeating() {
        return repeating;
    }

    public int getAmount() {
        return amount;
    }

    protected String repeatNote() {
        return repeating ? " (repeating)" : "";
    }
}
