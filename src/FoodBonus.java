/** Extra food, like berries (one-time) or a herd of animals (repeating). */
public class FoodBonus extends Item {

    public FoodBonus(int amount, boolean repeating) {
        super(amount, repeating);
    }

    @Override
    protected void give(Player p) {
        int got = p.addFood(amount);
        p.addEvent("Collected food bonus: +" + got + " food" + repeatNote());
    }

    @Override
    public char getSymbol() {
        return 'F';
    }

    @Override
    public String getName() {
        return "food";
    }
}
