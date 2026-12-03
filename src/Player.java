import java.util.ArrayList;
import java.util.List;

/** The survivor trying to cross the map from the west edge to the east edge. */
public class Player {
    private static final int MAX_TRADE_ROUNDS = 4;

    private int maxStrength;
    private int maxWater;
    private int maxFood;
    private int strength;
    private int water;
    private int food;
    private int gold;
    private int x;
    private int y;
    private int turn;
    private int restWater;
    private int restFood;
    private Vision vision;
    private Brain brain;
    private List<Square> trail = new ArrayList<>();
    private List<String> events = new ArrayList<>();

    public Player(Vision vision, Brain brain, int maxStrength, int maxWater, int maxFood) {
        this.vision = vision;
        this.brain = brain;
        this.maxStrength = maxStrength;
        this.maxWater = maxWater;
        this.maxFood = maxFood;
        strength = maxStrength;
        water = maxWater;
        food = maxFood;
    }

    public void placeAt(Square start) {
        x = start.getX();
        y = start.getY();
        trail.clear();
        trail.add(start);
    }

    public void takeTurn(Map map) {
        turn++;
        events.clear();
        brain.makeMove(this, map);
    }

    /** The player can only enter a square if they can pay all three terrain costs. */
    public boolean canEnter(Square square) {
        if (square == null) {
            return false;
        }
        Terrain t = square.getTerrain();
        return strength >= t.getMoveCost() && water >= t.getWaterCost() && food >= t.getFoodCost();
    }

    public boolean move(Move dir, Map map) {
        Square next = map.getSquare(x + dir.getDx(), y + dir.getDy());
        if (!canEnter(next)) {
            return false;
        }
        Terrain t = next.getTerrain();
        strength -= t.getMoveCost();
        water -= t.getWaterCost();
        food -= t.getFoodCost();
        x = next.getX();
        y = next.getY();
        trail.add(next);
        addEvent("Moved " + dir + " into " + t.getName() + " (-" + t.getMoveCost() + " strength, -"
                + t.getWaterCost() + " water, -" + t.getFoodCost() + " food)");
        return true;
    }

    /** Staying regains 2 strength and uses half the square's water and food cost. */
    public void stay(Map map) {
        Terrain t = map.getSquare(x, y).getTerrain();
        strength = Math.min(maxStrength, strength + 2);
        // odd halves are saved up, so two rests on plains cost 1 water
        restWater += t.getWaterCost();
        restFood += t.getFoodCost();
        water = Math.max(0, water - restWater / 2);
        food = Math.max(0, food - restFood / 2);
        restWater %= 2;
        restFood %= 2;
        addEvent("Stayed in " + t.getName() + " (+2 strength)");
    }

    public void collectItems(Map map) {
        for (Item item : map.getSquare(x, y).getItems()) {
            item.collect(this);
        }
    }

    /** Haggles with a trader, following the propose / counter / accept sequence. */
    public void trade(Trader trader) {
        if (trader.getState() == Trader.State.QUIT) {
            addEvent("The trader here is still angry and refuses to trade");
            return;
        }
        Offer offer = makeOffer();
        if (offer == null) {
            addEvent("Met a trader but has nothing to trade for");
            return;
        }
        for (int round = 1; round <= MAX_TRADE_ROUNDS; round++) {
            addEvent("  Player offers: " + offer);
            Offer reply = trader.respond(offer);
            if (trader.getState() == Trader.State.ACCEPTED) {
                updateSupplies(offer);
                addEvent("  Trader accepts. Now water " + water + ", food " + food + ", gold " + gold);
                trader.finish();
                return;
            }
            if (trader.getState() == Trader.State.QUIT) {
                addEvent("  Trader loses patience and quits trading for good");
                return;
            }
            addEvent("  Trader counters: " + reply);
            offer = nextOffer(offer, reply);
            if (offer == null) {
                addEvent("  Player rejects the counter offer");
                trader.finish();
                return;
            }
        }
        addEvent("  Player gives up haggling and walks away");
        trader.finish();
    }

    /** Starts low: asks for what it needs and offers a little of what it has spare. */
    private Offer makeOffer() {
        boolean wantWater = water * maxFood <= food * maxWater;
        int current = wantWater ? water : food;
        int max = wantWater ? maxWater : maxFood;
        if (current * 10 >= max * 6) {
            return null;
        }
        int want = Math.min(4, max - current);
        int wantW = wantWater ? want : 0;
        int wantF = wantWater ? 0 : want;
        if (gold > 0) {
            return new Offer(0, 0, 1, wantF, wantW, 0);
        }
        int spare = wantWater ? food - maxFood / 2 : water - maxWater / 2;
        if (spare < 2) {
            return null;
        }
        int give = Math.min(spare, Math.max(1, want / 2));
        return new Offer(wantWater ? give : 0, wantWater ? 0 : give, 0, wantF, wantW, 0);
    }

    /** Re-offers the trader's counter if it is affordable, otherwise asks for one less. */
    private Offer nextOffer(Offer mine, Offer counter) {
        if (canAfford(counter)) {
            return counter;
        }
        Offer next = mine.copy();
        if (next.getWantWater() > 0) {
            next.setWantWater(next.getWantWater() - 1);
        } else {
            next.setWantFood(next.getWantFood() - 1);
        }
        return next.wantValue() > 0 ? next : null;
    }

    /** Affordable means the player keeps at least a third of the supply it pays with. */
    private boolean canAfford(Offer offer) {
        return offer.getGiveGold() <= gold
                && food - offer.getGiveFood() >= maxFood / 3
                && water - offer.getGiveWater() >= maxWater / 3;
    }

    private void updateSupplies(Offer offer) {
        gold -= offer.getGiveGold();
        food -= offer.getGiveFood();
        water -= offer.getGiveWater();
        addFood(offer.getWantFood());
        addWater(offer.getWantWater());
        gold += offer.getWantGold();
    }

    /** Adds food without going over the maximum, and returns how much was actually added. */
    public int addFood(int amount) {
        int before = food;
        food = Math.min(maxFood, food + amount);
        return food - before;
    }

    public int addWater(int amount) {
        int before = water;
        water = Math.min(maxWater, water + amount);
        return water - before;
    }

    public void addGold(int amount) {
        gold += amount;
    }

    public boolean isAlive() {
        return water > 0 && food > 0;
    }

    public void addEvent(String text) {
        events.add(text);
    }

    public List<String> getEvents() {
        return events;
    }

    public List<Square> getTrail() {
        return trail;
    }

    public int getStrength() {
        return strength;
    }

    public int getWater() {
        return water;
    }

    public int getFood() {
        return food;
    }

    public int getGold() {
        return gold;
    }

    public int getMaxStrength() {
        return maxStrength;
    }

    public int getMaxWater() {
        return maxWater;
    }

    public int getMaxFood() {
        return maxFood;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getTurn() {
        return turn;
    }

    public Vision getVision() {
        return vision;
    }

    public Brain getBrain() {
        return brain;
    }
}
