/** Decides each turn whether the player moves or rests. Follows the Brain state diagram. */
public abstract class Brain {

    /** True if a supply is low enough that the brain should go looking for more. */
    protected abstract boolean isLow(int current, int max);

    protected abstract boolean needsRest(Player player);

    /** Picks between the closest and second closest bonus. */
    protected abstract Path pickSupply(Path closest, Path second);

    protected abstract Path headEast(Player player, Map map);

    public void makeMove(Player player, Map map) {
        Path path = checkSupplies(player, map);
        if (path != null && !canFollow(player, map, path)) {
            path = fallback(player, map);
        }
        if (path == null) {
            player.stay(map);
        } else {
            player.move(path.getFirstMove(), map);
        }
        player.collectItems(map);
    }

    /** Returns the path to follow, or null to rest this turn. */
    private Path checkSupplies(Player player, Map map) {
        Square here = map.getSquare(player.getX(), player.getY());
        boolean waterLow = isLow(player.getWater(), player.getMaxWater());
        boolean foodLow = isLow(player.getFood(), player.getMaxFood());
        // deal with whichever supply is lower (as a fraction of its max) first
        boolean waterFirst = player.getWater() * player.getMaxFood() <= player.getFood() * player.getMaxWater();
        String note = "";
        for (boolean water : new boolean[] { waterFirst, !waterFirst }) {
            boolean low = water ? waterLow : foodLow;
            boolean otherLow = water ? foodLow : waterLow;
            String name = water ? "water" : "food";
            if (!low) {
                continue;
            }
            if (here.hasRepeating(water ? 'W' : 'F') && !otherLow) {
                return rest(player, name + " low -> staying to use the repeating " + name + " bonus");
            }
            Path path = findSupply(player, map, water);
            if (path != null) {
                return path;
            }
            note += name + " low, none in sight -> ";
        }
        if (needsRest(player)) {
            String strength = player.getStrength() + "/" + player.getMaxStrength();
            return rest(player, note + "strength low (" + strength + ") -> resting");
        }
        Path path = headEast(player, map);
        if (path == null) {
            return rest(player, note + "nothing visible to the east -> resting");
        }
        say(player, (note.isEmpty() ? "supplies OK -> " : note) + "heading east " + path);
        return path;
    }

    /** Looks for a water or food bonus, or a trader if the player has gold to spend. */
    private Path findSupply(Player player, Map map, boolean water) {
        Vision vision = player.getVision();
        int x = player.getX();
        int y = player.getY();
        String name = water ? "water" : "food";
        String level = water ? player.getWater() + "/" + player.getMaxWater()
                : player.getFood() + "/" + player.getMaxFood();
        Path path;
        if (water) {
            path = pickSupply(vision.closestWater(map, x, y), vision.secondClosestWater(map, x, y));
        } else {
            path = pickSupply(vision.closestFood(map, x, y), vision.secondClosestFood(map, x, y));
        }
        if (path != null) {
            say(player, name + " low (" + level + ") -> heading to " + name + " bonus " + path);
            return path;
        }
        if (player.getGold() > 0) {
            path = pickSupply(vision.closestTrader(map, x, y), vision.secondClosestTrader(map, x, y));
            if (path != null) {
                say(player, name + " low (" + level + ") -> heading to a trader to buy " + name + " " + path);
            }
        }
        return path;
    }

    private Path fallback(Player player, Map map) {
        Path easy = player.getVision().easiestPath(map, player.getX(), player.getY());
        if (easy != null && canFollow(player, map, easy)) {
            say(player, "can't afford that step -> taking the easiest square " + easy);
            return easy;
        }
        return rest(player, "can't afford any step -> resting");
    }

    private boolean canFollow(Player player, Map map, Path path) {
        Move move = path.getFirstMove();
        return player.canEnter(map.getSquare(player.getX() + move.getDx(), player.getY() + move.getDy()));
    }

    private Path rest(Player player, String reason) {
        say(player, reason);
        return null;
    }

    private void say(Player player, String text) {
        player.addEvent("Brain: " + text);
    }

    public String getName() {
        return getClass().getSimpleName();
    }
}
