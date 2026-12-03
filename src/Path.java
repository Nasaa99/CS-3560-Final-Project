import java.util.ArrayList;
import java.util.List;

/** A short list of moves to a target square, with the total cost of following it. */
public class Path {
    private List<Move> moves = new ArrayList<>();
    private int moveCost;
    private int waterCost;
    private int foodCost;
    private Square target;

    /** Adds a move that enters the given square. */
    public void add(Move move, Square square) {
        moves.add(move);
        moveCost += square.getTerrain().getMoveCost();
        waterCost += square.getTerrain().getWaterCost();
        foodCost += square.getTerrain().getFoodCost();
        target = square;
    }

    public Move getFirstMove() {
        return moves.get(0);
    }

    public int getLength() {
        return moves.size();
    }

    public List<Move> getMoves() {
        return moves;
    }

    public int getMoveCost() {
        return moveCost;
    }

    public int getWaterCost() {
        return waterCost;
    }

    public int getFoodCost() {
        return foodCost;
    }

    public Square getTarget() {
        return target;
    }

    @Override
    public String toString() {
        String steps = "";
        for (Move move : moves) {
            steps += (steps.isEmpty() ? "" : "-") + move;
        }
        return steps + " (move " + moveCost + ", water " + waterCost + ", food " + foodCost + ")";
    }
}
