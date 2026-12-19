package ui;

import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

/** Lets the user resize an undecorated stage by dragging its edges and corners. */
final class WindowResizer {
    private static final double BORDER = 6;

    private final Stage stage;
    private final TitleBar titleBar;
    private double startX;
    private double startY;
    private double startW;
    private double startH;
    private double startStageX;
    private double startStageY;
    private int edge; // bit 1 = left, 2 = right, 4 = top, 8 = bottom

    private WindowResizer(Stage stage, TitleBar titleBar) {
        this.stage = stage;
        this.titleBar = titleBar;
    }

    static void install(Scene scene, Stage stage, TitleBar titleBar) {
        WindowResizer r = new WindowResizer(stage, titleBar);
        scene.addEventFilter(MouseEvent.MOUSE_MOVED, r::moved);
        scene.addEventFilter(MouseEvent.MOUSE_PRESSED, r::pressed);
        scene.addEventFilter(MouseEvent.MOUSE_DRAGGED, r::dragged);
        scene.addEventFilter(MouseEvent.MOUSE_RELEASED, e -> r.edge = 0);
    }

    private int edgeAt(MouseEvent e) {
        if (titleBar.isMaximized()) {
            return 0;
        }
        int bits = 0;
        if (e.getSceneX() < BORDER) {
            bits |= 1;
        } else if (e.getSceneX() > stage.getScene().getWidth() - BORDER) {
            bits |= 2;
        }
        if (e.getSceneY() < BORDER) {
            bits |= 4;
        } else if (e.getSceneY() > stage.getScene().getHeight() - BORDER) {
            bits |= 8;
        }
        return bits;
    }

    private void moved(MouseEvent e) {
        Cursor c;
        switch (edgeAt(e)) {
            case 1:
            case 2:
                c = Cursor.H_RESIZE;
                break;
            case 4:
            case 8:
                c = Cursor.V_RESIZE;
                break;
            case 5:
            case 10:
                c = Cursor.NW_RESIZE;
                break;
            case 6:
            case 9:
                c = Cursor.NE_RESIZE;
                break;
            default:
                c = Cursor.DEFAULT;
        }
        stage.getScene().setCursor(c);
    }

    private void pressed(MouseEvent e) {
        edge = edgeAt(e);
        if (edge != 0) {
            startX = e.getScreenX();
            startY = e.getScreenY();
            startW = stage.getWidth();
            startH = stage.getHeight();
            startStageX = stage.getX();
            startStageY = stage.getY();
            e.consume();
        }
    }

    private void dragged(MouseEvent e) {
        if (edge == 0) {
            return;
        }
        double dx = e.getScreenX() - startX;
        double dy = e.getScreenY() - startY;
        double minW = Math.max(stage.getMinWidth(), 300);
        double minH = Math.max(stage.getMinHeight(), 300);
        if ((edge & 2) != 0) {
            stage.setWidth(Math.max(minW, startW + dx));
        }
        if ((edge & 8) != 0) {
            stage.setHeight(Math.max(minH, startH + dy));
        }
        if ((edge & 1) != 0) {
            double w = Math.max(minW, startW - dx);
            stage.setX(startStageX + (startW - w));
            stage.setWidth(w);
        }
        if ((edge & 4) != 0) {
            double h = Math.max(minH, startH - dy);
            stage.setY(startStageY + (startH - h));
            stage.setHeight(h);
        }
        e.consume();
    }
}
