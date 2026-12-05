/** One step in a Path: the four main directions plus the diagonals. */
public enum Move {
    NORTH(0, -1, "N"),
    NORTH_EAST(1, -1, "NE"),
    EAST(1, 0, "E"),
    SOUTH_EAST(1, 1, "SE"),
    SOUTH(0, 1, "S"),
    SOUTH_WEST(-1, 1, "SW"),
    WEST(-1, 0, "W"),
    NORTH_WEST(-1, -1, "NW");

    private final int dx;
    private final int dy;
    private final String label;

    Move(int dx, int dy, String label) {
        this.dx = dx;
        this.dy = dy;
        this.label = label;
    }

    public static Move from(int dx, int dy) {
        for (Move move : values()) {
            if (move.dx == dx && move.dy == dy) {
                return move;
            }
        }
        return null;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    @Override
    public String toString() {
        return label;
    }
}
