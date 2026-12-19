package controllers;

/** Application settings shared between the UI and the controllers. */
public class Settings {
    public static final int MIN_DECIMALS = 0;
    public static final int MAX_DECIMALS = 12;

    private int decimals;

    public Settings() {
        this(4);
    }

    public Settings(int decimals) {
        this.decimals = 4;
        setDecimals(decimals);
    }

    public int decimals() {
        return decimals;
    }

    public void setDecimals(int value) {
        decimals = Math.max(MIN_DECIMALS, Math.min(MAX_DECIMALS, value));
    }
}
