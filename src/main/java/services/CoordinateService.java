package services;

import models.CoordinateSystem;
import models.Point;

/**
 * Point-coordinate conversions between Cartesian, cylindrical and spherical.
 *
 * IMPORTANT: these formulas convert the coordinates of a POINT. They must NOT be used to
 * convert vector components - see {@link VectorCoordinateService} for that.
 *
 * Conventions (documented in the README):
 * - Radian-level functions use radians; the toCartesian / fromCartesian wrappers used by the
 *   controllers use degrees.
 * - phi = atan2(y, x), so phi lies in (-180°, 180°].
 * - theta = acos(z / r), so theta lies in [0°, 180°].
 * - On the Z axis (rho = 0) cylindrical phi is undefined -> phi = 0.
 * - At the spherical poles (theta = 0° or 180°) phi is not unique -> phi = 0.
 * - At the origin the spherical angles are undefined -> r = 0, theta = 0, phi = 0.
 * - Values whose magnitude is below ABS_TOL (1e-12, scaled by the size of the point when larger
 *   than 1) are treated as exactly zero. This removes noise such as cos(90°) = 6e-17 and -0.0.
 */
public final class CoordinateService {
    public static final double ABS_TOL = 1e-12;
    private static final double ANGLE_TOL_DEG = 1e-9;

    private CoordinateService() {
    }

    /** Clamp value to [low, high] (protects acos/asin against round-off). */
    public static double clamp(double value, double low, double high) {
        return Math.max(low, Math.min(high, value));
    }

    /** Returns 0.0 for values that are numerically zero (also removes -0.0). */
    public static double clean(double value, double scale) {
        if (Math.abs(value) <= ABS_TOL * Math.max(1.0, scale)) {
            return 0.0;
        }
        return value;
    }

    public static double clean(double value) {
        return clean(value, 1.0);
    }

    private static double scaleOf(Point p) {
        return Math.max(Math.abs(p.x()), Math.max(Math.abs(p.y()), Math.abs(p.z())));
    }

    // ------------------------------------------------------------------ //
    // Radian-level conversions
    // ------------------------------------------------------------------ //

    /** (x, y, z) -> (rho, phi[rad], z). */
    public static double[] cartesianToCylindrical(Point p) {
        double scale = scaleOf(p);
        double x = clean(p.x(), scale);
        double y = clean(p.y(), scale);
        double z = clean(p.z(), scale);
        double rho = Math.hypot(x, y);
        if (rho == 0.0) {
            return new double[]{0.0, 0.0, z}; // on the Z axis: phi := 0
        }
        return new double[]{rho, Math.atan2(y, x), z};
    }

    /** (rho, phi[rad], z) -> Point. */
    public static Point cylindricalToCartesian(double rho, double phi, double z) {
        double x = rho * Math.cos(phi);
        double y = rho * Math.sin(phi);
        double scale = Math.max(Math.abs(rho), Math.abs(z));
        return new Point(clean(x, scale), clean(y, scale), clean(z, scale));
    }

    /** (x, y, z) -> (r, theta[rad], phi[rad]). */
    public static double[] cartesianToSpherical(Point p) {
        double scale = scaleOf(p);
        double x = clean(p.x(), scale);
        double y = clean(p.y(), scale);
        double z = clean(p.z(), scale);
        double r = Math.sqrt(x * x + y * y + z * z);
        if (r == 0.0) {
            return new double[]{0.0, 0.0, 0.0}; // origin: angles undefined -> 0
        }
        double theta = Math.acos(clamp(z / r, -1.0, 1.0));
        double rho = Math.hypot(x, y);
        if (rho <= ABS_TOL * Math.max(1.0, r)) {
            return new double[]{r, theta, 0.0}; // pole: phi := 0
        }
        return new double[]{r, theta, Math.atan2(y, x)};
    }

    /** (r, theta[rad], phi[rad]) -> Point. */
    public static Point sphericalToCartesian(double r, double theta, double phi) {
        double x = r * Math.sin(theta) * Math.cos(phi);
        double y = r * Math.sin(theta) * Math.sin(phi);
        double z = r * Math.cos(theta);
        return new Point(clean(x, r), clean(y, r), clean(z, r));
    }

    // ------------------------------------------------------------------ //
    // Degree-level wrappers used by controllers
    // ------------------------------------------------------------------ //

    /** Throws {@link MathDomainException} when the numbers are not a valid point. */
    public static void validatePointValues(CoordinateSystem system, double[] values) {
        if (values.length != 3) {
            throw new MathDomainException("A point needs exactly three values.");
        }
        for (double v : values) {
            if (!Double.isFinite(v)) {
                throw new MathDomainException("Values must be finite numbers.");
            }
        }
        if (system == CoordinateSystem.CYLINDRICAL && values[0] < 0) {
            throw new MathDomainException("ρ must be ≥ 0 (got " + fmt(values[0]) + ").");
        }
        if (system == CoordinateSystem.SPHERICAL) {
            if (values[0] < 0) {
                throw new MathDomainException("r must be ≥ 0 (got " + fmt(values[0]) + ").");
            }
            if (!(-ANGLE_TOL_DEG <= values[1] && values[1] <= 180.0 + ANGLE_TOL_DEG)) {
                throw new MathDomainException("θ must be between 0° and 180° (got " + fmt(values[1]) + "°).");
            }
        }
    }

    private static String fmt(double v) {
        if (v == Math.rint(v) && Math.abs(v) < 1e15) {
            return String.valueOf((long) v);
        }
        return String.valueOf(v);
    }

    /** Converts point coordinates (angles in degrees) to a Cartesian Point. */
    public static Point toCartesian(CoordinateSystem system, double[] values) {
        validatePointValues(system, values);
        double a = values[0];
        double b = values[1];
        double c = values[2];
        switch (system) {
            case CARTESIAN:
                return new Point(a, b, c);
            case CYLINDRICAL:
                return cylindricalToCartesian(a, Math.toRadians(b), c);
            default:
                double theta = clamp(b, 0.0, 180.0);
                return sphericalToCartesian(a, Math.toRadians(theta), Math.toRadians(c));
        }
    }

    /** Expresses a Cartesian point in {@code system} (angles returned in degrees). */
    public static double[] fromCartesian(CoordinateSystem system, Point p) {
        switch (system) {
            case CARTESIAN: {
                double scale = scaleOf(p);
                return new double[]{clean(p.x(), scale), clean(p.y(), scale), clean(p.z(), scale)};
            }
            case CYLINDRICAL: {
                double[] c = cartesianToCylindrical(p);
                return new double[]{c[0], Math.toDegrees(c[1]), c[2]};
            }
            default: {
                double[] s = cartesianToSpherical(p);
                return new double[]{s[0], Math.toDegrees(s[1]), Math.toDegrees(s[2])};
            }
        }
    }

    /** Returns a note when a documented convention was needed for this point, otherwise null. */
    public static String conventionNote(CoordinateSystem system, Point p) {
        double scale = scaleOf(p);
        boolean onAxis = Math.hypot(clean(p.x(), scale), clean(p.y(), scale)) == 0.0;
        boolean atOrigin = onAxis && clean(p.z(), scale) == 0.0;
        if (system == CoordinateSystem.CYLINDRICAL && onAxis) {
            return "The point lies on the Z axis: cylindrical φ is undefined, convention φ = 0° is used.";
        }
        if (system == CoordinateSystem.SPHERICAL) {
            if (atOrigin) {
                return "The point is the origin: θ and φ are undefined, convention θ = 0°, φ = 0° is used.";
            }
            if (onAxis) {
                return "The point lies on a pole (Z axis): φ is not unique, convention φ = 0° is used.";
            }
        }
        return null;
    }
}
