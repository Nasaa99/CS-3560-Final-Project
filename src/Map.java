import java.util.Random;

/** The grid of squares, filled with terrain and items based on the difficulty. */
public class Map {
    public static final int EASY = 1;
    public static final int MEDIUM = 2;
    public static final int HARD = 3;

    private int width;
    private int height;
    private Square[][] squares;
    private Random random;

    public Map(int width, int height, Random random) {
        this.width = width;
        this.height = height;
        this.random = random;
        squares = new Square[width][height];
    }

    public void generate(int difficulty) {
        if (difficulty == EASY) {
            generateEasy();
            placeItems(18, 35);
        } else if (difficulty == MEDIUM) {
            generateMedium();
            placeItems(14, 25);
        } else {
            generateHard();
            placeItems(14, 20);
        }
    }

    /** Easy: open country. Each square is 60% plains, 30% forest, 10% desert. */
    private void generateEasy() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int roll = random.nextInt(100);
                Terrain t = roll < 60 ? Terrain.PLAINS : roll < 90 ? Terrain.FOREST : Terrain.DESERT;
                squares[x][y] = new Square(x, y, t);
            }
        }
    }

    /** Medium: plains and forest, with patches of desert, swamp and mountain dropped on top. */
    private void generateMedium() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Terrain t = random.nextInt(100) < 50 ? Terrain.PLAINS : Terrain.FOREST;
                squares[x][y] = new Square(x, y, t);
            }
        }
        Terrain[] rough = { Terrain.DESERT, Terrain.SWAMP, Terrain.MOUNTAIN };
        int patches = width * height / 12;
        for (int i = 0; i < patches; i++) {
            Terrain t = rough[random.nextInt(rough.length)];
            int cx = random.nextInt(width);
            int cy = random.nextInt(height);
            setTerrain(cx, cy, t);
            setTerrain(cx + 1, cy, t);
            setTerrain(cx - 1, cy, t);
            setTerrain(cx, cy + 1, t);
            setTerrain(cx, cy - 1, t);
        }
    }

    /** Hard: rough random terrain, a desert band through the middle, and mountain ridges with two passes. */
    private void generateHard() {
        Terrain[] mix = { Terrain.PLAINS, Terrain.PLAINS, Terrain.FOREST, Terrain.FOREST,
            Terrain.SWAMP, Terrain.DESERT };
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Terrain t = mix[random.nextInt(mix.length)];
                if (x >= width / 3 && x < width * 2 / 3 && random.nextInt(100) < 30) {
                    t = Terrain.DESERT;
                }
                squares[x][y] = new Square(x, y, t);
            }
        }
        for (int x = 5; x < width - 1; x += 6) {
            int pass1 = random.nextInt(height);
            int pass2 = random.nextInt(height);
            for (int y = 0; y < height; y++) {
                setTerrain(x, y, y == pass1 || y == pass2 ? Terrain.PLAINS : Terrain.MOUNTAIN);
            }
        }
    }

    /** Puts an item on about percent% of the squares. Food and water repeat repeatPercent% of the time. */
    private void placeItems(int percent, int repeatPercent) {
        for (int x = 1; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (random.nextInt(100) < percent) {
                    squares[x][y].addItem(makeItem(repeatPercent));
                }
            }
        }
    }

    private Item makeItem(int repeatPercent) {
        int roll = random.nextInt(100);
        boolean repeating = random.nextInt(100) < repeatPercent;
        int amount = repeating ? 2 + random.nextInt(2) : 3 + random.nextInt(4);
        if (roll < 35) {
            return new WaterBonus(amount, repeating);
        } else if (roll < 70) {
            return new FoodBonus(amount, repeating);
        } else if (roll < 85) {
            return new GoldBonus(2 + random.nextInt(3));
        } else if (random.nextBoolean()) {
            return new FairTrader();
        } else {
            return new MoodyTrader(random);
        }
    }

    private void setTerrain(int x, int y, Terrain t) {
        Square square = getSquare(x, y);
        if (square != null) {
            square.setTerrain(t);
        }
    }

    /** Puts every item back so another player can run the same map. */
    public void resetItems() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                for (Item item : squares[x][y].getItems()) {
                    item.reset();
                }
            }
        }
    }

    /** Returns null for squares off the map. */
    public Square getSquare(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return null;
        }
        return squares[x][y];
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
