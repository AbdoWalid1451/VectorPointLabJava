package ui;

import java.util.List;

import controllers.PointInput;
import controllers.VectorInput;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import models.CoordinateSystem;

/** Card for one vector: its components and the point where it is located. */
public class LocatedVectorInput extends VBox {
    private final CoordinateInput vector;
    private final CoordinateInput location;

    public LocatedVectorInput(String title, String dotClass, Runnable onSubmit) {
        super(10);
        getStyleClass().add("card");
        setPadding(new Insets(14, 16, 14, 16));

        Circle dot = new Circle(6);
        dot.getStyleClass().addAll("dot", dotClass);
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("card-title");
        HBox header = new HBox(8, dot, titleLabel);
        header.setAlignment(Pos.CENTER_LEFT);

        vector = new CoordinateInput("Components", CoordinateInput.Kind.VECTOR, CoordinateSystem.CARTESIAN,
                dotClass, onSubmit, true);
        location = new CoordinateInput("Located at point", CoordinateInput.Kind.POINT, CoordinateSystem.CARTESIAN,
                dotClass, onSubmit, true);
        getChildren().addAll(header, vector, location);
    }

    public CoordinateInput vector() {
        return vector;
    }

    public CoordinateInput location() {
        return location;
    }

    /** Raw input for the controller. */
    public VectorInput input() {
        return new VectorInput(vector.getSystem(), vector.getValues(),
                new PointInput(location.getSystem(), location.getValues()));
    }

    public void set(CoordinateSystem vectorSystem, List<String> components, CoordinateSystem pointSystem,
                    List<String> point) {
        vector.setValues(vectorSystem, components.toArray(new String[0]));
        location.setValues(pointSystem, point.toArray(new String[0]));
    }

    public void clear() {
        vector.clear();
        location.clear();
    }

    public boolean isActive() {
        return vector.isActive();
    }

    public void setActive(boolean enabled) {
        vector.setActive(enabled);
        location.setActive(enabled);
        if (enabled) {
            getStyleClass().remove("inactive");
        } else if (!getStyleClass().contains("inactive")) {
            getStyleClass().add("inactive");
        }
    }
}
