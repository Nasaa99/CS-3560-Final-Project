/** A kind of ground, with the strength, water and food it costs to enter. */
public class Terrain {
    public static final Terrain PLAINS = new Terrain("Plains", '.', 1, 1, 1);
    public static final Terrain FOREST = new Terrain("Forest", 'f', 2, 1, 1);
    public static final Terrain DESERT = new Terrain("Desert", 'd', 2, 3, 1);
    public static final Terrain SWAMP = new Terrain("Swamp", 's', 3, 1, 2);
    public static final Terrain MOUNTAIN = new Terrain("Mountain", 'M', 4, 2, 2);

    private final String name;
    private final char symbol;
    private final int moveCost;
    private final int waterCost;
    private final int foodCost;

    public Terrain(String name, char symbol, int moveCost, int waterCost, int foodCost) {
        this.name = name;
        this.symbol = symbol;
        this.moveCost = moveCost;
        this.waterCost = waterCost;
        this.foodCost = foodCost;
    }

    public String getName() {
        return name;
    }

    public char getSymbol() {
        return symbol;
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
}
