package ui;

import java.util.ArrayList;
import java.util.List;

import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import models.CoordinateSystem;

/** Card with a coordinate-system selector and three labelled entries (labels follow the system). */
public class CoordinateInput extends VBox {
    public enum Kind { POINT, VECTOR }

    private final Kind kind;
    private final boolean compact;
    private final Runnable onSubmit;
    private final ComboBox<String> systemCombo = new ComboBox<>();
    private final Label hint = new Label();
    private final Label disabledNote = new Label("Not used by this operation.");
    public final List<Label> nameLabels = new ArrayList<>();
    public final List<TextField> entries = new ArrayList<>();
    private boolean active = true;

    /** @param dotClass style class of the coloured dot in the title (e.g. "dot-a") */
    public CoordinateInput(String title, Kind kind, CoordinateSystem defaultSystem, String dotClass, Runnable onSubmit) {
        this(title, kind, defaultSystem, dotClass, onSubmit, false);
    }

    /**
     * @param compact true to embed the input inside another card: no card background, no coloured dot,
     *                a small caption instead of a title, and no hint line for points
     */
    public CoordinateInput(String title, Kind kind, CoordinateSystem defaultSystem, String dotClass,
                           Runnable onSubmit, boolean compact) {
        super(compact ? 6 : 10);
        this.kind = kind;
        this.onSubmit = onSubmit;
        this.compact = compact;
        if (!compact) {
            getStyleClass().add("card");
        }

        Circle dot = new Circle(6);
        dot.getStyleClass().addAll("dot", dotClass);
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add(compact ? "sub-title" : "card-title");
        systemCombo.getItems().addAll(CoordinateSystem.labels());
        systemCombo.setValue(defaultSystem.label());
        systemCombo.setPrefWidth(132);
        systemCombo.valueProperty().addListener((o, a, b) -> refreshLabels());
        HBox header = compact ? new HBox(8, titleLabel, Ui.grow(), systemCombo)
                : new HBox(8, dot, titleLabel, Ui.grow(), systemCombo);
        header.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        hint.getStyleClass().add("hint");
        hint.setWrapText(true);
        hint.setMinHeight(16);

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(4);
        for (int i = 0; i < 3; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / 3);
            cc.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(cc);
            Label name = new Label();
            name.getStyleClass().add("field-label");
            TextField entry = new TextField();
            entry.setPromptText("0");
            entry.setOnAction(e -> submit());
            GridPane.setHgrow(entry, Priority.ALWAYS);
            entry.setMaxWidth(Double.MAX_VALUE);
            grid.add(name, i, 0);
            grid.add(entry, i, 1);
            nameLabels.add(name);
            entries.add(entry);
        }

        disabledNote.getStyleClass().add("note-off");
        disabledNote.setVisible(false);
        disabledNote.setManaged(false);

        if (compact && kind == Kind.POINT) {
            getChildren().addAll(header, grid, disabledNote);
        } else {
            getChildren().addAll(header, hint, grid, disabledNote);
        }
        if (!compact) {
            setPadding(new Insets(14, 16, 14, 16));
        }
        refreshLabels();
    }

    private void submit() {
        if (onSubmit != null) {
            onSubmit.run();
        }
    }

    private void refreshLabels() {
        CoordinateSystem system = getSystem();
        String[] labels;
        if (kind == Kind.POINT) {
            labels = system.pointLabels();
            for (int i = 0; i < 3; i++) {
                if (system.isPointAngle(i)) {
                    labels[i] += " (°)";
                }
            }
            hint.setText(pointHint(system));
        } else {
            labels = system.vectorLabels();
            hint.setText(vectorHint(system));
        }
        for (int i = 0; i < 3; i++) {
            nameLabels.get(i).setText(labels[i]);
        }
    }

    private static String pointHint(CoordinateSystem system) {
        switch (system) {
            case CARTESIAN:
                return "Position (x, y, z).";
            case CYLINDRICAL:
                return "ρ ≥ 0; φ in degrees from the +X axis.";
            default:
                return "r ≥ 0; θ from +Z (0°–180°); φ from +X (degrees).";
        }
    }

    private static String vectorHint(CoordinateSystem system) {
        switch (system) {
            case CARTESIAN:
                return "Along ex, ey, ez.";
            case CYLINDRICAL:
                return "Along eρ, eφ, ez at its point (not angles).";
            default:
                return "Along er, eθ, eφ at its point (not angles).";
        }
    }

    public CoordinateSystem getSystem() {
        return CoordinateSystem.fromLabel(systemCombo.getValue());
    }

    public List<String> getValues() {
        List<String> values = new ArrayList<>();
        for (TextField entry : entries) {
            values.add(entry.getText());
        }
        return values;
    }

    public void setValues(CoordinateSystem system, String... values) {
        systemCombo.setValue(system.label());
        refreshLabels();
        for (int i = 0; i < 3 && i < values.length; i++) {
            entries.get(i).setText(values[i]);
        }
    }

    public void clear() {
        for (TextField entry : entries) {
            entry.setText("");
        }
    }

    public boolean isActive() {
        return active;
    }

    /** Enables/disables the whole input (vector/point B for single-operand operations). */
    public void setActive(boolean enabled) {
        active = enabled;
        for (TextField entry : entries) {
            entry.setDisable(!enabled);
        }
        systemCombo.setDisable(!enabled);
        if (enabled) {
            getStyleClass().remove("inactive");
        } else if (!getStyleClass().contains("inactive")) {
            getStyleClass().add("inactive");
        }
        disabledNote.setVisible(!enabled);
        disabledNote.setManaged(!enabled);
    }
}
