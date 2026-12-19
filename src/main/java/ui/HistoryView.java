package ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import models.HistoryEntry;
import services.HistoryService;

/** Calculation history page. */
public class HistoryView extends BorderPane {
    private final HistoryService history;
    private final TableView<HistoryEntry> table = new TableView<>();
    private final Label detail = new Label();
    private final Label countLabel = new Label();

    public HistoryView(HistoryService history) {
        this.history = history;
        getStyleClass().add("page");

        TableColumn<HistoryEntry, String> time = column("Time", 90, HistoryEntry::timeText);
        TableColumn<HistoryEntry, String> lab = column("Lab", 110, HistoryEntry::lab);
        TableColumn<HistoryEntry, String> op = column("Operation", 230, HistoryEntry::operation);
        TableColumn<HistoryEntry, String> result = column("Result", 420, HistoryEntry::result);
        table.getColumns().add(time);
        table.getColumns().add(lab);
        table.getColumns().add(op);
        table.getColumns().add(result);
        result.prefWidthProperty().bind(table.widthProperty().subtract(90 + 110 + 230 + 26));
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        table.setPlaceholder(new Label("No calculations yet."));
        table.getSelectionModel().selectedItemProperty().addListener((o, a, e) -> {
            detail.setText(e == null ? "" : "Inputs:  " + e.inputs() + "\nResult:  " + e.result());
        });

        detail.getStyleClass().add("history-detail");
        detail.setWrapText(true);
        countLabel.getStyleClass().add("muted");
        HBox bar = new HBox(12, Ui.secondary("Clear history", history::clear), countLabel);
        bar.setAlignment(Pos.CENTER_LEFT);

        VBox card = Ui.card(null);
        card.setPadding(new Insets(12));
        VBox.setVgrow(table, Priority.ALWAYS);
        card.getChildren().add(table);

        VBox box = new VBox(14, Ui.pageHeader("Calculation History",
                "Every successful calculation of this session. Select a row to see its full inputs and result."),
                card, detail, bar);
        VBox.setVgrow(card, Priority.ALWAYS);
        box.setPadding(new Insets(28, 32, 28, 32));
        setCenter(box);

        history.subscribe(this::refresh);
        refresh();
    }

    private static TableColumn<HistoryEntry, String> column(String title, double width,
            java.util.function.Function<HistoryEntry, String> getter) {
        TableColumn<HistoryEntry, String> c = new TableColumn<>(title);
        c.setPrefWidth(width);
        c.setSortable(false);
        c.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(getter.apply(cd.getValue())));
        return c;
    }

    public void refresh() {
        List<HistoryEntry> shown = new ArrayList<>(history.entries());
        Collections.reverse(shown);
        table.setItems(FXCollections.observableArrayList(shown));
        detail.setText("");
        int n = shown.size();
        countLabel.setText(n + " calculation" + (n != 1 ? "s" : ""));
    }

    public int rowCount() {
        return table.getItems().size();
    }
}
