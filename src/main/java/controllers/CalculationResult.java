package controllers;

import java.util.ArrayList;
import java.util.List;

/** What a controller hands to the UI. The UI only displays it. */
public class CalculationResult {
    public final boolean ok;
    public final String title;
    public final String summary;
    public final List<ResultSection> sections;
    public final List<String> notes;
    public final String error;
    /** Data for the 3D view; null when the calculation failed. */
    public final PlotData plot;

    private CalculationResult(boolean ok, String title, String summary, List<ResultSection> sections,
                              List<String> notes, String error, PlotData plot) {
        this.ok = ok;
        this.title = title;
        this.summary = summary;
        this.sections = sections;
        this.notes = notes;
        this.error = error;
        this.plot = plot;
    }

    public static CalculationResult success(String title, String summary, List<ResultSection> sections,
                                            List<String> notes, PlotData plot) {
        return new CalculationResult(true, title, summary, sections, notes, null, plot);
    }

    public static CalculationResult success(String title, String summary, List<ResultSection> sections,
                                            List<String> notes) {
        return success(title, summary, sections, notes, null);
    }

    public static CalculationResult failure(String message) {
        return new CalculationResult(false, "", "", new ArrayList<>(), new ArrayList<>(), message, null);
    }
}
