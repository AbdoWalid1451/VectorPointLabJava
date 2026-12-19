package ui;

import java.util.LinkedHashMap;
import java.util.Map;

import controllers.PointController;
import controllers.Settings;
import controllers.VectorController;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import services.HistoryService;

/** Main window content: sidebar navigation + page container. */
public class MainWindow extends BorderPane {
    // 20x20 icon paths
    private static final String ICON_DASH = "M3 3h6v6H3zM11 3h6v6h-6zM3 11h6v6H3zM11 11h6v6h-6z";
    private static final String ICON_VECTOR = "M5 15.5L12.5 8H9V6h7v7h-2V9.5L6.5 17z";
    private static final String ICON_POINT = "M10 4a6 6 0 1 0 0.01 0zM10 8a2 2 0 1 1-0.01 0z";
    private static final String ICON_HISTORY = "M10 3a7 7 0 1 0 7 7h-2a5 5 0 1 1-5-5v3l4-4-4-4v3zM9 7h2v4l3 2-1 1.5-4-2.5z";
    private static final String ICON_INFO = "M10 3a7 7 0 1 0 0.01 0zM9 9h2v6H9zM9 5h2v2H9z";

    private final Settings settings;
    private final Map<String, Node> pages = new LinkedHashMap<>();
    private final Map<String, ToggleButton> navButtons = new LinkedHashMap<>();
    private final ToggleGroup navGroup = new ToggleGroup();
    private final StackPane content = new StackPane();
    private final Dashboard dashboard;
    private final VectorLab vectorLab;
    private final PointLab pointLab;
    private final HistoryView historyView;
    private final AboutView aboutView;
    private final Spinner<Integer> decimalsSpinner;
    private String current = "";
    private TitleBar titleBar;

    public MainWindow(VectorController vectorController, PointController pointController,
                      HistoryService history, Settings settings) {
        this.settings = settings;
        getStyleClass().add("root-pane");

        decimalsSpinner = new Spinner<>(Settings.MIN_DECIMALS, Settings.MAX_DECIMALS, settings.decimals());
        decimalsSpinner.setPrefWidth(96);
        decimalsSpinner.valueProperty().addListener((o, a, b) -> onDecimals());

        dashboard = new Dashboard(this::showPage, history, settings);
        vectorLab = new VectorLab(vectorController);
        pointLab = new PointLab(pointController);
        historyView = new HistoryView(history);
        aboutView = new AboutView();

        setLeft(buildSidebar());
        register("dashboard", dashboard);
        register("vector", vectorLab);
        register("point", pointLab);
        register("history", historyView);
        register("about", aboutView);
        setCenter(content);
        showPage("dashboard");
    }

    private void register(String key, Node page) {
        pages.put(key, page);
        page.setVisible(false);
        content.getChildren().add(page);
    }

    /**
     * Turns the (undecorated) stage into a custom window: title bar with Minimize / Maximize / Close,
     * dragging and edge resizing. Call after the scene has been created.
     */
    public void installWindowChrome(javafx.stage.Stage stage) {
        TitleBar bar = new TitleBar(stage);
        titleBar = bar;
        setTop(bar);
        WindowResizer.install(stage.getScene(), stage, bar);
        getStyleClass().add("window-frame");
    }

    public TitleBar titleBar() {
        return titleBar;
    }

    public Dashboard dashboard() {
        return dashboard;
    }

    public VectorLab vectorLab() {
        return vectorLab;
    }

    public PointLab pointLab() {
        return pointLab;
    }

    public HistoryView historyView() {
        return historyView;
    }

    public String currentPage() {
        return current;
    }

    private VBox buildSidebar() {
        VBox side = new VBox(4);
        side.getStyleClass().add("sidebar");
        side.setPrefWidth(236);
        side.setMinWidth(236);

        Label logo = new Label("VP");
        logo.getStyleClass().add("logo-mark");
        logo.setAlignment(Pos.CENTER);
        Label brand = new Label("VP Lab");
        brand.getStyleClass().add("brand");
        Label tagline = new Label("Vectors & points in 3D");
        tagline.getStyleClass().add("tagline");
        VBox brandText = new VBox(0, brand, tagline);
        javafx.scene.layout.HBox brandRow = new javafx.scene.layout.HBox(12, logo, brandText);
        brandRow.setAlignment(Pos.CENTER_LEFT);
        brandRow.setPadding(new Insets(0, 0, 22, 4));
        side.getChildren().add(brandRow);

        addNav(side, "dashboard", "Dashboard", ICON_DASH);
        addNav(side, "vector", "Vector Lab", ICON_VECTOR);
        addNav(side, "point", "Point Lab", ICON_POINT);
        addNav(side, "history", "History", ICON_HISTORY);
        addNav(side, "about", "About", ICON_INFO);

        VBox spacer = new VBox();
        VBox.setVgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        Label caption = new Label("DECIMAL PLACES");
        caption.getStyleClass().add("side-caption");
        Label hint = new Label("Applies to the next calculation.");
        hint.getStyleClass().add("side-hint");
        side.getChildren().addAll(spacer, caption, decimalsSpinner, hint);
        return side;
    }

    private void addNav(VBox side, String key, String text, String iconPath) {
        ToggleButton b = new ToggleButton(text);
        b.setGraphic(Ui.icon(iconPath));
        b.setToggleGroup(navGroup);
        b.getStyleClass().add("nav-button");
        b.setMaxWidth(Double.MAX_VALUE);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setGraphicTextGap(12);
        b.setOnAction(e -> showPage(key));
        navButtons.put(key, b);
        side.getChildren().add(b);
    }

    private void onDecimals() {
        Integer value = decimalsSpinner.getValue();
        if (value != null) {
            settings.setDecimals(value);
        }
        if (dashboard != null) {
            dashboard.refresh();
        }
    }

    /** Sets the decimals field the way a user would type it (used by tests). */
    public void setDecimalsFromUi(int decimals) {
        decimalsSpinner.getValueFactory().setValue(
                Math.max(Settings.MIN_DECIMALS, Math.min(Settings.MAX_DECIMALS, decimals)));
    }

    public void showPage(String key) {
        if (!pages.containsKey(key)) {
            return;
        }
        boolean first = current.isEmpty();
        for (Map.Entry<String, Node> e : pages.entrySet()) {
            e.getValue().setVisible(e.getKey().equals(key));
        }
        navButtons.get(key).setSelected(true);
        current = key;
        if (!first) {
            FadeTransition fade = new FadeTransition(Duration.millis(220), pages.get(key));
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.play();
        }
    }
}
