package controllers;

/** Which point the result is expressed at (its local unit vectors define the output components). */
public enum EvaluationPoint {
    AT_A("Vector A's point"),
    AT_B("Vector B's point"),
    OTHER("Another point");

    private final String label;

    EvaluationPoint(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
