package controllers;

import java.util.ArrayList;
import java.util.List;

/**
 * Numbers the 3D view needs to draw one calculation. Everything is in Cartesian coordinates
 * (angles of the cylindrical / spherical guides are in degrees). The UI only draws this data.
 */
public final class PlotData {
    /** What an item is; the view picks its colour from the role. */
    public enum Role { A, B, RESULT, P }

    /**
     * A point in space.
     *
     * @param cyl (rho, phi°, z) of the point
     * @param sph (r, theta°, phi°) of the point
     */
    public record Pt(String label, Role role, double x, double y, double z, double[] cyl, double[] sph) {
    }

    /**
     * An arrow from its tail to tail + (x, y, z).
     *
     * @param halo draw it with a translucent halo (result that coincides with an input vector)
     */
    public record Vec(String label, Role role, double tailX, double tailY, double tailZ,
                      double x, double y, double z, boolean halo) {
    }

    private final List<Pt> points = new ArrayList<>();
    private final List<Vec> vectors = new ArrayList<>();
    private boolean positionLines;
    private String note = "";
    private String focusLabel = "";

    public List<Pt> points() {
        return points;
    }

    public List<Vec> vectors() {
        return vectors;
    }

    /** True for Point Lab: each point is also drawn as a position vector from the origin. */
    public boolean positionLines() {
        return positionLines;
    }

    public PlotData positionLines(boolean value) {
        this.positionLines = value;
        return this;
    }

    /** A short remark shown next to the drawing (e.g. "scalar results are not drawn"). */
    public String note() {
        return note;
    }

    public PlotData note(String value) {
        this.note = value == null ? "" : value;
        return this;
    }

    /** Label of the point whose coordinate guides are shown first (the evaluation point). */
    public String focusLabel() {
        return focusLabel;
    }

    public PlotData focusLabel(String value) {
        this.focusLabel = value == null ? "" : value;
        return this;
    }

    public PlotData add(Pt p) {
        points.add(p);
        return this;
    }

    public PlotData add(Vec v) {
        vectors.add(v);
        return this;
    }
}
