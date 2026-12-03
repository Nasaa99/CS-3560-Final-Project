/** Sees only the three squares directly to the east: NE, E and SE. */
public class FocusedVision extends Vision {
    private static final int[][] OFFSETS = { {1, -1}, {1, 0}, {1, 1} };

    @Override
    protected int[][] getOffsets() {
        return OFFSETS;
    }
}
