import java.util.ArrayList;
import java.util.List;

/** Looks at the squares near the player and returns paths to useful things. */
public abstract class Vision {

    /** The {dx, dy} offsets this vision can see. North is dy = -1. */
    protected abstract int[][] getOffsets();

    public Path closestFood(Map map, int x, int y) {
        return closest(map, x, y, 'F', 0);
    }

    public Path closestWater(Map map, int x, int y) {
        return closest(map, x, y, 'W', 0);
    }

    public Path closestGold(Map map, int x, int y) {
        return closest(map, x, y, 'G', 0);
    }

    public Path closestTrader(Map map, int x, int y) {
        return closest(map, x, y, 'T', 0);
    }

    public Path secondClosestFood(Map map, int x, int y) {
        return closest(map, x, y, 'F', 1);
    }

    public Path secondClosestWater(Map map, int x, int y) {
        return closest(map, x, y, 'W', 1);
    }

    public Path secondClosestGold(Map map, int x, int y) {
        return closest(map, x, y, 'G', 1);
    }

    public Path secondClosestTrader(Map map, int x, int y) {
        return closest(map, x, y, 'T', 1);
    }

    /** The visible square that costs the least movement to reach. Ties go east, then shorter. */
    public Path easiestPath(Map map, int x, int y) {
        Path best = null;
        for (Path path : visiblePaths(map, x, y, ' ')) {
            if (best == null || compareEasiest(path, best) < 0) {
                best = path;
            }
        }
        return best;
    }

    /** The visible square furthest east. Ties go to the lower movement cost. */
    public Path furthestEast(Map map, int x, int y) {
        Path best = null;
        for (Path path : visiblePaths(map, x, y, ' ')) {
            if (best == null || compareEast(path, best) < 0) {
                best = path;
            }
        }
        return best;
    }

    /** Rank 0 is the closest, rank 1 the second closest. */
    private Path closest(Map map, int x, int y, char symbol, int rank) {
        List<Path> paths = visiblePaths(map, x, y, symbol);
        paths.sort((a, b) -> compareClosest(a, b));
        return rank < paths.size() ? paths.get(rank) : null;
    }

    /** Closest first; ties go to the lower movement cost, then to the square furthest east. */
    private int compareClosest(Path a, Path b) {
        if (a.getLength() != b.getLength()) {
            return a.getLength() - b.getLength();
        }
        if (a.getMoveCost() != b.getMoveCost()) {
            return a.getMoveCost() - b.getMoveCost();
        }
        return b.getTarget().getX() - a.getTarget().getX();
    }

    private int compareEasiest(Path a, Path b) {
        if (a.getMoveCost() != b.getMoveCost()) {
            return a.getMoveCost() - b.getMoveCost();
        }
        if (a.getTarget().getX() != b.getTarget().getX()) {
            return b.getTarget().getX() - a.getTarget().getX();
        }
        if (a.getLength() != b.getLength()) {
            return a.getLength() - b.getLength();
        }
        return rowChange(a) - rowChange(b);
    }

    private int compareEast(Path a, Path b) {
        if (a.getTarget().getX() != b.getTarget().getX()) {
            return b.getTarget().getX() - a.getTarget().getX();
        }
        if (a.getMoveCost() != b.getMoveCost()) {
            return a.getMoveCost() - b.getMoveCost();
        }
        if (a.getLength() != b.getLength()) {
            return a.getLength() - b.getLength();
        }
        return rowChange(a) - rowChange(b);
    }

    /** How far north or south a path ends up. The last tie-break, so the player does not drift. */
    private int rowChange(Path path) {
        int dy = 0;
        for (Move move : path.getMoves()) {
            dy += move.getDy();
        }
        return Math.abs(dy);
    }

    /** Paths to every visible square holding the symbol, or to every visible square if symbol is ' '. */
    private List<Path> visiblePaths(Map map, int x, int y, char symbol) {
        List<Path> paths = new ArrayList<>();
        for (int[] offset : getOffsets()) {
            Square square = map.getSquare(x + offset[0], y + offset[1]);
            if (square != null && (symbol == ' ' || square.has(symbol))) {
                paths.add(makePath(map, x, y, square));
            }
        }
        return paths;
    }

    /** Tries going diagonal first and straight first, and keeps the cheaper route. */
    private Path makePath(Map map, int x, int y, Square target) {
        Path diagonal = walk(map, x, y, target, true);
        Path straight = walk(map, x, y, target, false);
        return straight.getMoveCost() < diagonal.getMoveCost() ? straight : diagonal;
    }

    private Path walk(Map map, int x, int y, Square target, boolean diagonalFirst) {
        Path path = new Path();
        while (x != target.getX() || y != target.getY()) {
            int dx = Integer.signum(target.getX() - x);
            int dy = Integer.signum(target.getY() - y);
            int stepsX = Math.abs(target.getX() - x);
            int stepsY = Math.abs(target.getY() - y);
            if (!diagonalFirst && stepsX > stepsY) {
                dy = 0;
            } else if (!diagonalFirst && stepsY > stepsX) {
                dx = 0;
            }
            x += dx;
            y += dy;
            path.add(Move.from(dx, dy), map.getSquare(x, y));
        }
        return path;
    }

    public String getName() {
        return getClass().getSimpleName();
    }
}
