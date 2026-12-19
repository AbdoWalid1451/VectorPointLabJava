package ui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Project information and the mathematical conventions. */
public class AboutView extends BorderPane {
    private static final String[] CONVENTIONS = {
        "Angles are entered and displayed in degrees; radians are used internally.",
        "Cylindrical φ is measured from the +X axis in the XY plane, φ = atan2(y, x).",
        "Spherical θ is measured from the +Z axis (0°–180°); spherical φ from the +X axis.",
        "Point addition/subtraction is component-wise in Cartesian space.",
        "Cylindrical/spherical vector components are taken along the local unit vectors at the vector's own point; the result is expressed at the evaluation point E.",
        "On the Z axis and at the poles, φ = 0° is used. At the origin the spherical basis is undefined (error).",
        "3D view: X and Y are horizontal, Z points up; each vector is drawn from its own point (or from the origin).",
    };

    public AboutView() {
        getStyleClass().add("page");
        VBox page = new VBox(16);
        page.setPadding(new Insets(28, 32, 28, 32));
        page.getChildren().add(Ui.pageHeader("About", "University project – 3D Vector & Point Calculator"));

        VBox project = Ui.card("Project information");
        String[][] info = {
            {"Project", "3D Vector & Point Calculator"},
            {"Course", "ُField"},
            {"University", "zagzig university"},
            {"Supervisor", "Dr.Mohamed Tayseer"},
            {"Architecture", "MVC – models / services / controllers / ui"},
            {"Technology", "Java 17, JavaFX (controls + 3D, CSS styling)"},
        };
        for (String[] line : info) {
            project.getChildren().add(line(line[0], line[1]));
        }

        VBox team = Ui.card("Team members");
        team.getChildren().addAll(line("Member 1", "Abdulrahman Walid"), line("Member 2", "Fady Ashraf"),
                line("Member 3", "Pola Samir"));

        VBox conventions = Ui.card("Mathematical conventions");
        for (String text : CONVENTIONS) {
            Label l = new Label("•  " + text);
            l.setWrapText(true);
            l.getStyleClass().add("body-text");
            conventions.getChildren().add(l);
        }
        page.getChildren().addAll(project, team, conventions);

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("flat-scroll");
        setCenter(scroll);
    }

    private static HBox line(String caption, String value) {
        Label c = new Label(caption);
        c.getStyleClass().add("row-label");
        c.setMinWidth(130);
        Label v = new Label(value);
        v.getStyleClass().add("body-text");
        return new HBox(10, c, v);
    }
}
