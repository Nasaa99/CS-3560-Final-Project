/** Rushes east: only refills when supplies are really low and only rests when it has to. */
public class FastBrain extends Brain {

    @Override
    protected boolean isLow(int current, int max) {
        return current < max * 3 / 10;
    }

    @Override
    protected boolean needsRest(Player player) {
        return player.getStrength() < 3;
    }

    /** Takes the second closest bonus if it is further east and only one step longer. */
    @Override
    protected Path pickSupply(Path closest, Path second) {
        if (second != null && second.getTarget().getX() > closest.getTarget().getX()
                && second.getLength() <= closest.getLength() + 1) {
            return second;
        }
        return closest;
    }

    @Override
    protected Path headEast(Player player, Map map) {
        return player.getVision().furthestEast(map, player.getX(), player.getY());
    }
}
