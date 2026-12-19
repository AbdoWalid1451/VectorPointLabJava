package controllers;

import java.util.ArrayList;
import java.util.List;

import models.CoordinateSystem;
import models.HistoryEntry;
import models.Point;
import models.PointOperation;
import services.CoordinateService;
import services.HistoryService;
import services.MathDomainException;
import services.PointOperationsService;

/** Point Lab controller: validates input, calls the services, builds the result. */
public class PointController {
    private final HistoryService history;
    private final Settings settings;

    public PointController(HistoryService history, Settings settings) {
        this.history = history;
        this.settings = settings;
    }

    public CalculationResult calculate(CoordinateSystem systemA, List<String> valuesA,
                                       CoordinateSystem systemB, List<String> valuesB,
                                       PointOperation operation, CoordinateSystem outputSystem) {
        int d = settings.decimals();
        double[] rawA;
        double[] rawB = null;
        Point a;
        Point b = null;
        Point result;
        double[] outValues;
        String symbol;
        try {
            rawA = Common.parseTriplet(valuesA, systemA.pointLabels(), "Point A");
            if (!operation.isUnary()) {
                rawB = Common.parseTriplet(valuesB, systemB.pointLabels(), "Point B");
            }
            try {
                a = CoordinateService.toCartesian(systemA, rawA);
            } catch (MathDomainException exc) {
                throw new ValidationException("Point A: " + exc.getMessage(), exc);
            }
            if (rawB != null) {
                try {
                    b = CoordinateService.toCartesian(systemB, rawB);
                } catch (MathDomainException exc) {
                    throw new ValidationException("Point B: " + exc.getMessage(), exc);
                }
            }

            if (operation == PointOperation.ADD) {
                result = PointOperationsService.add(a, b);
                symbol = "A + B";
            } else if (operation == PointOperation.SUBTRACT) {
                result = PointOperationsService.subtract(a, b);
                symbol = "A − B";
            } else {
                result = a;
                symbol = "A";
            }
            outValues = CoordinateService.fromCartesian(outputSystem, result);
        } catch (ValidationException | MathDomainException exc) {
            return CalculationResult.failure(exc.getMessage());
        }

        List<Row> outRows = Common.pointRows(outputSystem, outValues, d);
        List<ResultSection> sections = new ArrayList<>();
        sections.add(new ResultSection("Result (" + outputSystem.label() + ")", outRows));
        if (outputSystem != CoordinateSystem.CARTESIAN) {
            sections.add(new ResultSection("Same point in Cartesian",
                    Common.pointRows(CoordinateSystem.CARTESIAN, result.asArray(), d)));
        }
        List<Row> inputRows = new ArrayList<>();
        inputRows.add(new Row("A", Common.tupleText(Common.pointRows(CoordinateSystem.CARTESIAN, a.asArray(), d))));
        if (b != null) {
            inputRows.add(new Row("B", Common.tupleText(Common.pointRows(CoordinateSystem.CARTESIAN, b.asArray(), d))));
        }
        sections.add(new ResultSection(b != null ? "Inputs converted to Cartesian" : "Input converted to Cartesian",
                inputRows));

        List<String> notes = new ArrayList<>();
        if (b != null) {
            notes.add("Points are added/subtracted component-wise in Cartesian space "
                    + "(treated as position vectors from the origin).");
        }
        String note = CoordinateService.conventionNote(outputSystem, result);
        if (note != null) {
            notes.add(note);
        }

        String summary = symbol + " = " + Common.tupleText(outRows);
        history.add(new HistoryEntry(
                "Point Lab",
                operation.label(),
                "A = " + Common.describePointInput(systemA, rawA, d)
                        + (rawB != null ? ";  B = " + Common.describePointInput(systemB, rawB, d) : ""),
                outputSystem.label() + " " + Common.tupleText(outRows)));
        PlotData plot = new PlotData().positionLines(true);
        plot.add(VectorController.plotPoint("A", PlotData.Role.A, a));
        if (b != null) {
            plot.add(VectorController.plotPoint("B", PlotData.Role.B, b));
        }
        plot.add(VectorController.plotPoint(b == null ? "A (transformed)" : symbol, PlotData.Role.RESULT, result));
        if (b == null) {
            plot.note("Transformation only re-expresses A, so the result is the same point.");
        }
        return CalculationResult.success("Point " + operation.shortName(), summary, sections, notes, plot);
    }
}
