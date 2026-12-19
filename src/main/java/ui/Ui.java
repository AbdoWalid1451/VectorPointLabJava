package ui;

import java.util.List;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

/** Small factories so every page builds its controls the same way (styling lives in app.css). */
public final class Ui {
    private Ui() {
    }

    /** A rounded panel with an optional title; add content to the returned box. */
    public static VBox card(String title) {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");
        if (title != null) {
            Label t = new Label(title);
            t.getStyleClass().add("card-title");
            card.getChildren().add(t);
        }
        return card;
    }

    /** Page title + muted subtitle. */
    public static VBox pageHeader(String title, String subtitle) {
        Label t = new Label(title);
        t.getStyleClass().add("page-title");
        VBox box = new VBox(4, t);
        if (subtitle != null && !subtitle.isEmpty()) {
            Label s = new Label(subtitle);
            s.getStyleClass().add("page-subtitle");
            s.setWrapText(true);
            box.getChildren().add(s);
        }
        box.setPadding(new Insets(0, 0, 6, 0));
        return box;
    }

    public static Label muted(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("muted");
        l.setWrapText(true);
        return l;
    }

    public static Button primary(String text, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add("btn-primary");
        b.setOnAction(e -> action.run());
        return b;
    }

    public static Button secondary(String text, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add("btn-secondary");
        b.setOnAction(e -> action.run());
        return b;
    }

    /** One button of a segmented control (see {@link #segmentStyle}). */
    public static ToggleButton segment(String text) {
        ToggleButton b = new ToggleButton(text);
        b.getStyleClass().add("seg");
        return b;
    }

    /** Marks the first / middle / last button so the group looks like one pill. */
    public static void segmentStyle(ToggleButton... buttons) {
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].getStyleClass().removeAll("seg-first", "seg-mid", "seg-last", "seg-only");
            if (buttons.length == 1) {
                buttons[i].getStyleClass().add("seg-only");
            } else if (i == 0) {
                buttons[i].getStyleClass().add("seg-first");
            } else if (i == buttons.length - 1) {
                buttons[i].getStyleClass().add("seg-last");
            } else {
                buttons[i].getStyleClass().add("seg-mid");
            }
        }
    }

    public static Region grow() {
        Region r = new Region();
        HBox.setHgrow(r, javafx.scene.layout.Priority.ALWAYS);
        return r;
    }

    /** A 20x20 vector icon from an SVG path (works on every platform, no icon font needed). */
    public static Node icon(String svgPath) {
        SVGPath p = new SVGPath();
        p.setContent(svgPath);
        p.getStyleClass().add("icon");
        return p;
    }

    /** Caption + read-only combo box. */
    public static final class LabeledCombo extends VBox {
        public final ComboBox<String> combo = new ComboBox<>();
        private final Label caption;

        public LabeledCombo(String captionText, List<String> values) {
            super(6);
            caption = new Label(captionText);
            caption.getStyleClass().add("field-label");
            combo.getItems().addAll(values);
            combo.getSelectionModel().selectFirst();
            combo.setMaxWidth(Double.MAX_VALUE);
            getChildren().addAll(caption, combo);
        }

        public String selected() {
            return combo.getValue();
        }

        public void select(String value) {
            combo.setValue(value);
        }

        /** Enables/disables the combo and dims its caption. */
        public void setActive(boolean enabled) {
            combo.setDisable(!enabled);
            if (enabled) {
                caption.getStyleClass().remove("field-label-off");
            } else if (!caption.getStyleClass().contains("field-label-off")) {
                caption.getStyleClass().add("field-label-off");
            }
        }
    }
}
