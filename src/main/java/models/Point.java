package models;

/** A point in space, always stored as Cartesian (x, y, z). */
public record Point(double x, double y, double z) {

    public double[] asArray() {
        return new double[]{x, y, z};
    }
}
