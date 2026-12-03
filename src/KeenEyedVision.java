/** Sees north and south, the three squares to the east, and two squares east. */
public class KeenEyedVision extends Vision {
    private static final int[][] OFFSETS = {
        {0, -1}, {1, -1},
        {1, 0}, {2, 0},
        {0, 1}, {1, 1}
    };

    @Override
    protected int[][] getOffsets() {
        return OFFSETS;
    }
}
