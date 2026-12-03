/** A calm trader who always wants the same small cut and lets the player haggle for a while. */
public class FairTrader extends Trader {

    public FairTrader() {
        super(5);
    }

    @Override
    protected int getFee() {
        return 1;
    }
}
