package services;

import models.CoordinateSystem;
import models.Point;
import models.Vector;

/**
 * Conversion of VECTOR components between coordinate systems.
 *
 * Why this is different from converting point coordinates: cylindrical and spherical
 * components are the coefficients of the local orthonormal unit vectors at the evaluation
 * point P:
 *
 *     V = Vρ eρ + Vφ eφ + Vz ez        (cylindrical)
 *     V = Vr er + Vθ eθ + Vφ eφ        (spherical)
 *
 * These unit vectors change from point to point, so the same triple of numbers describes
 * different Cartesian vectors at different points. Therefore:
 *  1. the point P is converted to Cartesian,
 *  2. the local basis at P is computed,
 *  3. components -> Cartesian is a linear combination of the basis vectors,
 *  4. Cartesian -> components is a dot product with each (orthonormal) basis vector.
 *
 * Conventions: cylindrical basis on the Z axis: phi := 0; spherical basis at a pole:
 * phi := 0; spherical basis at the origin: undefined -> UndefinedBasisException.
 */
public final class VectorCoordinateService {
    private VectorCoordinateService() {
    }

    /** An orthonormal, right-handed basis expressed in Cartesian components. */
    public record Basis(Vector e1, Vector e2, Vector e3) {

        /** V = c1 e1 + c2 e2 + c3 e3 (Cartesian result). */
        public Vector combine(double[] c) {
            return new Vector(
                    c[0] * e1.x() + c[1] * e2.x() + c[2] * e3.x(),
                    c[0] * e1.y() + c[1] * e2.y() + c[2] * e3.y(),
                    c[0] * e1.z() + c[1] * e2.z() + c[2] * e3.z());
        }

        /** Components of v along each basis vector (dot products). */
        public double[] project(Vector v) {
            return new double[]{
                    v.x() * e1.x() + v.y() * e1.y() + v.z() * e1.z(),
                    v.x() * e2.x() + v.y() * e2.y() + v.z() * e2.z(),
                    v.x() * e3.x() + v.y() * e3.y() + v.z() * e3.z()};
        }
    }

    private static Vector unit(double x, double y, double z) {
        return new Vector(CoordinateService.clean(x), CoordinateService.clean(y), CoordinateService.clean(z));
    }

    // ------------------------------------------------------------------ //
    // Local bases
    // ------------------------------------------------------------------ //

    /** eρ, eφ, ez at p (φ := 0 on the Z axis). */
    public static Basis cylindricalBasis(Point p) {
        double phi = CoordinateService.cartesianToCylindrical(p)[1];
        double c = Math.cos(phi);
        double s = Math.sin(phi);
        return new Basis(unit(c, s, 0.0), unit(-s, c, 0.0), new Vector(0.0, 0.0, 1.0));
    }

    /** er, eθ, eφ at p (φ := 0 at the poles, undefined at the origin). */
    public static Basis sphericalBasis(Point p) {
        double[] sph = CoordinateService.cartesianToSpherical(p);
        double r = sph[0];
        double theta = sph[1];
        double phi = sph[2];
        if (r == 0.0) {
            throw new UndefinedBasisException(
                    "The spherical basis (er, eθ, eφ) is undefined at the origin. "
                            + "Choose an evaluation point P different from the origin, "
                            + "or use Cartesian/Cylindrical components.");
        }
        double st = Math.sin(theta);
        double ct = Math.cos(theta);
        double sp = Math.sin(phi);
        double cp = Math.cos(phi);
        return new Basis(unit(st * cp, st * sp, ct), unit(ct * cp, ct * sp, -st), unit(-sp, cp, 0.0));
    }

    /** Local basis of {@code system} at point p (identity for Cartesian). */
    public static Basis basisAt(CoordinateSystem system, Point p) {
        switch (system) {
            case CARTESIAN:
                return new Basis(new Vector(1, 0, 0), new Vector(0, 1, 0), new Vector(0, 0, 1));
            case CYLINDRICAL:
                return cylindricalBasis(p);
            default:
                return sphericalBasis(p);
        }
    }

    // ------------------------------------------------------------------ //
    // Component conversions
    // ------------------------------------------------------------------ //

    /** Vector components in {@code system} (at p) -> Cartesian components. */
    public static Vector toCartesian(CoordinateSystem system, double[] components, Point p) {
        if (components.length != 3) {
            throw new MathDomainException("Vector components must be three finite numbers.");
        }
        for (double c : components) {
            if (!Double.isFinite(c)) {
                throw new MathDomainException("Vector components must be three finite numbers.");
            }
        }
        Vector v = basisAt(system, p).combine(components);
        double scale = Math.max(Math.abs(components[0]), Math.max(Math.abs(components[1]), Math.abs(components[2])));
        return new Vector(CoordinateService.clean(v.x(), scale),
                CoordinateService.clean(v.y(), scale),
                CoordinateService.clean(v.z(), scale));
    }

    /** Cartesian vector -> components in {@code system} (at p). */
    public static double[] fromCartesian(CoordinateSystem system, Vector v, Point p) {
        double[] c = basisAt(system, p).project(v);
        double scale = Math.max(Math.abs(v.x()), Math.max(Math.abs(v.y()), Math.abs(v.z())));
        return new double[]{CoordinateService.clean(c[0], scale),
                CoordinateService.clean(c[1], scale),
                CoordinateService.clean(c[2], scale)};
    }

    /** Note when a documented φ = 0 convention was needed for the basis at p, otherwise null. */
    public static String conventionNote(CoordinateSystem system, Point p) {
        double scale = Math.max(Math.abs(p.x()), Math.max(Math.abs(p.y()), Math.abs(p.z())));
        boolean onAxis = Math.hypot(CoordinateService.clean(p.x(), scale), CoordinateService.clean(p.y(), scale)) == 0.0;
        if (onAxis && system == CoordinateSystem.CYLINDRICAL) {
            return "P lies on the Z axis: cylindrical φ is undefined, φ = 0° is used for the basis.";
        }
        if (onAxis && system == CoordinateSystem.SPHERICAL) {
            return "P lies on a pole (Z axis): φ is not unique, φ = 0° is used for the basis.";
        }
        return null;
    }
}
