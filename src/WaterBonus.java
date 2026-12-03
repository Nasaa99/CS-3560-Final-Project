/** Extra water, like a puddle (one-time) or a stream (repeating). */
public class WaterBonus extends Item {

    public WaterBonus(int amount, boolean repeating) {
        super(amount, repeating);
    }

    @Override
    protected void give(Player p) {
        int got = p.addWater(amount);
        p.addEvent("Collected water bonus: +" + got + " water" + repeatNote());
    }

    @Override
    public char getSymbol() {
        return 'W';
    }

    @Override
    public String getName() {
        return "water";
    }
}
