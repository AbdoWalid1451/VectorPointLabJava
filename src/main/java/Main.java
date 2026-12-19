/**
 * 3D Vector & Point Calculator - entry point.
 *
 * A separate launcher class (one that does not extend Application) lets the program start
 * from a plain classpath as well as from Maven / an IDE.
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        javafx.application.Application.launch(App.class, args);
    }
}
