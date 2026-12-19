package ui;

import java.util.function.Consumer;

import controllers.Settings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import services.HistoryService;

/** Home page: overview and shortcuts. */
public class Dashboard extends BorderPane {
    private static final String[] PIPELINE = {
        "Convert each vector's location point (and the evaluation point E) to Cartesian.",
        "Compute the local unit vectors (eρ, eφ, ez  or  er, eθ, eφ) at each vector's own point.",
        "Convert vectors A and B to Cartesian components with their unit vectors.",
        "Perform the operation in Cartesian space.",
        "Convert the result to the chosen output system using the unit vectors at E.",
        "Display the result and draw it in 3D.",
    };

    private final HistoryService history;
    private final Settings settings;
    private final Label countLabel = new Label();
    private final Label decimalsLabel = new Label();

    public Dashboard(Consumer<String> navigate, HistoryService history, Settings settings) {
        this.history = history;
        this.settings = settings;
        getStyleClass().add("page");

        VBox page = new VBox(18);
        page.setPadding(new Insets(28, 32, 28, 32));
        page.getChildren().add(Ui.pageHeader("3D Vector & Point Calculator",
                "Calculate with points and vectors in Cartesian, cylindrical and spherical coordinates, "
                        + "and see every result drawn in 3D."));

        FlowPane features = new FlowPane(16, 16);
        String[][] items = {
            {"Vector Lab", "Add, subtract, dot, cross, magnitude, normalize and transform vectors. Every vector "
                    + "has its own point and coordinate system; the result is expressed at an evaluation point you choose. "
                    + "A, B and the result are drawn as arrows.", "vector", "Open Vector Lab"},
            {"Point Lab", "Add, subtract and transform points entered in any coordinate system. The points and "
                    + "the result are drawn in 3D with their position vectors.", "point", "Open Point Lab"},
            {"History", "Review every calculation of this session with its inputs and result.", "history",
                "Open History"},
        };
        for (String[] f : items) {
            VBox card = Ui.card(f[0]);
            card.setPrefWidth(330);
            Label text = Ui.muted(f[1]);
            text.setMinHeight(96);
            text.setAlignment(Pos.TOP_LEFT);
            Button open = Ui.primary(f[3], () -> navigate.accept(f[2]));
            card.getChildren().addAll(text, open);
            features.getChildren().add(card);
        }
        page.getChildren().add(features);

        FlowPane info = new FlowPane(16, 16);
        VBox pipeline = Ui.card("How a vector calculation works");
        pipeline.setPrefWidth(520);
        for (int i = 0; i < PIPELINE.length; i++) {
            Label number = new Label(String.valueOf(i + 1));
            number.getStyleClass().add("step-number");
            number.setMinSize(24, 24);
            number.setAlignment(Pos.CENTER);
            Label line = new Label(PIPELINE[i]);
            line.setWrapText(true);
            line.getStyleClass().add("body-text");
            HBox row = new HBox(12, number, line);
            row.setAlignment(Pos.CENTER_LEFT);
            pipeline.getChildren().add(row);
        }
        VBox session = Ui.card("This session");
        session.setPrefWidth(300);
        countLabel.getStyleClass().add("big-number");
        Label calcs = Ui.muted("calculations performed");
        decimalsLabel.getStyleClass().add("body-text");
        Label degrees = new Label("Angles are entered and displayed in degrees (°).");
        degrees.getStyleClass().add("body-text");
        degrees.setWrapText(true);
        session.getChildren().addAll(countLabel, calcs, decimalsLabel, degrees);
        info.getChildren().addAll(pipeline, session);
        page.getChildren().add(info);

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("flat-scroll");
        setCenter(scroll);

        history.subscribe(this::refresh);
        refresh();
    }

    public void refresh() {
        countLabel.setText(String.valueOf(history.size()));
        decimalsLabel.setText("Result precision: " + settings.decimals() + " decimal places");
    }

    public String countText() {
        return countLabel.getText();
    }
}
