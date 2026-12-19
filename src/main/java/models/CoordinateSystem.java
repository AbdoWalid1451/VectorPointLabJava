package models;

import java.util.ArrayList;
import java.util.List;

/** The three supported 3D coordinate systems plus the labels used for each of them. */
public enum CoordinateSystem {
    CARTESIAN("Cartesian",
            new String[]{"x", "y", "z"},
            new String[]{"Vx", "Vy", "Vz"},
            new int[]{},
            new String[]{"ex", "ey", "ez"}),
    CYLINDRICAL("Cylindrical",
            new String[]{"ρ", "φ", "z"},
            new String[]{"Vρ", "Vφ", "Vz"},
            new int[]{1},
            new String[]{"eρ", "eφ", "ez"}),
    SPHERICAL("Spherical",
            new String[]{"r", "θ", "φ"},
            new String[]{"Vr", "Vθ", "Vφ"},
            new int[]{1, 2},
            new String[]{"er", "eθ", "eφ"});

    private final String label;
    private final String[] pointLabels;
    private final String[] vectorLabels;
    private final int[] pointAngleIndices;
    private final String[] basisNames;

    CoordinateSystem(String label, String[] pointLabels, String[] vectorLabels,
                     int[] pointAngleIndices, String[] basisNames) {
        this.label = label;
        this.pointLabels = pointLabels;
        this.vectorLabels = vectorLabels;
        this.pointAngleIndices = pointAngleIndices;
        this.basisNames = basisNames;
    }

    public String label() {
        return label;
    }

    /** Labels used for the three numbers of a POINT in this system. */
    public String[] pointLabels() {
        return pointLabels.clone();
    }

    /** Labels used for the three components of a VECTOR in this system. */
    public String[] vectorLabels() {
        return vectorLabels.clone();
    }

    /** True when entry {@code index} of a POINT is an angle (degrees). Vector components are never angles. */
    public boolean isPointAngle(int index) {
        for (int i : pointAngleIndices) {
            if (i == index) {
                return true;
            }
        }
        return false;
    }

    /** Names of the local unit vectors of this system. */
    public String[] basisNames() {
        return basisNames.clone();
    }

    public static CoordinateSystem fromLabel(String label) {
        for (CoordinateSystem member : values()) {
            if (member.label.equals(label)) {
                return member;
            }
        }
        throw new IllegalArgumentException("Unknown coordinate system: '" + label + "'");
    }

    public static List<String> labels() {
        List<String> out = new ArrayList<>();
        for (CoordinateSystem member : values()) {
            out.add(member.label);
        }
        return out;
    }

    @Override
    public String toString() {
        return label;
    }
}
