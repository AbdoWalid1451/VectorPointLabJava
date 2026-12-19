package ui;

import java.util.List;

import controllers.CalculationResult;
import controllers.EvaluationPoint;
import controllers.VectorController;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import models.CoordinateSystem;
import models.VectorOperation;

/**
 * Vector Lab page: inputs on the left, 3D view + result on the right.
 * UI only; every calculation goes through {@link VectorController}.
 */
public class VectorLab extends BorderPane {
    private static final CoordinateSystem CART = CoordinateSystem.CARTESIAN;
    private static final CoordinateSystem CYL = CoordinateSystem.CYLINDRICAL;
    private static final CoordinateSystem SPH = CoordinateSystem.SPHERICAL;

    private final VectorController controller;
    public final LocatedVectorInput cardA;
    public final LocatedVectorInput cardB;
    public final EvaluationPointCard evalCard;
    public final Ui.LabeledCombo operationBox;
    public final Ui.LabeledCombo outputBox;
    public final ResultView resultView = new ResultView();
    public final PlotView plotView = new PlotView();

    public VectorLab(VectorController controller) {
        this.controller = controller;
        getStyleClass().add("page");

        cardA = new LocatedVectorInput("Vector A", "dot-a", this::calculate);
        cardB = new LocatedVectorInput("Vector B", "dot-b", this::calculate);
        evalCard = new EvaluationPointCard(this::calculate, () -> { });

        operationBox = new Ui.LabeledCombo("Operation", VectorOperation.labels());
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
                Ui.pageHeader("Vector Lab",
                        "Every vector is located at its own point. Choose the evaluation point from them, "
                                + "or add another point."),
                cardA, cardB, evalCard, options);
        left.setPadding(new Insets(20, 16, 20, 22));
        ScrollPane leftScroll = new ScrollPane(left);
        leftScroll.setFitToWidth(true);
        leftScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        leftScroll.getStyleClass().add("flat-scroll");
        leftScroll.setMinWidth(360);
        leftScroll.setPrefWidth(400);

        plotView.enableAnchorChoice(true);
        ScrollPane resultScroll = new ScrollPane(resultView);
        resultScroll.setFitToWidth(true);
        resultScroll.getStyleClass().add("flat-scroll");
        resultScroll.setMinHeight(120);

        SplitPane right = new SplitPane(plotView, resultScroll);
        right.setOrientation(Orientation.VERTICAL);
        right.setDividerPositions(0.66);
        SplitPane.setResizableWithParent(resultScroll, Boolean.TRUE);
        VBox.setVgrow(right, Priority.ALWAYS);
        BorderPane rightPane = new BorderPane(right);
        rightPane.setPadding(new Insets(22, 24, 22, 6));

        setLeft(leftScroll);
        setCenter(rightPane);
        onOperationChanged();
    }

    public VectorOperation operation() {
        return VectorOperation.fromLabel(operationBox.selected());
    }

    public void setOperation(VectorOperation operation) {
        operationBox.select(operation.label());
        onOperationChanged();
    }

    public void setOutputSystem(CoordinateSystem system) {
        outputBox.select(system.label());
    }

    private void onOperationChanged() {
        cardB.setActive(!operation().isUnary());
        evalCard.setBAvailable(!operation().isUnary());
        outputBox.setActive(operation().usesOutputSystem());
    }

    public void calculate() {
        CalculationResult result = controller.calculate(
                cardA.input(), cardB.input(), evalCard.choice(), evalCard.other(),
                operation(), CoordinateSystem.fromLabel(outputBox.selected()));
        resultView.show(result);
        if (result.ok) {
            plotView.show(result.plot);
        }
    }

    public void clear() {
        cardA.clear();
        cardB.clear();
        evalCard.customInput().clear();
        resultView.showPlaceholder();
        plotView.show(null);
    }

    /**
     * A = (1, 2, 3) Cartesian at (2, 0, 0); B = (2, 3, 1) cylindrical at the spherical point (5, 60°, 45°);
     * the result is expressed at B's point.
     */
    public void loadExample() {
        cardA.set(CART, List.of("1", "2", "3"), CART, List.of("2", "0", "0"));
        cardB.set(CYL, List.of("2", "3", "1"), SPH, List.of("5", "60", "45"));
        evalCard.select(EvaluationPoint.AT_B);
        operationBox.select(VectorOperation.ADD.label());
        outputBox.select(SPH.label());
        onOperationChanged();
        resultView.showPlaceholder();
        plotView.show(null);
    }
}
