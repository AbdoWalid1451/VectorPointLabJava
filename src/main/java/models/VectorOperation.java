package models;

import java.util.ArrayList;
import java.util.List;

/** Operations offered by the Vector Lab. */
public enum VectorOperation {
    ADD("Addition  (A + B)"),
    SUBTRACT("Subtraction  (A − B)"),
    DOT("Dot product  (A · B)"),
    CROSS("Cross product  (A × B)"),
    MAGNITUDE("Magnitude  |A|"),
    NORMALIZE("Normalization  A / |A|"),
    TRANSFORM("Transformation  (A → output)");

    private final String label;

    VectorOperation(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public String shortName() {
        return label.split("  ")[0];
    }

    /** Unary operations only need vector A. */
    public boolean isUnary() {
        return this == MAGNITUDE || this == NORMALIZE || this == TRANSFORM;
    }

    /** Scalar operations return a number instead of a vector. */
    public boolean isScalar() {
        return this == DOT || this == MAGNITUDE;
    }

    /** Scalar results have no components, so no output coordinate system applies. */
    public boolean usesOutputSystem() {
        return !isScalar();
    }

    public static VectorOperation fromLabel(String label) {
        for (VectorOperation member : values()) {
            if (member.label.equals(label)) {
                return member;
            }
        }
        throw new IllegalArgumentException("Unknown vector operation: '" + label + "'");
    }

    public static List<String> labels() {
        List<String> out = new ArrayList<>();
        for (VectorOperation member : values()) {
            out.add(member.label);
        }
        return out;
    }
}
