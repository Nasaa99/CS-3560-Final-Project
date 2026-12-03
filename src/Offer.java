/** A trade proposal: what the player gives and what the player wants back. */
public class Offer {
    public static final int GOLD_VALUE = 2;

    private int giveFood;
    private int giveWater;
    private int giveGold;
    private int wantFood;
    private int wantWater;
    private int wantGold;

    public Offer(int giveFood, int giveWater, int giveGold, int wantFood, int wantWater, int wantGold) {
        this.giveFood = giveFood;
        this.giveWater = giveWater;
        this.giveGold = giveGold;
        this.wantFood = wantFood;
        this.wantWater = wantWater;
        this.wantGold = wantGold;
    }

    public Offer copy() {
        return new Offer(giveFood, giveWater, giveGold, wantFood, wantWater, wantGold);
    }

    /** Food and water count 1 each, gold counts GOLD_VALUE. */
    public int giveValue() {
        return giveFood + giveWater + giveGold * GOLD_VALUE;
    }

    public int wantValue() {
        return wantFood + wantWater + wantGold * GOLD_VALUE;
    }

    @Override
    public String toString() {
        return "give " + list(giveFood, giveWater, giveGold) + " for " + list(wantFood, wantWater, wantGold);
    }

    private String list(int food, int water, int gold) {
        String text = "";
        if (food > 0) {
            text += food + " food";
        }
        if (water > 0) {
            text += (text.isEmpty() ? "" : ", ") + water + " water";
        }
        if (gold > 0) {
            text += (text.isEmpty() ? "" : ", ") + gold + " gold";
        }
        return text.isEmpty() ? "nothing" : text;
    }

    public int getGiveFood() {
        return giveFood;
    }

    public int getGiveWater() {
        return giveWater;
    }

    public int getGiveGold() {
        return giveGold;
    }

    public int getWantFood() {
        return wantFood;
    }

    public int getWantWater() {
        return wantWater;
    }

    public int getWantGold() {
        return wantGold;
    }

    public void setGiveFood(int giveFood) {
        this.giveFood = giveFood;
    }

    public void setGiveWater(int giveWater) {
        this.giveWater = giveWater;
    }

    public void setGiveGold(int giveGold) {
        this.giveGold = giveGold;
    }

    public void setWantFood(int wantFood) {
        this.wantFood = wantFood;
    }

    public void setWantWater(int wantWater) {
        this.wantWater = wantWater;
    }
}
