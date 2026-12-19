package controllers;

import java.util.ArrayList;
import java.util.List;

import models.CoordinateSystem;
import models.HistoryEntry;
import models.Point;
import models.Vector;
import models.VectorOperation;
import services.CoordinateService;
import services.HistoryService;
import services.MathDomainException;
import services.VectorCoordinateService;
import services.VectorOperationsService;

/**
 * Vector Lab controller.
 *
 * Pipeline (the same for every operation):
 *  1. parse + validate A and B (when needed) with their location points, and the evaluation point E
 *     (the point of A, the point of B, or another point),
 *  2. convert the points to Cartesian,
 *  3. convert A and B to Cartesian components using the local bases AT THEIR OWN POINTS,
 *  4. perform the operation in Cartesian space (vectors are free vectors),
 *  5. convert the result to the output system with the local basis AT E,
 *  6. build a display-only result object.
 */
public class VectorController {
    private final HistoryService history;
    private final Settings settings;

    public VectorController(HistoryService history, Settings settings) {
        this.history = history;
        this.settings = settings;
    }

    private static String symbol(VectorOperation op) {
        switch (op) {
            case ADD:
                return "A + B";
            case SUBTRACT:
                return "A − B";
            case DOT:
                return "A · B";
            case CROSS:
                return "A × B";
            case MAGNITUDE:
                return "|A|";
            case TRANSFORM:
                return "A";
            default:
                return "A / |A|";
        }
    }

    /** Result of the Cartesian computation: exactly one of the two fields is non-null. */
    private record Computed(Double scalar, Vector vector) {
    }

    /**
     * @param inputA     vector A with its location point
     * @param inputB     vector B with its location point (ignored by single-vector operations)
     * @param where      which point is the evaluation point E of the result
     * @param other      the evaluation point when {@code where == OTHER}
     * @param operation  the operation
     * @param outputSystem system of the result components (vector results only)
     */
    public CalculationResult calculate(VectorInput inputA, VectorInput inputB, EvaluationPoint where,
                                       PointInput other, VectorOperation operation, CoordinateSystem outputSystem) {
        int d = settings.decimals();
        boolean needsB = !operation.isUnary();
        double[] rawLocA;
        double[] rawA;
        double[] rawLocB = null;
        double[] rawB = null;
        double[] rawE = null;
        Point locA;
        Point locB = null;
        Point e;
        Vector a;
        Vector b = null;
        Computed computed;
        double[] outComponents = null;
        try {
            rawLocA = Common.parseTriplet(inputA.location().values(), inputA.location().system().pointLabels(),
                    "Vector A location");
            rawA = Common.parseTriplet(inputA.values(), inputA.system().vectorLabels(), "Vector A");
            if (needsB) {
                rawLocB = Common.parseTriplet(inputB.location().values(), inputB.location().system().pointLabels(),
                        "Vector B location");
                rawB = Common.parseTriplet(inputB.values(), inputB.system().vectorLabels(), "Vector B");
            }
            locA = point("Vector A location", inputA.location().system(), rawLocA);
            if (needsB) {
                locB = point("Vector B location", inputB.location().system(), rawLocB);
            }
            switch (where) {
                case AT_A:
                    e = locA;
                    break;
                case AT_B:
                    if (!needsB) {
                        throw new ValidationException("Vector B is not used by this operation; "
                                + "choose Vector A's point or another point as the evaluation point.");
                    }
                    e = locB;
                    break;
                default:
                    rawE = Common.parseTriplet(other.values(), other.system().pointLabels(), "Evaluation point");
                    e = point("Evaluation point", other.system(), rawE);
                    break;
            }
            a = toCartesian("Vector A", inputA.system(), rawA, locA);
            if (needsB) {
                b = toCartesian("Vector B", inputB.system(), rawB, locB);
            }
            computed = compute(operation, a, b);
            if (computed.vector() != null) {
                try {
                    outComponents = VectorCoordinateService.fromCartesian(outputSystem, computed.vector(), e);
                } catch (MathDomainException exc) {
                    throw new ValidationException("Output (" + outputSystem.label() + "): " + exc.getMessage(), exc);
                }
            }
        } catch (ValidationException | MathDomainException exc) {
            return CalculationResult.failure(exc.getMessage());
        }

        String symbol = symbol(operation);
        List<ResultSection> sections = new ArrayList<>();
        String summary;
        String historyResult;

        if (computed.scalar() != null) {
            String text = Common.formatNumber(computed.scalar(), d);
            sections.add(new ResultSection("Result (scalar)", new ArrayList<>(List.of(new Row(symbol, text)))));
            summary = symbol + " = " + text;
            historyResult = symbol + " = " + text;
        } else {
            List<Row> outRows = Common.vectorRows(outputSystem, outComponents, d);
            sections.add(new ResultSection("Result (" + outputSystem.label() + " components at E)", outRows));
            if (outputSystem != CoordinateSystem.CARTESIAN) {
                sections.add(new ResultSection("Same vector in Cartesian",
                        Common.vectorRows(CoordinateSystem.CARTESIAN, computed.vector().asArray(), d)));
            }
            summary = symbol + " = " + Common.tupleText(outRows);
            historyResult = outputSystem.label() + " " + Common.tupleText(outRows);
        }

        sections.add(pointSection("Evaluation point E  (" + where.label() + ")", "E", e, d));
        List<Row> locationRows = new ArrayList<>();
        locationRows.add(new Row("A is at", cartesianText(locA, d)));
        if (locB != null) {
            locationRows.add(new Row("B is at", cartesianText(locB, d)));
        }
        sections.add(new ResultSection("Vector locations (Cartesian)", locationRows));
        List<Row> inputRows = new ArrayList<>();
        inputRows.add(new Row("A", Common.tupleText(Common.vectorRows(CoordinateSystem.CARTESIAN, a.asArray(), d))));
        if (b != null) {
            inputRows.add(new Row("B", Common.tupleText(Common.vectorRows(CoordinateSystem.CARTESIAN, b.asArray(), d))));
        }
        sections.add(new ResultSection("Input vectors converted to Cartesian", inputRows));

        List<String> notes = new ArrayList<>();
        addNote(notes, inputA.system(), locA);
        if (b != null) {
            addNote(notes, inputB.system(), locB);
        }
        if (computed.vector() != null) {
            addNote(notes, outputSystem, e);
        }
        if (locB != null && distance(locA, locB) > 1e-12) {
            notes.add("A and B are located at different points: each is converted with the unit vectors at its own "
                    + "point, then they are combined as free vectors.");
        }
        if (computed.scalar() != null) {
            notes.add("Scalar results do not depend on any coordinate system, so no output system is used.");
        }

        history.add(new HistoryEntry(
                "Vector Lab",
                operation.label(),
                historyInputs(inputA, rawA, rawLocA, inputB, rawB, rawLocB, where, other, rawE, d),
                historyResult));

        PlotData plot = new PlotData();
        boolean evalIsA = where == EvaluationPoint.AT_A;
        boolean evalIsB = where == EvaluationPoint.AT_B;
        String labelA = evalIsA ? "P_A (eval.)" : "P_A";
        plot.add(plotPoint(labelA, PlotData.Role.A, locA));
        String focus = labelA;
        if (locB != null) {
            String labelB = evalIsB ? "P_B (eval.)" : "P_B";
            plot.add(plotPoint(labelB, PlotData.Role.B, locB));
            if (evalIsB) {
                focus = labelB;
            }
        }
        if (where == EvaluationPoint.OTHER) {
            plot.add(plotPoint("E", PlotData.Role.P, e));
            focus = "E";
        }
        plot.focusLabel(focus);
        plot.add(new PlotData.Vec("A", PlotData.Role.A, locA.x(), locA.y(), locA.z(), a.x(), a.y(), a.z(), false));
        if (b != null) {
            plot.add(new PlotData.Vec("B", PlotData.Role.B, locB.x(), locB.y(), locB.z(), b.x(), b.y(), b.z(), false));
        }
        if (computed.vector() != null) {
            Vector r = computed.vector();
            boolean same = operation == VectorOperation.TRANSFORM;
            plot.add(new PlotData.Vec(same ? "A (transformed)" : symbol, PlotData.Role.RESULT,
                    e.x(), e.y(), e.z(), r.x(), r.y(), r.z(), same && distance(locA, e) < 1e-12));
            if (same) {
                plot.note("Transformation only re-expresses A (drawn at E), so the vector itself does not change.");
            }
        } else {
            plot.note("The result is a scalar, so it is not drawn.");
        }
        return CalculationResult.success("Vector " + operation.shortName(), summary, sections, notes, plot);
    }

    private static Point point(String name, CoordinateSystem system, double[] raw) {
        try {
            return CoordinateService.toCartesian(system, raw);
        } catch (MathDomainException exc) {
            throw new ValidationException(name + ": " + exc.getMessage(), exc);
        }
    }

    private static double distance(Point p, Point q) {
        return Math.sqrt(Math.pow(p.x() - q.x(), 2) + Math.pow(p.y() - q.y(), 2) + Math.pow(p.z() - q.z(), 2));
    }

    private static String cartesianText(Point p, int d) {
        return Common.tupleText(Common.pointRows(CoordinateSystem.CARTESIAN, p.asArray(), d));
    }

    private static void addNote(List<String> notes, CoordinateSystem system, Point at) {
        String note = VectorCoordinateService.conventionNote(system, at);
        if (note != null && !notes.contains(note)) {
            notes.add(note);
        }
    }

    // ------------------------------------------------------------------ //

    private static Vector toCartesian(String name, CoordinateSystem system, double[] raw, Point p) {
        try {
            return VectorCoordinateService.toCartesian(system, raw, p);
        } catch (MathDomainException exc) {
            throw new ValidationException(name + " (" + system.label() + "): " + exc.getMessage(), exc);
        }
    }

    private static Computed compute(VectorOperation operation, Vector a, Vector b) {
        switch (operation) {
            case ADD:
                return new Computed(null, VectorOperationsService.cleaned(VectorOperationsService.add(a, b)));
            case SUBTRACT:
                return new Computed(null, VectorOperationsService.cleaned(VectorOperationsService.subtract(a, b)));
            case CROSS:
                return new Computed(null, VectorOperationsService.cleaned(VectorOperationsService.cross(a, b)));
            case NORMALIZE:
                return new Computed(null, VectorOperationsService.cleaned(VectorOperationsService.normalize(a)));
            case TRANSFORM:
                return new Computed(null, VectorOperationsService.cleaned(a));
            case DOT:
                return new Computed(VectorOperationsService.dot(a, b), null);
            default:
                return new Computed(VectorOperationsService.magnitude(a), null);
        }
    }

    static PlotData.Pt plotPoint(String label, PlotData.Role role, Point p) {
        return new PlotData.Pt(label, role, p.x(), p.y(), p.z(),
                CoordinateService.fromCartesian(CoordinateSystem.CYLINDRICAL, p),
                CoordinateService.fromCartesian(CoordinateSystem.SPHERICAL, p));
    }

    private static ResultSection pointSection(String title, String name, Point p, int d) {
        List<Row> rows = new ArrayList<>();
        rows.add(new Row(name + " (Cartesian)",
                Common.tupleText(Common.pointRows(CoordinateSystem.CARTESIAN, p.asArray(), d))));
        for (CoordinateSystem system : new CoordinateSystem[]{CoordinateSystem.CYLINDRICAL, CoordinateSystem.SPHERICAL}) {
            double[] values = CoordinateService.fromCartesian(system, p);
            rows.add(new Row(name + " (" + system.label() + ")", Common.tupleText(Common.pointRows(system, values, d))));
        }
        return new ResultSection(title, rows);
    }

    private static String historyInputs(VectorInput a, double[] rawA, double[] rawLocA,
                                        VectorInput b, double[] rawB, double[] rawLocB,
                                        EvaluationPoint where, PointInput other, double[] rawE, int d) {
        List<String> parts = new ArrayList<>();
        parts.add("A = " + Common.describeVectorInput(a.system(), rawA, d)
                + " at " + Common.describePointInput(a.location().system(), rawLocA, d));
        if (rawB != null) {
            parts.add("B = " + Common.describeVectorInput(b.system(), rawB, d)
                    + " at " + Common.describePointInput(b.location().system(), rawLocB, d));
        }
        parts.add("E = " + (rawE != null ? Common.describePointInput(other.system(), rawE, d) : where.label()));
        return String.join(";  ", parts);
    }
}
