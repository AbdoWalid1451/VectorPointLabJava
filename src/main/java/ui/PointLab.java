package ui;

import controllers.CalculationResult;
import controllers.PointController;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import models.CoordinateSystem;
import models.PointOperation;

/** Point Lab page: inputs on the left, 3D view + result on the right. UI only. */
public class PointLab extends BorderPane {
    private static final CoordinateSystem CART = CoordinateSystem.CARTESIAN;
    private static final CoordinateSystem CYL = CoordinateSystem.CYLINDRICAL;

    private final PointController controller;
    public final CoordinateInput inputA;
    public final CoordinateInput inputB;
    public final Ui.LabeledCombo operationBox;
    public final Ui.LabeledCombo outputBox;
    public final ResultView resultView = new ResultView();
    public final PlotView plotView = new PlotView();

    public PointLab(PointController controller) {
        this.controller = controller;
        getStyleClass().add("page");

        inputA = new CoordinateInput("Point A", CoordinateInput.Kind.POINT, CART, "dot-a", this::calculate);
        inputB = new CoordinateInput("Point B", CoordinateInput.Kind.POINT, CART, "dot-b", this::calculate);

        operationBox = new Ui.LabeledCombo("Operation", PointOperation.labels());
        operationBox.combo.valueProperty().addListener((o, a, b) -> onOperationChanged());
        outputBox = new Ui.LabeledCombo("Output system", CoordinateSystem.labels());

        VBox options = Ui.card("Operation");
        GridPane grid = new GridPane();
        grid.setHgap(12);
        ColumnConstraints c0 = new ColumnConstraints();
        c0.setPercentWidth(62);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(38);
        grid.getColumnConstraints().addAll(c0, c1);
        grid.add(operationBox, 0, 0);
        grid.add(outputBox, 1, 0);
        Button calc = Ui.primary("Calculate", this::calculate);
        HBox buttons = new HBox(10, calc, Ui.secondary("Clear", this::clear),
                Ui.secondary("Load example", this::loadExample));
        options.getChildren().addAll(grid, buttons);

        VBox left = new VBox(14,
                Ui.pageHeader("Point Lab",
                        "Points may use any coordinate system. They are converted to Cartesian, combined "
                                + "component-wise, and shown in the system you choose."),
                inputA, inputB, options);
        left.setPadding(new Insets(20, 16, 20, 22));
        ScrollPane leftScroll = new ScrollPane(left);
        leftScroll.setFitToWidth(true);
        leftScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        leftScroll.getStyleClass().add("flat-scroll");
        leftScroll.setMinWidth(360);
        leftScroll.setPrefWidth(400);

        ScrollPane resultScroll = new ScrollPane(resultView);
        resultScroll.setFitToWidth(true);
        resultScroll.getStyleClass().add("flat-scroll");
        resultScroll.setMinHeight(120);

        SplitPane right = new SplitPane(plotView, resultScroll);
        right.setOrientation(Orientation.VERTICAL);
        right.setDividerPositions(0.66);
        BorderPane rightPane = new BorderPane(right);
        rightPane.setPadding(new Insets(22, 24, 22, 6));

        setLeft(leftScroll);
        setCenter(rightPane);
        onOperationChanged();
    }

    public PointOperation operation() {
        return PointOperation.fromLabel(operationBox.selected());
    }

    public void setOperation(PointOperation operation) {
        operationBox.select(operation.label());
        onOperationChanged();
    }

    public void setOutputSystem(CoordinateSystem system) {
        outputBox.select(system.label());
    }

    private void onOperationChanged() {
        inputB.setActive(!operation().isUnary());
    }

    public void calculate() {
        CalculationResult result = controller.calculate(
                inputA.getSystem(), inputA.getValues(),
                inputB.getSystem(), inputB.getValues(),
                operation(), CoordinateSystem.fromLabel(outputBox.selected()));
        resultView.show(result);
        if (result.ok) {
            plotView.show(result.plot);
        }
    }

    public void clear() {
        inputA.clear();
        inputB.clear();
        resultView.showPlaceholder();
        plotView.show(null);
    }

    /** A = (2, 3, 4) Cartesian, B = (5, 30°, 6) cylindrical. */
    public void loadExample() {
        inputA.setValues(CART, "2", "3", "4");
        inputB.setValues(CYL, "5", "30", "6");
        operationBox.select(PointOperation.ADD.label());
        outputBox.select(CART.label());
        onOperationChanged();
        resultView.showPlaceholder();
        plotView.show(null);
    }
}
