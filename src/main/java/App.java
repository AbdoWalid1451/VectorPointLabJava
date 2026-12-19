import controllers.PointController;
import controllers.Settings;
import controllers.VectorController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import services.HistoryService;
import ui.MainWindow;

/** JavaFX application: creates the services and controllers and shows the main window. */
public class App extends Application {
    @Override
    public void start(Stage stage) {
        Settings settings = new Settings();
        HistoryService history = new HistoryService();
        MainWindow window = new MainWindow(
                new VectorController(history, settings),
                new PointController(history, settings),
                history, settings);
        stage.initStyle(StageStyle.UNDECORATED);
        Scene scene = new Scene(window, 1340, 860);
        scene.getStylesheets().add(App.class.getResource("/css/app.css").toExternalForm());
        stage.setTitle("3D Vector & Point Calculator");
        stage.setMinWidth(1180);
        stage.setMinHeight(700);
        stage.setScene(scene);
        window.installWindowChrome(stage);
        stage.show();
    }
}
