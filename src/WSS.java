import java.util.List;
import java.util.Random;
import java.util.Scanner;
import javax.swing.SwingUtilities;

/** The Wilderness Survival System game: sets up the map and player and runs the turns. */
public class WSS {
    public static final String[] VISIONS = {
        "FocusedVision", "CautiousVision", "KeenEyedVision", "FarSightVision"
    };
    public static final String[] BRAINS = { "SafeBrain", "FastBrain" };
    private static final String[] DIFFICULTIES = { "easy", "medium", "hard" };
    private static final int MAX_STRENGTH = 25;
    private static final int MAX_WATER = 20;
    private static final int MAX_FOOD = 20;

    private int difficulty;
    private Map map;
    private Player player;
    private Random random;
    private Scanner in = new Scanner(System.in);
    private int startY;
    private int maxTurns;
    private boolean over;
    private String outcome = "";

    public WSS(long seed) {
        random = new Random(seed);
    }

    public static void main(String[] args) {
        long seed = System.currentTimeMillis();
        boolean gui = false;
        boolean all = false;
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--seed") && i + 1 < args.length) {
                try {
                    seed = Long.parseLong(args[++i]);
                } catch (NumberFormatException e) {
                    System.out.println("The seed must be a whole number, e.g. --seed 426");
                    return;
                }
            } else if (args[i].equals("--gui")) {
                gui = true;
            } else if (args[i].equals("--all")) {
                all = true;
            }
        }
        System.out.println("Wilderness Survival System (seed " + seed + ")");
        WSS game = new WSS(seed);
        game.setup(all);
        if (all) {
            game.runAll();
        } else if (gui) {
            SwingUtilities.invokeLater(() -> new GameWindow(game));
        } else {
            game.run();
        }
    }

    /** Asks for the map size, difficulty, and (unless running every combination) the Vision and Brain. */
    public void setup(boolean all) {
        int width = askNumber("Map width (5-40) [20]: ", 5, 40, 20);
        int height = askNumber("Map height (3-20) [10]: ", 3, 20, 10);
        int diff = askDifficulty();
        makeMap(width, height, diff);
        if (all) {
            return;
        }
        int vision = askChoice("Vision", VISIONS);
        int brain = askChoice("Brain", BRAINS);
        startPlayer(vision, brain);
        System.out.println("Player uses " + VISIONS[vision] + " and " + BRAINS[brain]);
    }

    /** Builds the map without asking anything. Used by setup and by the GUI screenshots. */
    public void makeMap(int width, int height, int diff) {
        difficulty = diff;
        map = new Map(width, height, random);
        map.generate(difficulty);
        startY = random.nextInt(height);
        maxTurns = width * 6;
    }

    public void startPlayer(int vision, int brain) {
        map.resetItems();
        player = new Player(makeVision(vision), makeBrain(brain), MAX_STRENGTH, MAX_WATER, MAX_FOOD);
        player.placeAt(map.getSquare(0, startY));
        over = false;
        outcome = "";
    }

    private int askNumber(String prompt, int min, int max, int fallback) {
        while (true) {
            System.out.print(prompt);
            if (!in.hasNextLine()) {
                return fallback;
            }
            String line = in.nextLine().trim();
            if (line.isEmpty()) {
                return fallback;
            }
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // fall through and ask again
            }
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }

    private int askDifficulty() {
        while (true) {
            System.out.print("Difficulty (easy/medium/hard) [medium]: ");
            if (!in.hasNextLine()) {
                return Map.MEDIUM;
            }
            String line = in.nextLine().trim().toLowerCase();
            if (line.isEmpty()) {
                return Map.MEDIUM;
            }
            for (int i = 0; i < DIFFICULTIES.length; i++) {
                if (DIFFICULTIES[i].startsWith(line)) {
                    return i + 1;
                }
            }
            System.out.println("Please type easy, medium or hard.");
        }
    }

    /** Returns the chosen index, or a random one if the user just presses Enter. */
    private int askChoice(String what, String[] options) {
        String menu = "";
        for (int i = 0; i < options.length; i++) {
            menu += "  " + (i + 1) + ") " + options[i];
        }
        System.out.println("Choose a " + what + ":" + menu);
        int choice = askNumber(what + " [Enter = random]: ", 1, options.length, 0);
        return choice == 0 ? random.nextInt(options.length) : choice - 1;
    }

    public static Vision makeVision(int index) {
        if (index == 0) {
            return new FocusedVision();
        } else if (index == 1) {
            return new CautiousVision();
        } else if (index == 2) {
            return new KeenEyedVision();
        }
        return new FarSightVision();
    }

    public static Brain makeBrain(int index) {
        return index == 0 ? new SafeBrain() : new FastBrain();
    }

    /** Text mode: prints the map and what happened each turn until the game ends. */
    public void run() {
        System.out.println();
        System.out.println("Legend: P player  W water  F food  G gold  T trader");
        System.out.println("        . plains  f forest  d desert  s swamp  M mountain");
        System.out.println(drawMap());
        System.out.println("Start: " + status());
        while (!over) {
            step();
            System.out.println("===== Turn " + player.getTurn() + " =====");
            System.out.print(drawMap());
            for (String event : player.getEvents()) {
                System.out.println(event);
            }
            System.out.println("Now: " + status());
            System.out.println();
        }
        System.out.println("RESULT: " + getResult());
    }

    /** Plays one turn and checks if the game is over. Shared by text mode and the GUI. */
    public void step() {
        if (over) {
            return;
        }
        player.takeTurn(map);
        if (player.getX() == map.getWidth() - 1) {
            finish("made it across in " + player.getTurn() + " turns!");
        } else if (!player.isAlive()) {
            finish("ran out of " + (player.getWater() <= 0 ? "water" : "food") + " on turn " + player.getTurn());
        } else if (player.getTurn() >= maxTurns) {
            finish("ran out of time after " + maxTurns + " turns");
        }
    }

    private void finish(String text) {
        over = true;
        outcome = text;
    }

    public String status() {
        return "Strength " + player.getStrength() + "/" + player.getMaxStrength()
                + " | Water " + player.getWater() + "/" + player.getMaxWater()
                + " | Food " + player.getFood() + "/" + player.getMaxFood() + " | Gold " + player.getGold();
    }

    public String drawMap() {
        String text = "";
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                boolean here = player != null && player.getX() == x && player.getY() == y;
                text += (here ? 'P' : map.getSquare(x, y).getSymbol()) + " ";
            }
            text += "\n";
        }
        return text;
    }

    /** Bonus mode: sends every Vision and Brain combination through the same map. */
    public void runAll() {
        startPlayer(0, 0);
        System.out.println();
        System.out.println(drawMap());
        String format = "%-15s %-10s %5s %5s %5s %4s  %s%n";
        System.out.printf(format, "Vision", "Brain", "Str", "Water", "Food", "Gold", "Result");
        int made = 0;
        for (int v = 0; v < VISIONS.length; v++) {
            for (int b = 0; b < BRAINS.length; b++) {
                startPlayer(v, b);
                while (!over) {
                    step();
                }
                if (player.getX() == map.getWidth() - 1) {
                    made++;
                }
                System.out.printf(format, VISIONS[v], BRAINS[b], player.getStrength(), player.getWater(),
                        player.getFood(), player.getGold(), outcome);
            }
        }
        System.out.println(made + " of " + (VISIONS.length * BRAINS.length) + " combinations made it across.");
    }

    public List<String> getEvents() {
        return player.getEvents();
    }

    public boolean isOver() {
        return over;
    }

    public String getResult() {
        return "The player " + outcome;
    }

    public Map getMap() {
        return map;
    }

    public Player getPlayer() {
        return player;
    }

    public int getDifficulty() {
        return difficulty;
    }
}
