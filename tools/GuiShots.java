import javax.swing.SwingUtilities;

/** Saves GUI screenshots (start, a trade, the result) for seed 426 without showing the window. */
public class GuiShots {

    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : "screenshots";
        SwingUtilities.invokeAndWait(() -> {
            try {
                takeShots(dir);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        System.exit(0);
    }

    private static void takeShots(String dir) throws Exception {
        WSS game = new WSS(426);
        game.makeMap(20, 10, Map.MEDIUM);
        game.startPlayer(3, 0);
        GameWindow window = new GameWindow(game, false);
        window.saveImage(dir + "/gui-1-start.png");
        while (!game.isOver() && !hasTrade(game)) {
            window.step();
        }
        window.saveImage(dir + "/gui-2-trade.png");
        while (!game.isOver()) {
            window.step();
        }
        window.saveImage(dir + "/gui-3-result.png");
    }

    private static boolean hasTrade(WSS game) {
        for (String event : game.getEvents()) {
            if (event.contains("Trader counters")) {
                return true;
            }
        }
        return false;
    }
}
