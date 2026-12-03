/** Sees up to two squares away to the north, south and east (12 squares). */
public class FarSightVision extends Vision {
    private static final int[][] OFFSETS = {
        {0, -2}, {1, -2},
        {0, -1}, {1, -1}, {2, -1},
        {1, 0}, {2, 0},
        {0, 1}, {1, 1}, {2, 1},
        {0, 2}, {1, 2}
    };

    @Override
    protected int[][] getOffsets() {
        return OFFSETS;
    }
}
