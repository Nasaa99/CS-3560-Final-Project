/** A pile of gold coins the player can use for trading. Never repeating. */
public class GoldBonus extends Item {

    public GoldBonus(int amount) {
        super(amount, false);
    }

    @Override
    protected void give(Player p) {
        p.addGold(amount);
        p.addEvent("Collected gold bonus: +" + amount + " gold");
    }

    @Override
    public char getSymbol() {
        return 'G';
    }

    @Override
    public String getName() {
        return "gold";
    }
}
