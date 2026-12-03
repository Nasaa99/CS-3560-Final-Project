/** Plays it safe: refills early, rests often and prefers cheap ground. */
public class SafeBrain extends Brain {

    @Override
    protected boolean isLow(int current, int max) {
        return current < max / 2;
    }

    @Override
    protected boolean needsRest(Player player) {
        return player.getStrength() < player.getMaxStrength() * 2 / 5;
    }

    @Override
    protected Path pickSupply(Path closest, Path second) {
        return closest;
    }

    /** Takes the cheapest visible square if it is east of the player, otherwise the furthest east. */
    @Override
    protected Path headEast(Player player, Map map) {
        Path easy = player.getVision().easiestPath(map, player.getX(), player.getY());
        if (easy != null && easy.getTarget().getX() > player.getX()) {
            return easy;
        }
        return player.getVision().furthestEast(map, player.getX(), player.getY());
    }
}
