package ui;

import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.shape.SVGPath;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Custom window title bar for the undecorated stage: drag to move, double-click to maximize and the
 * three buttons Minimize / Maximize-Restore / Close.
 */
public class TitleBar extends HBox {
    private static final String ICON_MIN = "M2 9h10v1.6H2z";
    private static final String ICON_MAX = "M2.5 2.5h9v9h-9zM4.1 4.1v5.8h5.8V4.1z";
    private static final String ICON_RESTORE = "M4.5 2h7.5v7.5h-1.6V3.6H4.5zM2 4.5h7.5V12H2zM3.6 6.1v4.3h4.3V6.1z";
    private static final String ICON_CLOSE = "M3 2l4 4 4-4 1 1-4 4 4 4-1 1-4-4-4 4-1-1 4-4-4-4z";

    private final Stage stage;
    private final SVGPath maxIcon = icon(ICON_MAX);
    private boolean maximized;
    private Rectangle2D restoreBounds;
    private double dragX;
    private double dragY;

    public TitleBar(Stage stage) {
        this.stage = stage;
        getStyleClass().add("title-bar");
        setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("3D Vector & Point Calculator");
        title.getStyleClass().add("title-bar-text");
        Region spacer = Ui.grow();

        Button min = windowButton(icon(ICON_MIN), "win-min");
        min.setOnAction(e -> stage.setIconified(true));
        Button max = windowButton(maxIcon, "win-max");
        max.setOnAction(e -> toggleMaximize());
        Button close = windowButton(icon(ICON_CLOSE), "win-close");
        close.setOnAction(e -> stage.close());
        getChildren().addAll(title, spacer, min, max, close);

        setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                dragX = e.getScreenX() - stage.getX();
                dragY = e.getScreenY() - stage.getY();
            }
        });
        setOnMouseDragged(e -> {
            if (e.getButton() == MouseButton.PRIMARY && !maximized) {
                stage.setX(e.getScreenX() - dragX);
                stage.setY(e.getScreenY() - dragY);
            }
        });
        setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
                toggleMaximize();
            }
        });
    }

    private static SVGPath icon(String path) {
        SVGPath p = new SVGPath();
        p.setContent(path);
        p.getStyleClass().add("win-icon");
        return p;
    }

    private static Button windowButton(SVGPath icon, String styleClass) {
        Button b = new Button();
        b.setGraphic(icon);
        b.getStyleClass().addAll("win-btn", styleClass);
        b.setFocusTraversable(false);
        return b;
    }

    public boolean isMaximized() {
        return maximized;
    }

    /** Maximizes to the usable screen area (taskbar stays visible) or restores the previous size. */
    public void toggleMaximize() {
        if (maximized) {
            if (restoreBounds != null) {
                stage.setX(restoreBounds.getMinX());
                stage.setY(restoreBounds.getMinY());
                stage.setWidth(restoreBounds.getWidth());
                stage.setHeight(restoreBounds.getHeight());
            }
            maximized = false;
            maxIcon.setContent(ICON_MAX);
        } else {
            restoreBounds = new Rectangle2D(stage.getX(), stage.getY(), stage.getWidth(), stage.getHeight());
            Rectangle2D screen = Screen.getScreensForRectangle(stage.getX(), stage.getY(),
                    stage.getWidth(), stage.getHeight()).stream().findFirst().orElse(Screen.getPrimary())
                    .getVisualBounds();
            stage.setX(screen.getMinX());
            stage.setY(screen.getMinY());
            stage.setWidth(screen.getWidth());
            stage.setHeight(screen.getHeight());
            maximized = true;
            maxIcon.setContent(ICON_RESTORE);
        }
        getParent().requestLayout();
    }
}
