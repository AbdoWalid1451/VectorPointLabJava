package services;

import models.Vector;

/**
 * Vector operations. All operands are Cartesian {@link Vector} objects.
 *
 * The controllers first bring every input vector to Cartesian components at the common
 * evaluation point P, call these functions, and convert the result back.
 */
public final class VectorOperationsService {
    private VectorOperationsService() {
    }

    public static Vector add(Vector a, Vector b) {
        return new Vector(a.x() + b.x(), a.y() + b.y(), a.z() + b.z());
    }

    public static Vector subtract(Vector a, Vector b) {
        return new Vector(a.x() - b.x(), a.y() - b.y(), a.z() - b.z());
    }

    public static double dot(Vector a, Vector b) {
        return a.x() * b.x() + a.y() * b.y() + a.z() * b.z();
    }

    public static Vector cross(Vector a, Vector b) {
        return new Vector(
                a.y() * b.z() - a.z() * b.y(),
                a.z() * b.x() - a.x() * b.z(),
                a.x() * b.y() - a.y() * b.x());
    }

    public static double magnitude(Vector a) {
        return Math.sqrt(a.x() * a.x() + a.y() * a.y() + a.z() * a.z());
    }

    /** Returns A / |A|. Throws {@link ZeroVectorException} for a zero vector. */
    public static Vector normalize(Vector a) {
        double m = magnitude(a);
        if (m <= CoordinateService.ABS_TOL) {
            throw new ZeroVectorException("Cannot normalize a zero vector (|A| = 0).");
        }
        return new Vector(a.x() / m, a.y() / m, a.z() / m);
    }

    /** Removes floating-point noise from a result vector. */
    public static Vector cleaned(Vector v) {
        double scale = Math.max(Math.abs(v.x()), Math.max(Math.abs(v.y()), Math.abs(v.z())));
        return new Vector(CoordinateService.clean(v.x(), scale),
                CoordinateService.clean(v.y(), scale),
                CoordinateService.clean(v.z(), scale));
    }
}
