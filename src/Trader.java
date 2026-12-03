/** A person on a square who trades food, water and gold. Follows the Trader state diagram. */
public abstract class Trader extends Item {

    public enum State { IDLE, EVALUATING, ACCEPTED, COUNTERING, QUIT }

    protected int patience;
    protected State state = State.IDLE;
    private int startPatience;

    public Trader(int patience) {
        super(0, true);
        this.patience = patience;
        this.startPatience = patience;
    }

    /** Looks at an offer and returns it if accepted, a counter offer, or null if the trader quits. */
    public Offer respond(Offer offer) {
        if (state == State.QUIT) {
            return null;
        }
        if (state == State.IDLE) {
            startTrade();
        }
        state = State.EVALUATING;
        if (isFair(offer)) {
            state = State.ACCEPTED;
            return offer;
        }
        if (patience <= 0) {
            state = State.QUIT;
            return null;
        }
        patience--;
        state = State.COUNTERING;
        return counter(offer);
    }

    /** The extra value the trader keeps on every deal, so trading is never free. */
    protected abstract int getFee();

    /** Called when a new trade starts. */
    protected void startTrade() {
    }

    public boolean isFair(Offer offer) {
        return offer.giveValue() >= offer.wantValue() + getFee();
    }

    /** Keeps what the player asked for but raises the price until it is fair. */
    protected Offer counter(Offer offer) {
        Offer counter = offer.copy();
        int missing = offer.wantValue() + getFee() - offer.giveValue();
        if (offer.getGiveGold() > 0) {
            int extraGold = (missing + Offer.GOLD_VALUE - 1) / Offer.GOLD_VALUE;
            counter.setGiveGold(offer.getGiveGold() + extraGold);
        } else if (offer.getGiveFood() >= offer.getGiveWater()) {
            counter.setGiveFood(offer.getGiveFood() + missing);
        } else {
            counter.setGiveWater(offer.getGiveWater() + missing);
        }
        return counter;
    }

    /** Back to Idle after a deal or a rejection. A trader that quit stays quit. */
    public void finish() {
        if (state != State.QUIT) {
            state = State.IDLE;
            patience = startPatience;
        }
    }

    @Override
    protected void give(Player p) {
        p.trade(this);
    }

    @Override
    public void reset() {
        super.reset();
        state = State.IDLE;
        patience = startPatience;
    }

    public State getState() {
        return state;
    }

    @Override
    public char getSymbol() {
        return 'T';
    }

    @Override
    public String getName() {
        return "trader";
    }
}
