package models;

import java.util.ArrayList;
import java.util.List;

/** Operations offered by the Point Lab. */
public enum PointOperation {
    ADD("Addition  (A + B)"),
    SUBTRACT("Subtraction  (A − B)"),
    TRANSFORM("Transformation  (A → output)");

    private final String label;

    PointOperation(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Short name such as "Addition" (label without the formula). */
    public String shortName() {
        return label.split("  ")[0];
    }

    /** Unary operations only need point A. */
    public boolean isUnary() {
        return this == TRANSFORM;
    }

    public static PointOperation fromLabel(String label) {
        for (PointOperation member : values()) {
            if (member.label.equals(label)) {
                return member;
            }
        }
        throw new IllegalArgumentException("Unknown point operation: '" + label + "'");
    }

    public static List<String> labels() {
        List<String> out = new ArrayList<>();
        for (PointOperation member : values()) {
            out.add(member.label);
        }
        return out;
    }
}
