/** Sees the squares to the north, south and east. */
public class CautiousVision extends Vision {
    private static final int[][] OFFSETS = { {0, -1}, {0, 1}, {1, 0} };

    @Override
    protected int[][] getOffsets() {
        return OFFSETS;
    }
}
