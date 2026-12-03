import java.util.Random;

/** A trader whose price depends on their mood, and who quits for good if haggled with too much. */
public class MoodyTrader extends Trader {
    private Random random;
    private int mood;

    public MoodyTrader(Random random) {
        super(2);
        this.random = random;
    }

    @Override
    protected void startTrade() {
        // a new mood for each trade: 0 is generous, 3 is greedy
        mood = random.nextInt(4);
    }

    @Override
    protected int getFee() {
        return mood;
    }
}
