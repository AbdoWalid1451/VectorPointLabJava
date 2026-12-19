package models;

/**
 * A vector, always stored as Cartesian (Vx, Vy, Vz).
 * Cylindrical / spherical components are only a representation that depends on the
 * evaluation point; see {@code VectorCoordinateService}.
 */
public record Vector(double x, double y, double z) {

    public double[] asArray() {
        return new double[]{x, y, z};
    }
}
