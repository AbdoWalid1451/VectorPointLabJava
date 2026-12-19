package controllers;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import models.CoordinateSystem;

/** Shared controller helpers: parsing, validation and number formatting. */
public final class Common {
    private static final Pattern NUMBER = Pattern.compile("[+-]?(\\d+\\.?\\d*|\\.\\d+)([eE][+-]?\\d+)?");
    private static final Pattern NON_FINITE = Pattern.compile("[+-]?(inf|infinity|nan)", Pattern.CASE_INSENSITIVE);

    private Common() {
    }

    // ------------------------------------------------------------------ //
    // Parsing
    // ------------------------------------------------------------------ //

    /** Parses a user-entered number. Accepts ',' as decimal separator. */
    public static double parseNumber(String text, String fieldName) {
        String original = text == null ? "" : text.strip();
        String cleaned = original.replace(',', '.');
        if (cleaned.isEmpty()) {
            throw new ValidationException(fieldName + ": a value is required.");
        }
        if (NON_FINITE.matcher(cleaned).matches()) {
            throw new ValidationException(fieldName + ": value must be a finite number.");
        }
        if (!NUMBER.matcher(cleaned).matches()) {
            throw new ValidationException(fieldName + ": “" + original + "” is not a valid number.");
        }
        double value;
        try {
            value = Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + ": “" + original + "” is not a valid number.", e);
        }
        if (!Double.isFinite(value)) {
            throw new ValidationException(fieldName + ": value must be a finite number.");
        }
        return value;
    }

    public static double[] parseTriplet(List<String> texts, String[] labels, String prefix) {
        if (texts.size() != 3) {
            throw new ValidationException(prefix + ": exactly three values are required.");
        }
        double[] values = new double[3];
        for (int i = 0; i < 3; i++) {
            values[i] = parseNumber(texts.get(i), prefix + " – " + labels[i]);
        }
        return values;
    }

    // ------------------------------------------------------------------ //
    // Formatting
    // ------------------------------------------------------------------ //

    /** Fixed-point text with {@code decimals} digits, never "-0.0000". Rounds like Python's format(). */
    public static String formatNumber(double value, int decimals) {
        BigDecimal rounded = new BigDecimal(value).setScale(decimals, RoundingMode.HALF_EVEN);
        if (rounded.signum() == 0) {
            rounded = BigDecimal.ZERO.setScale(decimals);
        }
        return rounded.toPlainString();
    }

    public static String formatAngle(double value, int decimals) {
        return formatNumber(value, decimals) + "°";
    }

    /** Rows (label, text) for point coordinates; angles carry a degree sign. */
    public static List<Row> pointRows(CoordinateSystem system, double[] values, int decimals) {
        String[] labels = system.pointLabels();
        List<Row> rows = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            String text = system.isPointAngle(i) ? formatAngle(values[i], decimals) : formatNumber(values[i], decimals);
            rows.add(new Row(labels[i], text));
        }
        return rows;
    }

    /** Rows (label, text) for vector components (never angles). */
    public static List<Row> vectorRows(CoordinateSystem system, double[] values, int decimals) {
        String[] labels = system.vectorLabels();
        List<Row> rows = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            rows.add(new Row(labels[i], formatNumber(values[i], decimals)));
        }
        return rows;
    }

    public static String tupleText(List<Row> rows) {
        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < rows.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(rows.get(i).value());
        }
        return sb.append(")").toString();
    }

    public static String describePointInput(CoordinateSystem system, double[] values, int decimals) {
        return system.label() + " " + tupleText(pointRows(system, values, decimals));
    }

    public static String describeVectorInput(CoordinateSystem system, double[] values, int decimals) {
        return system.label() + " " + tupleText(vectorRows(system, values, decimals));
    }

}
