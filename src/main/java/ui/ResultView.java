package ui;

import controllers.CalculationResult;
import controllers.ResultSection;
import controllers.Row;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Displays a {@link CalculationResult}. Display only: no mathematics. */
public class ResultView extends VBox {
    public static final String PLACEHOLDER = "Enter your values and press Calculate. Results appear here.";

    private final VBox content = new VBox(8);
    private final Label status = new Label();
    private final StringBuilder plain = new StringBuilder();

    public ResultView() {
        super(10);
        getStyleClass().add("card");
        setPadding(new Insets(16));

        Label title = new Label("Result");
        title.getStyleClass().add("card-title");
        status.getStyleClass().add("status-ok");
        Button copy = Ui.secondary("Copy result", this::copy);
        HBox header = new HBox(10, title, Ui.grow(), status, copy);
        header.setAlignment(Pos.CENTER_LEFT);
        getChildren().addAll(header, content);
        showPlaceholder();
    }

    public void showPlaceholder() {
        content.getChildren().setAll(Ui.muted(PLACEHOLDER));
        plain.setLength(0);
        plain.append(PLACEHOLDER);
        status.setText("");
    }

    public void show(CalculationResult result) {
        content.getChildren().clear();
        plain.setLength(0);
        status.setText("");
        if (!result.ok) {
            Label head = new Label("⚠  Input error");
            head.getStyleClass().add("error-title");
            Label msg = new Label(result.error);
            msg.getStyleClass().add("error-text");
            msg.setWrapText(true);
            VBox box = new VBox(4, head, msg);
            box.getStyleClass().add("error-box");
            content.getChildren().add(box);
            plain.append("Input error\n").append(result.error);
            return;
        }
        Label title = new Label(result.title);
        title.getStyleClass().add("result-title");
        Label summary = new Label(result.summary);
        summary.getStyleClass().add("summary-chip");
        summary.setWrapText(true);
        content.getChildren().addAll(title, summary);
        plain.append(result.title).append('\n').append(result.summary).append('\n');

        for (ResultSection section : result.sections) {
            Label st = new Label(section.title.toUpperCase());
            st.getStyleClass().add("section-title");
            GridPane grid = new GridPane();
            grid.setHgap(18);
            grid.setVgap(3);
            ColumnConstraints c0 = new ColumnConstraints();
            c0.setMinWidth(130);
            ColumnConstraints c1 = new ColumnConstraints();
            c1.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().addAll(c0, c1);
            int r = 0;
            plain.append('\n').append(section.title).append('\n');
            for (Row row : section.rows) {
                Label l = new Label(row.label());
                l.getStyleClass().add("row-label");
                Label v = new Label(row.value());
                v.getStyleClass().add("row-value");
                v.setWrapText(true);
                grid.add(l, 0, r);
                grid.add(v, 1, r);
                r++;
                plain.append(row.label()).append("\t").append(row.value()).append('\n');
            }
            VBox block = new VBox(4, st, grid);
            block.setPadding(new Insets(8, 0, 0, 0));
            content.getChildren().add(block);
        }
        if (!result.notes.isEmpty()) {
            Label nt = new Label("NOTES");
            nt.getStyleClass().add("section-title");
            VBox notes = new VBox(3, nt);
            notes.setPadding(new Insets(8, 0, 0, 0));
            plain.append("\nNotes\n");
            for (String n : result.notes) {
                Label l = new Label("•  " + n);
                l.getStyleClass().add("note");
                l.setWrapText(true);
                notes.getChildren().add(l);
                plain.append("• ").append(n).append('\n');
            }
            content.getChildren().add(notes);
        }
    }

    /** The plain text currently displayed (used for copying and by tests). */
    public String text() {
        return plain.toString();
    }

    private void copy() {
        try {
            ClipboardContent cc = new ClipboardContent();
            cc.putString(text().strip());
            Clipboard.getSystemClipboard().setContent(cc);
            status.setText("Copied ✓");
        } catch (RuntimeException e) {
            status.setText("Clipboard not available");
        }
    }
}
