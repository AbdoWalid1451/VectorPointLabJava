package services;

import models.Point;

/**
 * Point operations.
 *
 * Convention (required by the assignment): point addition and subtraction are performed
 * COMPONENT-WISE IN CARTESIAN SPACE, i.e. points are treated as position vectors from the
 * origin. Points entered in cylindrical or spherical coordinates are converted to Cartesian
 * first and the result is converted back to the output system chosen by the user. Adding
 * cylindrical/spherical coordinates directly (ρ1 + ρ2, φ1 + φ2, ...) would be meaningless.
 */
public final class PointOperationsService {
    private PointOperationsService() {
    }

    private static Point cleaned(Point p) {
        double scale = Math.max(Math.abs(p.x()), Math.max(Math.abs(p.y()), Math.abs(p.z())));
        return new Point(CoordinateService.clean(p.x(), scale),
                CoordinateService.clean(p.y(), scale),
                CoordinateService.clean(p.z(), scale));
    }

    public static Point add(Point a, Point b) {
        return cleaned(new Point(a.x() + b.x(), a.y() + b.y(), a.z() + b.z()));
    }

    public static Point subtract(Point a, Point b) {
        return cleaned(new Point(a.x() - b.x(), a.y() - b.y(), a.z() - b.z()));
    }
}
