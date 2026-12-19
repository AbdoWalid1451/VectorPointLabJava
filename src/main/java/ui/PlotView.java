package ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import controllers.PlotData;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Point3D;
import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;

/**
 * Interactive 3D view (JavaFX 3D) of the points and vectors of one calculation.
 *
 * Drawing convention: the maths axes are X, Y (horizontal) and Z (up). JavaFX uses x right, y DOWN,
 * z into the screen, so a maths point (X, Y, Z) is placed at (X, -Z, Y) - this keeps the system
 * right-handed. The three coordinate systems are available as toggleable guides:
 * Cartesian (grid, ticks, projections), cylindrical (rho circles, phi arc, z line) and
 * spherical (sphere, r, theta, phi). Display only: no calculation happens here.
 */
public class PlotView extends StackPane {
    private static final double R = 185;            // radius of the drawn world, in pixels
    private static final double FOV = 35;           // vertical field of view, degrees
    private static final double DEFAULT_DIST = 760; // camera distance
    private static final double YAW0 = -38;
    private static final double PITCH0 = 28;
    private static final double DEFAULT_PAN_Y = 46; // shifts the scene down a little, clear of the HUD

    private static final Color C_A = Color.web("#38BDF8");
    private static final Color C_B = Color.web("#FBBF24");
    private static final Color C_R = Color.web("#34D399");
    private static final Color C_P = Color.web("#F472B6");
    private static final Color C_X = Color.web("#F87171");
    private static final Color C_Y = Color.web("#4ADE80");
    private static final Color C_Z = Color.web("#60A5FA");
    private static final Color C_CART = Color.web("#A5B4D4");
    private static final Color C_CYL = Color.web("#2DD4BF");
    private static final Color BACKDROP = Color.web("#10163A");
    private static final Color C_SPH = Color.web("#C084FC");
    private static final Color C_RHO = Color.web("#2DD4BF");
    private static final Color C_PHI = Color.web("#A3E635");
    private static final Color C_THETA = Color.web("#FB923C");
    private static final Color C_RAD = Color.web("#C084FC");
    private static final double LOCAL_LEN = 52;

    private final Group world = new Group();
    private final Group root3d = new Group();
    private final SubScene subScene;
    private final PerspectiveCamera camera = new PerspectiveCamera(true);
    private final Rotate rotX = new Rotate(PITCH0, Rotate.X_AXIS);
    private final Rotate rotY = new Rotate(YAW0, Rotate.Y_AXIS);
    private final Translate move = new Translate(0, DEFAULT_PAN_Y, DEFAULT_DIST);
    private double yaw = YAW0;
    private double pitch = PITCH0;
    private double dist = DEFAULT_DIST;
    private double panX;
    private double panY = DEFAULT_PAN_Y;
    private double scale = 1;

    private final Pane labelPane = new Pane();
    private final List<Anchor> anchors = new ArrayList<>();

    private PlotData data;
    private boolean updating;

    private final ToggleButton cartBtn = Ui.segment("Cartesian");
    private final ToggleButton cylBtn = Ui.segment("Cylindrical");
    private final ToggleButton sphBtn = Ui.segment("Spherical");
    private final ComboBox<String> focusBox = new ComboBox<>();
    private final ToggleButton atPBtn = Ui.segment("At points");
    private final ToggleButton atOriginBtn = Ui.segment("At origin");
    private final HBox anchorBar = new HBox(0);
    private final VBox legend = new VBox(6);

    private double lastX;
    private double lastY;

    private record Anchor(Label label, Point3D position, double dx, double dy) {
    }

    public PlotView() {
        getStyleClass().add("plot-view");
        setMinHeight(260);
        setMinWidth(0);

        subScene = new SubScene(root3d, 10, 10, true, SceneAntialiasing.BALANCED);
        subScene.setFill(Color.TRANSPARENT);
        camera.setNearClip(10);
        camera.setFarClip(9000);
        camera.setFieldOfView(FOV);
        subScene.setCamera(camera);
        subScene.widthProperty().bind(widthProperty());
        subScene.heightProperty().bind(heightProperty());

        AmbientLight ambient = new AmbientLight(Color.gray(0.62));
        PointLight light = new PointLight(Color.gray(0.85));
        light.setTranslateX(-380);
        light.setTranslateY(-520);
        light.setTranslateZ(-200);
        root3d.getChildren().addAll(world, ambient, light, camera);
        world.getTransforms().setAll(move, rotX, rotY);

        labelPane.setMouseTransparent(true);
        labelPane.setPickOnBounds(false);

        getChildren().addAll(subScene, labelPane, buildHud());

        widthProperty().addListener((o, a, b) -> layoutLabels());
        heightProperty().addListener((o, a, b) -> layoutLabels());
        installMouse();
        anchorBar.setVisible(false);
        anchorBar.setManaged(false);
        rebuild();
    }

    // ------------------------------------------------------------------ //
    // Public API
    // ------------------------------------------------------------------ //

    /** Shows a calculation (null → only the empty coordinate frame). */
    public void show(PlotData plot) {
        this.data = plot;
        updateFocusChoices();
        rebuild();
    }

    /** Vector Lab only: lets the user draw the vectors from P or from the origin. */
    public void enableAnchorChoice(boolean enabled) {
        anchorBar.setVisible(enabled);
        anchorBar.setManaged(enabled);
    }

    public void resetView() {
        yaw = YAW0;
        pitch = PITCH0;
        dist = DEFAULT_DIST;
        panX = 0;
        panY = DEFAULT_PAN_Y;
        applyView();
    }

    /** Test helper: view angles. */
    public void setView(double yawDegrees, double pitchDegrees) {
        yaw = yawDegrees;
        pitch = pitchDegrees;
        applyView();
    }

    public void setGuides(boolean cartesian, boolean cylindrical, boolean spherical) {
        updating = true;
        cartBtn.setSelected(cartesian);
        cylBtn.setSelected(cylindrical);
        sphBtn.setSelected(spherical);
        updating = false;
        rebuild();
    }

    public boolean isEmpty() {
        return data == null;
    }

    // ------------------------------------------------------------------ //
    // HUD (legend, guide toggles, buttons)
    // ------------------------------------------------------------------ //

    private BorderPane buildHud() {
        BorderPane hud = new BorderPane();
        hud.setPickOnBounds(false);
        hud.setPadding(new Insets(12));

        legend.getStyleClass().add("hud-panel");
        legend.setMaxWidth(Region.USE_PREF_SIZE);
        legend.setMaxHeight(Region.USE_PREF_SIZE);
        legend.setPickOnBounds(false);

        Label guidesCaption = new Label("COORDINATE GUIDES");
        guidesCaption.getStyleClass().add("hud-caption");
        HBox segments = new HBox(0, cartBtn, cylBtn, sphBtn);
        cartBtn.setSelected(true);
        for (ToggleButton b : new ToggleButton[]{cartBtn, cylBtn, sphBtn}) {
            b.selectedProperty().addListener((o, a, c) -> {
                if (!updating) {
                    rebuild();
                }
            });
        }
        Ui.segmentStyle(cartBtn, cylBtn, sphBtn);

        Label focusCaption = new Label("GUIDES FOR");
        focusCaption.getStyleClass().add("hud-caption");
        focusBox.setMaxWidth(Double.MAX_VALUE);
        focusBox.valueProperty().addListener((o, a, b) -> {
            if (!updating && b != null) {
                rebuild();
            }
        });

        VBox controls = new VBox(6, guidesCaption, segments, focusCaption, focusBox);
        controls.getStyleClass().add("hud-panel");
        controls.setMaxWidth(Region.USE_PREF_SIZE);
        controls.setMaxHeight(Region.USE_PREF_SIZE);
        controls.setPickOnBounds(false);

        BorderPane top = new BorderPane();
        top.setPickOnBounds(false);
        top.setLeft(legend);
        top.setRight(controls);
        hud.setTop(top);

        Label hint = new Label("Drag: rotate  ·  Right-drag: pan\nScroll: zoom  ·  Double-click: reset");
        hint.getStyleClass().add("hud-hint");

        ToggleGroup anchorGroup = new ToggleGroup();
        atPBtn.setToggleGroup(anchorGroup);
        atOriginBtn.setToggleGroup(anchorGroup);
        atPBtn.setSelected(true);
        Ui.segmentStyle(atPBtn, atOriginBtn);
        anchorGroup.selectedToggleProperty().addListener((o, a, b) -> {
            if (b == null) {
                a.setSelected(true);
            } else {
                rebuild();
            }
        });
        Label drawAt = new Label("VECTORS");
        drawAt.getStyleClass().add("hud-caption");
        anchorBar.getChildren().addAll(atPBtn, atOriginBtn);
        VBox anchorBox = new VBox(4, drawAt, anchorBar);
        anchorBox.setPickOnBounds(false);
        anchorBox.managedProperty().bind(anchorBar.managedProperty());
        anchorBox.visibleProperty().bind(anchorBar.visibleProperty());

        Button reset = Ui.secondary("Reset view", this::resetView);
        HBox bottomRight = new HBox(10, anchorBox, reset);
        bottomRight.setAlignment(Pos.BOTTOM_RIGHT);
        bottomRight.setPickOnBounds(false);

        BorderPane bottom = new BorderPane();
        bottom.setPickOnBounds(false);
        bottom.setLeft(hint);
        bottom.setRight(bottomRight);
        BorderPane.setAlignment(hint, Pos.BOTTOM_LEFT);
        hud.setBottom(bottom);
        return hud;
    }

    private void updateFocusChoices() {
        String previous = focusBox.getValue();
        updating = true;
        focusBox.getItems().clear();
        if (data != null) {
            String def = null;
            for (PlotData.Pt p : data.points()) {
                focusBox.getItems().add(p.label());
                if (def == null && (p.role() == PlotData.Role.P)) {
                    def = p.label();
                }
                if (p.role() == PlotData.Role.RESULT) {
                    def = p.label();
                }
            }
            if (!data.focusLabel().isEmpty() && focusBox.getItems().contains(data.focusLabel())) {
                def = data.focusLabel();
            }
            if (previous != null && focusBox.getItems().contains(previous)) {
                def = previous;
            }
            focusBox.setValue(def);
        }
        updating = false;
    }

    private void updateLegend() {
        legend.getChildren().clear();
        Label title = new Label("OBJECTS");
        title.getStyleClass().add("hud-caption");
        legend.getChildren().add(title);
        if (data == null) {
            Label empty = new Label("Press Calculate to draw the result.");
            empty.getStyleClass().add("hud-hint");
            legend.getChildren().add(empty);
            return;
        }
        for (PlotData.Pt p : data.points()) {
            legend.getChildren().add(legendRow(p.role(), p.label(), tuple(p.x(), p.y(), p.z())));
        }
        for (PlotData.Vec v : data.vectors()) {
            legend.getChildren().add(legendRow(v.role(), v.label(), tuple(v.x(), v.y(), v.z())));
        }
        if (!data.note().isEmpty()) {
            Label note = new Label(data.note());
            note.getStyleClass().add("hud-note");
            note.setWrapText(true);
            note.setMaxWidth(250);
            legend.getChildren().add(note);
        }
    }

    private HBox legendRow(PlotData.Role role, String name, String values) {
        Circle dot = new Circle(5, roleColor(role));
        Label n = new Label(name);
        n.getStyleClass().add("hud-name");
        Label v = new Label(values);
        v.getStyleClass().add("hud-value");
        HBox row = new HBox(8, dot, n, v);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    // ------------------------------------------------------------------ //
    // Mouse
    // ------------------------------------------------------------------ //

    private void installMouse() {
        setOnMousePressed(e -> {
            lastX = e.getSceneX();
            lastY = e.getSceneY();
        });
        setOnMouseDragged(e -> {
            double dx = e.getSceneX() - lastX;
            double dy = e.getSceneY() - lastY;
            lastX = e.getSceneX();
            lastY = e.getSceneY();
            if (e.getButton() == MouseButton.PRIMARY) {
                yaw += dx * 0.45;
                pitch = Math.max(-89, Math.min(89, pitch + dy * 0.45));
            } else {
                double perPixel = dist / focalLength();
                panX += dx * perPixel;
                panY += dy * perPixel;
            }
            applyView();
        });
        setOnScroll(e -> {
            dist = Math.max(180, Math.min(5000, dist * (e.getDeltaY() > 0 ? 0.92 : 1.0 / 0.92)));
            applyView();
        });
        setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && e.getButton() == MouseButton.PRIMARY) {
                resetView();
            }
        });
    }

    private void applyView() {
        rotX.setAngle(pitch);
        rotY.setAngle(yaw);
        move.setX(panX);
        move.setY(panY);
        move.setZ(dist);
        layoutLabels();
    }

    private double focalLength() {
        double h = Math.max(1, getHeight());
        return (h / 2) / Math.tan(Math.toRadians(FOV / 2));
    }

    // ------------------------------------------------------------------ //
    // Scene construction
    // ------------------------------------------------------------------ //

    /** Maths coordinates (X, Y, Z-up, in data units) → JavaFX world pixels. */
    private Point3D m(double x, double y, double z) {
        return new Point3D(x * scale, -z * scale, y * scale);
    }

    private static Color roleColor(PlotData.Role role) {
        switch (role) {
            case A:
                return C_A;
            case B:
                return C_B;
            case RESULT:
                return C_R;
            default:
                return C_P;
        }
    }

    /** Dims a colour towards the backdrop (used instead of transparency, which not every GPU honours). */
    private static Color mix(Color c, double amount) {
        return BACKDROP.interpolate(c, amount);
    }

    private static String roleClass(PlotData.Role role) {
        return "plot-label-" + role.name().toLowerCase(Locale.ROOT);
    }

    private PlotData.Pt focusPoint() {
        if (data == null || focusBox.getValue() == null) {
            return null;
        }
        for (PlotData.Pt p : data.points()) {
            if (p.label().equals(focusBox.getValue())) {
                return p;
            }
        }
        return null;
    }

    private boolean vectorsAtP() {
        return !anchorBar.isVisible() || atPBtn.isSelected();
    }

    private double extent() {
        double e = 0;
        if (data != null) {
            for (PlotData.Pt p : data.points()) {
                e = Math.max(e, Math.max(Math.abs(p.x()), Math.max(Math.abs(p.y()), Math.abs(p.z()))));
            }
            for (PlotData.Vec v : data.vectors()) {
                double tx = vectorsAtP() ? v.tailX() : 0;
                double ty = vectorsAtP() ? v.tailY() : 0;
                double tz = vectorsAtP() ? v.tailZ() : 0;
                e = Math.max(e, Math.max(Math.abs(tx), Math.max(Math.abs(ty), Math.abs(tz))));
                e = Math.max(e, Math.max(Math.abs(tx + v.x()), Math.max(Math.abs(ty + v.y()), Math.abs(tz + v.z()))));
            }
            PlotData.Pt f = focusPoint();
            if (f != null && sphBtn.isSelected()) {
                e = Math.max(e, f.sph()[0]); // the sphere through the focus point must fit
            }
        }
        return e < 1e-9 ? 4 : e;
    }

    private static double niceStep(double extent) {
        double raw = extent / 6;
        double pow = Math.pow(10, Math.floor(Math.log10(raw)));
        double f = raw / pow;
        double nice = f <= 1 ? 1 : f <= 2 ? 2 : f <= 5 ? 5 : 10;
        return nice * pow;
    }

    private void rebuild() {
        world.getChildren().clear();
        labelPane.getChildren().clear();
        anchors.clear();
        updateLegend();

        double ext = extent();
        double step = niceStep(ext);
        int n = Math.max(2, (int) Math.ceil(ext * 1.05 / step - 1e-9));
        double extentL = n * step;
        scale = R / extentL;

        PlotData.Pt focus = focusPoint();

        if (cartBtn.isSelected()) {
            drawGrid(n, step, extentL);
        }
        drawAxes(n, step, extentL, cartBtn.isSelected(), cylBtn.isSelected() || sphBtn.isSelected());
        if (cartBtn.isSelected() && focus != null) {
            drawProjections(focus);
        }
        if (cylBtn.isSelected()) {
            drawCylindrical(focus, n, step, extentL);
        }
        if (sphBtn.isSelected()) {
            drawSpherical(focus, extentL, cylBtn.isSelected());
        }
        drawData();
        applyView();
    }

    private void drawGrid(int n, double step, double extentL) {
        MeshBuilder grid = new MeshBuilder();
        for (int k = -n; k <= n; k++) {
            grid.line(m(-extentL, k * step, 0), m(extentL, k * step, 0), 0.6);
            grid.line(m(k * step, -extentL, 0), m(k * step, extentL, 0), 0.6);
        }
        world.getChildren().add(grid.view(mix(C_CART, 0.34), 1.0, false));
    }

    private void drawAxes(int n, double step, double extentL, boolean ticks, boolean light) {
        Color[] colors = {C_X, C_Y, C_Z};
        String[] names = {"x", "y", "z"};
        String[] classes = {"plot-axis-x", "plot-axis-y", "plot-axis-z"};
        for (int i = 0; i < 3; i++) {
            Point3D dir = i == 0 ? m(1, 0, 0) : i == 1 ? m(0, 1, 0) : m(0, 0, 1);
            Point3D unit = dir.normalize();
            Point3D end = unit.multiply(R);
            MeshBuilder pos = new MeshBuilder();
            pos.tube(Point3D.ZERO, end, light ? 0.6 : 1.3, 8, false);
            pos.cone(end, end.add(unit.multiply(light ? 12 : 18)), light ? 3 : 5, 16);
            world.getChildren().add(pos.view(light ? mix(colors[i], 0.5) : colors[i], 1.0, !light));
            MeshBuilder neg = new MeshBuilder();
            neg.line(Point3D.ZERO, unit.multiply(-R), light ? 0.5 : 0.8);
            world.getChildren().add(neg.view(mix(colors[i], light ? 0.25 : 0.45), 1.0, false));
            label(names[i], end.add(unit.multiply(light ? 26 : 34)), (light ? "plot-axis-light " : "plot-axis ") + classes[i], 0, 0);
            if (ticks && !light) {
                for (int k = 1; k <= n; k++) {
                    String text = fmt(k * step);
                    Point3D at = unit.multiply(k * step * scale);
                    label(text, at, "plot-tick", i == 2 ? -16 : 0, i == 2 ? 0 : 13);
                }
            }
        }
    }

    private void drawProjections(PlotData.Pt f) {
        MeshBuilder mb = new MeshBuilder();
        Point3D top = m(f.x(), f.y(), f.z());
        Point3D foot = m(f.x(), f.y(), 0);
        mb.dashed(top, foot, 0.8, 5, 4);
        mb.dashed(foot, m(f.x(), 0, 0), 0.8, 5, 4);
        mb.dashed(foot, m(0, f.y(), 0), 0.8, 5, 4);
        world.getChildren().add(mb.view(mix(C_CART, 0.85), 1.0, false));
    }

    private List<Point3D> circle(double radius, double z, int segments) {
        List<Point3D> pts = new ArrayList<>();
        for (int i = 0; i <= segments; i++) {
            double t = 2 * Math.PI * i / segments;
            pts.add(m(radius * Math.cos(t), radius * Math.sin(t), z));
        }
        return pts;
    }

    private void drawCylindrical(PlotData.Pt f, int n, double step, double extentL) {
        MeshBuilder polar = new MeshBuilder();
        for (int k = 1; k <= n; k++) {
            polar.polyline(circle(k * step, 0, 72), 0.5);
        }
        for (int deg = 0; deg < 360; deg += 30) {
            double t = Math.toRadians(deg);
            polar.line(m(0, 0, 0), m(extentL * Math.cos(t), extentL * Math.sin(t), 0), 0.5);
        }
        world.getChildren().add(polar.view(mix(C_CYL, 0.55), 1.0, false));
        for (int deg = 0; deg < 360; deg += 90) {
            double t = Math.toRadians(deg);
            label(deg + "°", m(extentL * 1.12 * Math.cos(t), extentL * 1.12 * Math.sin(t), 0), "guide-label guide-cyl", 0, 0);
        }
        if (f == null) {
            return;
        }
        double rho = f.cyl()[0];
        double phi = f.cyl()[1];
        double z = f.cyl()[2];
        if (rho < 1e-9 * Math.max(1, extentL)) {
            return;
        }
        MeshBuilder mb = new MeshBuilder();
        Point3D top = m(f.x(), f.y(), f.z());
        Point3D foot = m(f.x(), f.y(), 0);
        Point3D axisPoint = m(0, 0, f.z());
        mb.tube(axisPoint, top, 1.6, 8, false);      // rho
        world.getChildren().add(mb.view(C_RHO, 1.0, false));
        MeshBuilder zb = new MeshBuilder();
        if (Math.abs(z) > 1e-9) {
            zb.tube(foot, top, 1.6, 8, false);        // z
        }
        zb.dashed(m(0, 0, 0), foot, 1.0, 6, 4);
        world.getChildren().add(zb.view(Math.abs(z) > 1e-9 ? C_Z : mix(C_RHO, 0.8), 1.0, false));
        // coordinate rays through F: rho extended out, z axis line
        double pc = Math.cos(Math.toRadians(phi)), ps = Math.sin(Math.toRadians(phi));
        MeshBuilder rays = new MeshBuilder();
        rays.dashed(top, m(extentL * pc, extentL * ps, f.z()), 0.9, 6, 5);
        world.getChildren().add(rays.view(mix(C_RHO, 0.6), 1.0, false));
        MeshBuilder circ = new MeshBuilder();
        circ.polyline(circle(rho, z, 72), 0.9);        // phi circle at height z
        world.getChildren().add(circ.view(mix(C_PHI, 0.7), 1.0, false));
        label("ρ = " + fmt(rho), axisPoint.add(top.subtract(axisPoint).multiply(0.5)), "guide-label ax-rho", 0, -12);
        if (Math.abs(z) > 1e-9) {
            label("z = " + fmt(z), foot.add(top.subtract(foot).multiply(0.5)), "guide-label ax-z", 16, 0);
        }
        drawPhiArc(f, rho, phi, C_PHI, "ax-phi", extentL, 0.35, z);
        // local unit vectors at F
        drawLocalAxis(top, pc, ps, 0, C_RHO, "e_ρ", "ax-rho");
        drawLocalAxis(top, -ps, pc, 0, C_PHI, "e_φ", "ax-phi");
        drawLocalAxis(top, 0, 0, 1, C_Z, "e_z", "ax-z");

        double h = Math.abs(f.z()) * scale;
        double r = rho * scale;
        if (h > 1 && r > 1) {
            MeshBuilder shell = new MeshBuilder();
            for (int deg = 0; deg < 360; deg += 15) {
                double t = Math.toRadians(deg);
                shell.line(m(rho * Math.cos(t), rho * Math.sin(t), 0), m(rho * Math.cos(t), rho * Math.sin(t), z), 0.45);
            }
            shell.polyline(circle(rho, z, 72), 0.55);
            shell.polyline(circle(rho, z / 2, 72), 0.4);
            world.getChildren().add(shell.view(mix(C_CYL, 0.78), 1.0, false));
        }
    }

    private void drawPhiArc(PlotData.Pt f, double rho, double phiDeg, Color color, String cls, double extentL,
                            double factor, double zLevel) {
        double arcR = Math.max(rho * factor, extentL * 0.1);
        arcR = Math.min(arcR, Math.max(rho, extentL * 0.1));
        List<Point3D> pts = new ArrayList<>();
        int seg = 40;
        for (int i = 0; i <= seg; i++) {
            double a = Math.toRadians(phiDeg) * i / seg;
            pts.add(m(arcR * Math.cos(a), arcR * Math.sin(a), zLevel));
        }
        MeshBuilder mb = new MeshBuilder();
        mb.polyline(pts, 1.3);
        world.getChildren().add(mb.view(color, 1.0, false));
        double mid = Math.toRadians(phiDeg) / 2;
        label("φ = " + fmt(phiDeg) + "°", m(arcR * 1.4 * Math.cos(mid), arcR * 1.4 * Math.sin(mid), zLevel),
                "guide-label " + cls, 0, 0);
    }

    /** Local unit-vector arrow at {@code from}; (dx,dy,dz) are maths (Z-up) components. */
    private void drawLocalAxis(Point3D from, double dx, double dy, double dz, Color color, String text, String cls) {
        Point3D dir = new Point3D(dx, -dz, dy).normalize();
        Point3D tip = from.add(dir.multiply(LOCAL_LEN));
        MeshBuilder mb = new MeshBuilder();
        mb.arrow(from, tip, 1.8, 13, 5.5);
        world.getChildren().add(mb.view(color, 1.0, false));
        label(text, tip.add(dir.multiply(11)), "guide-label " + cls, 0, 0);
    }

    private void drawSpherical(PlotData.Pt f, double extentL, boolean cylAlso) {
        if (f == null) {
            return;
        }
        double r0 = f.sph()[0];
        double theta = f.sph()[1];
        double phi = f.sph()[2];
        if (r0 < 1e-9 * Math.max(1, extentL)) {
            return;
        }
        MeshBuilder wire = new MeshBuilder();
        wire.polyline(circle(r0, 0, 72), 0.55);
        for (int deg = 0; deg < 180; deg += 30) {
            double az = Math.toRadians(deg);
            List<Point3D> meridian = new ArrayList<>();
            for (int i = 0; i <= 72; i++) {
                double t = 2 * Math.PI * i / 72;
                double rr = r0 * Math.cos(t);
                meridian.add(m(rr * Math.cos(az), rr * Math.sin(az), r0 * Math.sin(t)));
            }
            wire.polyline(meridian, 0.45);
        }
        for (int lat : new int[]{-60, -30, 30, 60}) {
            double l = Math.toRadians(lat);
            wire.polyline(circle(r0 * Math.cos(l), r0 * Math.sin(l), 60), 0.4);
        }
        world.getChildren().add(wire.view(mix(C_SPH, 0.72), 1.0, false));

        MeshBuilder mb = new MeshBuilder();
        Point3D top = m(f.x(), f.y(), f.z());
        Point3D foot = m(f.x(), f.y(), 0);
        mb.tube(Point3D.ZERO, top, 1.7, 8, false);     // r
        world.getChildren().add(mb.view(C_RAD, 1.0, false));
        double az = Math.toRadians(phi);
        double pc = Math.cos(az), ps = Math.sin(az);
        double rho = Math.hypot(f.x(), f.y());
        MeshBuilder dash = new MeshBuilder();
        dash.dashed(top, foot, 1.0, 6, 4);
        dash.dashed(foot, Point3D.ZERO, 1.0, 6, 4);
        dash.dashed(top, top.multiply(extentL / r0 * 1.0), 0.9, 6, 5);   // r ray beyond F
        world.getChildren().add(dash.view(mix(C_RAD, 0.65), 1.0, false));
        MeshBuilder meri = new MeshBuilder();          // theta circle (meridian through F)
        List<Point3D> mer = new ArrayList<>();
        for (int i = 0; i <= 72; i++) {
            double t = 2 * Math.PI * i / 72;
            mer.add(m(r0 * Math.sin(t) * pc, r0 * Math.sin(t) * ps, r0 * Math.cos(t)));
        }
        meri.polyline(mer, 0.9);
        world.getChildren().add(meri.view(mix(C_THETA, 0.7), 1.0, false));
        if (rho > 1e-9 * Math.max(1, extentL)) {
            MeshBuilder pc2 = new MeshBuilder();       // phi circle at height z
            pc2.polyline(circle(rho, f.z(), 72), 0.9);
            world.getChildren().add(pc2.view(mix(C_PHI, 0.7), 1.0, false));
        }
        double rt = 0.4 * r0;
        List<Point3D> arc = new ArrayList<>();
        for (int i = 0; i <= 40; i++) {
            double a = Math.toRadians(theta) * i / 40;
            arc.add(m(rt * Math.sin(a) * pc, rt * Math.sin(a) * ps, rt * Math.cos(a)));
        }
        MeshBuilder ab = new MeshBuilder();
        ab.polyline(arc, 1.3);
        world.getChildren().add(ab.view(C_THETA, 1.0, false));

        label("r = " + fmt(r0), top.multiply(0.5), "guide-label ax-r", 0, -12);
        double mid = Math.toRadians(theta) / 2;
        double lr = rt * 1.35;
        label("θ = " + fmt(theta) + "°",
                m(lr * Math.sin(mid) * pc, lr * Math.sin(mid) * ps, lr * Math.cos(mid)),
                "guide-label ax-theta", 0, 0);
        if (rho > 1e-9 * Math.max(1, extentL)) {
            drawPhiArc(f, rho, phi, C_PHI, "ax-phi", extentL, cylAlso ? 0.6 : 0.4, 0);
            double st = Math.sin(Math.toRadians(theta)), ct = Math.cos(Math.toRadians(theta));
            drawLocalAxis(top, st * pc, st * ps, ct, C_RAD, "e_r", "ax-r");
            drawLocalAxis(top, ct * pc, ct * ps, -st, C_THETA, "e_θ", "ax-theta");
            drawLocalAxis(top, -ps, pc, 0, C_PHI, "e_φ", "ax-phi");
        } else {
            drawLocalAxis(top, 0, 0, Math.signum(f.z()), C_RAD, "e_r", "ax-r");
        }
    }

    private void drawData() {
        if (data == null) {
            return;
        }
        if (data.positionLines()) {
            for (PlotData.Pt p : data.points()) {
                MeshBuilder mb = new MeshBuilder();
                mb.dashed(Point3D.ZERO, m(p.x(), p.y(), p.z()), 0.9, 6, 5);
                world.getChildren().add(mb.view(mix(roleColor(p.role()), 0.6), 1.0, false));
            }
        }
        for (PlotData.Vec v : data.vectors()) {
            if (v.halo()) {
                double tx = vectorsAtP() ? v.tailX() : 0;
                double ty = vectorsAtP() ? v.tailY() : 0;
                double tz = vectorsAtP() ? v.tailZ() : 0;
                MeshBuilder halo = new MeshBuilder();
                halo.arrow(m(tx, ty, tz), m(tx + v.x(), ty + v.y(), tz + v.z()), 7, 26, 13);
                world.getChildren().add(halo.view(mix(roleColor(v.role()), 0.5), 1.0, false));
            }
        }
        for (PlotData.Vec v : data.vectors()) {
            double tx = vectorsAtP() ? v.tailX() : 0;
            double ty = vectorsAtP() ? v.tailY() : 0;
            double tz = vectorsAtP() ? v.tailZ() : 0;
            Point3D tail = m(tx, ty, tz);
            Point3D tip = m(tx + v.x(), ty + v.y(), tz + v.z());
            MeshBuilder mb = new MeshBuilder();
            mb.arrow(tail, tip, 2.6, 20, 8);
            world.getChildren().add(mb.view(roleColor(v.role()), 1.0, true));
            label(v.label(), tip, "plot-label " + roleClass(v.role()), 0, -16);
        }
        for (PlotData.Pt p : data.points()) {
            boolean result = p.role() == PlotData.Role.RESULT;
            Sphere s = new Sphere(result ? 9 : 6.5, 32);
            PhongMaterial mat = new PhongMaterial(roleColor(p.role()));
            mat.setSpecularColor(Color.color(1, 1, 1, 0.8));
            mat.setSpecularPower(50);
            s.setMaterial(mat);
            s.setMouseTransparent(true);
            Point3D at = m(p.x(), p.y(), p.z());
            s.setTranslateX(at.getX());
            s.setTranslateY(at.getY());
            s.setTranslateZ(at.getZ());
            world.getChildren().add(s);
            label(p.label(), at, "plot-label " + roleClass(p.role()), 0, -20);
        }
    }

    // ------------------------------------------------------------------ //
    // Labels (2D overlay, always facing the viewer)
    // ------------------------------------------------------------------ //

    private void label(String text, Point3D position, String styleClasses, double dx, double dy) {
        Label l = new Label(text);
        l.getStyleClass().addAll(styleClasses.split(" "));
        l.setMouseTransparent(true);
        l.translateXProperty().bind(l.widthProperty().divide(-2));
        l.translateYProperty().bind(l.heightProperty().divide(-2));
        labelPane.getChildren().add(l);
        anchors.add(new Anchor(l, position, dx, dy));
    }

    /** Projects a world point to screen pixels; z of the result is the depth. */
    private Point3D project(Point3D world) {
        Point3D q = rotX.transform(rotY.transform(world));
        double z = q.getZ() + dist;
        double f = focalLength();
        return new Point3D(getWidth() / 2 + f * (q.getX() + panX) / z,
                getHeight() / 2 + f * (q.getY() + panY) / z, z);
    }

    private void layoutLabels() {
        for (Anchor a : anchors) {
            Point3D s = project(a.position());
            boolean visible = s.getZ() > 20;
            a.label().setVisible(visible);
            if (visible) {
                a.label().setLayoutX(s.getX() + a.dx());
                a.label().setLayoutY(s.getY() + a.dy());
            }
        }
    }

    // ------------------------------------------------------------------ //

    private static String tuple(double x, double y, double z) {
        return "(" + fmt(x) + ", " + fmt(y) + ", " + fmt(z) + ")";
    }

    /** Short number: at most 3 decimals, no trailing zeros, never "-0". */
    static String fmt(double v) {
        String s = String.format(Locale.ROOT, "%.3f", v);
        if (s.contains(".")) {
            s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        return s.equals("-0") ? "0" : s;
    }
}
