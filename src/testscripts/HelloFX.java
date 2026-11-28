import javafx.application.Application; // The Base class every JavaFX program extends
import javafx.scene.Scene; // The content inside a window
import javafx.scene.control.Label; // A piece of text on screen
import javafx.scene.layout.StackPane; // A layout that centres its child
import javafx.stage.Stage; // The window itself

public class HelloFX extends Application {

    // JavaFX calls start() once the toolkit is ready, passing in the main window
    @Override
    public void start (Stage stage) {
        String javaVersion = System.getProperty("java.version");
        String fxVersion = System.getProperty("javafx.version");

        Label label = new Label("JavaFX " + fxVersion + " running on Java " + javaVersion);
        Scene scene = new Scene(new StackPane(label), 400, 150); // width, height in pixels

        stage.setTitle("NRTS - JavaFX test");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args); // Starts JavFX, which then calls start()
    }
}
