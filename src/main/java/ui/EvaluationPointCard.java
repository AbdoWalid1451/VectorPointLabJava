package ui;

import controllers.EvaluationPoint;
import controllers.PointInput;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import models.CoordinateSystem;

/**
 * Chooses the evaluation point E (where the result is expressed): the point of vector A, the point of
 * vector B, or another point entered here.
 */
public class EvaluationPointCard extends VBox {
    private final ToggleButton atA = Ui.segment("A's point");
    private final ToggleButton atB = Ui.segment("B's point");
    private final ToggleButton other = Ui.segment("Another point");
    private final CoordinateInput custom;
    private final Label note = new Label();
    private final Runnable onChange;

    public EvaluationPointCard(Runnable onSubmit, Runnable onChange) {
        super(10);
        this.onChange = onChange;
        getStyleClass().add("card");
        setPadding(new Insets(14, 16, 14, 16));

        Circle dot = new Circle(6);
        dot.getStyleClass().addAll("dot", "dot-p");
        Label title = new Label("Evaluation point E");
        title.getStyleClass().add("card-title");
        HBox header = new HBox(8, dot, title);
        header.setAlignment(Pos.CENTER_LEFT);

        ToggleGroup group = new ToggleGroup();
        atA.setToggleGroup(group);
        atB.setToggleGroup(group);
        other.setToggleGroup(group);
        Ui.segmentStyle(atA, atB, other);
        atA.setSelected(true);
        group.selectedToggleProperty().addListener((o, a, b) -> {
            if (b == null) {
                a.setSelected(true);
            } else {
                refresh();
                this.onChange.run();
            }
        });
        HBox segments = new HBox(0, atA, atB, other);

        note.getStyleClass().add("hint");
        note.setWrapText(true);

        custom = new CoordinateInput("Evaluation point", CoordinateInput.Kind.POINT, CoordinateSystem.CARTESIAN,
                "dot-p", onSubmit, true);
        getChildren().addAll(header, segments, note, custom);
        refresh();
    }

    public EvaluationPoint choice() {
        return atA.isSelected() ? EvaluationPoint.AT_A : atB.isSelected() ? EvaluationPoint.AT_B : EvaluationPoint.OTHER;
    }

    public void select(EvaluationPoint choice) {
        (choice == EvaluationPoint.AT_A ? atA : choice == EvaluationPoint.AT_B ? atB : other).setSelected(true);
    }

    public PointInput other() {
        return new PointInput(custom.getSystem(), custom.getValues());
    }

    public CoordinateInput customInput() {
        return custom;
    }

    /** B's point can only be used when the operation uses vector B. */
    public void setBAvailable(boolean available) {
        atB.setDisable(!available);
        if (!available && atB.isSelected()) {
            atA.setSelected(true);
        }
        refresh();
    }

    private void refresh() {
        boolean isOther = other.isSelected();
        custom.setVisible(isOther);
        custom.setManaged(isOther);
        note.setVisible(!isOther);
        note.setManaged(!isOther);
        note.setText(atA.isSelected()
                ? "The result is expressed with the unit vectors at the point where vector A is located."
                : "The result is expressed with the unit vectors at the point where vector B is located.");
    }
}
