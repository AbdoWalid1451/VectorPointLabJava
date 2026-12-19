package ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javafx.geometry.Point3D;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;

/**
 * Collects many thin tubes, cones and polylines into ONE {@link TriangleMesh}.
 * JavaFX has no 3D line primitive, so every line is a small prism; building them all in a
 * single mesh keeps grids and wire-frames cheap to draw.
 */
final class MeshBuilder {
    private float[] points = new float[3 * 256];
    private int pointCount;
    private final List<int[]> faces = new ArrayList<>(); // {a, b, c, smoothingGroup}

    boolean isEmpty() {
        return faces.isEmpty();
    }

    private int vertex(Point3D p) {
        if ((pointCount + 1) * 3 > points.length) {
            points = Arrays.copyOf(points, points.length * 2);
        }
        points[pointCount * 3] = (float) p.getX();
        points[pointCount * 3 + 1] = (float) p.getY();
        points[pointCount * 3 + 2] = (float) p.getZ();
        return pointCount++;
    }

    private void tri(int a, int b, int c, int group) {
        faces.add(new int[]{a, b, c, group});
    }

    /** Two unit vectors u, v perpendicular to d and to each other. */
    private static Point3D[] frame(Point3D d) {
        Point3D helper = Math.abs(d.getY()) < 0.9 ? new Point3D(0, 1, 0) : new Point3D(1, 0, 0);
        Point3D u = d.crossProduct(helper).normalize();
        Point3D v = d.crossProduct(u).normalize();
        return new Point3D[]{u, v};
    }

    private int[] ring(Point3D center, Point3D u, Point3D v, double radius, int sides) {
        int[] ids = new int[sides];
        for (int i = 0; i < sides; i++) {
            double t = 2 * Math.PI * i / sides;
            ids[i] = vertex(center.add(u.multiply(radius * Math.cos(t))).add(v.multiply(radius * Math.sin(t))));
        }
        return ids;
    }

    /** A straight tube from a to b. */
    void tube(Point3D a, Point3D b, double radius, int sides, boolean capStart) {
        Point3D dir = b.subtract(a);
        if (dir.magnitude() < 1e-6) {
            return;
        }
        Point3D[] f = frame(dir.normalize());
        int[] r0 = ring(a, f[0], f[1], radius, sides);
        int[] r1 = ring(b, f[0], f[1], radius, sides);
        for (int i = 0; i < sides; i++) {
            int j = (i + 1) % sides;
            tri(r0[i], r1[i], r0[j], 1);
            tri(r0[j], r1[i], r1[j], 1);
        }
        if (capStart) {
            int[] c0 = ring(a, f[0], f[1], radius, sides);
            int center = vertex(a);
            for (int i = 0; i < sides; i++) {
                tri(center, c0[(i + 1) % sides], c0[i], 2);
            }
        }
    }

    /** A thin 4-sided line (cheap). */
    void line(Point3D a, Point3D b, double radius) {
        tube(a, b, radius, 4, false);
    }

    void dashed(Point3D a, Point3D b, double radius, double dash, double gap) {
        Point3D d = b.subtract(a);
        double len = d.magnitude();
        if (len < 1e-6) {
            return;
        }
        Point3D dir = d.normalize();
        for (double t = 0; t < len; t += dash + gap) {
            line(a.add(dir.multiply(t)), a.add(dir.multiply(Math.min(len, t + dash))), radius);
        }
    }

    void polyline(List<Point3D> pts, double radius) {
        for (int i = 0; i + 1 < pts.size(); i++) {
            line(pts.get(i), pts.get(i + 1), radius);
        }
    }

    /** A cone with its base circle centred at {@code base} and its apex at {@code tip}. */
    void cone(Point3D base, Point3D tip, double radius, int sides) {
        Point3D dir = tip.subtract(base);
        if (dir.magnitude() < 1e-6) {
            return;
        }
        Point3D[] f = frame(dir.normalize());
        int[] ringIds = ring(base, f[0], f[1], radius, sides);
        int apex = vertex(tip);
        for (int i = 0; i < sides; i++) {
            tri(ringIds[i], apex, ringIds[(i + 1) % sides], 1);
        }
        int[] cap = ring(base, f[0], f[1], radius, sides);
        int center = vertex(base);
        for (int i = 0; i < sides; i++) {
            tri(center, cap[i], cap[(i + 1) % sides], 2);
        }
    }

    /** An arrow: shaft tube + cone head. Head size shrinks for short arrows. */
    void arrow(Point3D tail, Point3D tip, double shaftRadius, double headLength, double headRadius) {
        Point3D d = tip.subtract(tail);
        double len = d.magnitude();
        if (len < 1e-6) {
            return;
        }
        double head = Math.min(headLength, len * 0.45);
        double hr = headRadius * head / headLength;
        Point3D dir = d.normalize();
        Point3D neck = tip.subtract(dir.multiply(head));
        tube(tail, neck, shaftRadius, 14, true);
        cone(neck, tip, hr, 20);
    }

    MeshView view(Color color, double opacity, boolean shiny) {
        TriangleMesh mesh = new TriangleMesh();
        mesh.getPoints().addAll(Arrays.copyOf(points, pointCount * 3));
        mesh.getTexCoords().addAll(0f, 0f);
        int[] faceArray = new int[faces.size() * 6];
        int[] groups = new int[faces.size()];
        for (int i = 0; i < faces.size(); i++) {
            int[] f = faces.get(i);
            faceArray[i * 6] = f[0];
            faceArray[i * 6 + 2] = f[1];
            faceArray[i * 6 + 4] = f[2];
            groups[i] = f[3];
        }
        mesh.getFaces().addAll(faceArray);
        mesh.getFaceSmoothingGroups().addAll(groups);

        PhongMaterial material = new PhongMaterial(Color.color(color.getRed(), color.getGreen(), color.getBlue(), opacity));
        if (shiny) {
            material.setSpecularColor(Color.color(1, 1, 1, 0.7));
            material.setSpecularPower(40);
        } else {
            material.setSpecularColor(null);
        }
        MeshView view = new MeshView(mesh);
        view.setMaterial(material);
        view.setCullFace(CullFace.NONE);
        view.setMouseTransparent(true);
        return view;
    }
}
