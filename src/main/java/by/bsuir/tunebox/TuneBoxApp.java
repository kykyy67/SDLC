package by.bsuir.tunebox;

import by.bsuir.tunebox.application.PlaylistService;
import by.bsuir.tunebox.infrastructure.JsonPlaylistRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.nio.file.Path;

public final class TuneBoxApp extends Application {
    @Override public void start(Stage stage) throws Exception {
        var loader = new FXMLLoader(getClass().getResource("main.fxml"));
        stage.setScene(new Scene(loader.load(), 700, 460));
        stage.setTitle("TuneBox — плейлисты");
        stage.show();
        MainController controller = loader.getController();
        controller.load(() -> new PlaylistService(new JsonPlaylistRepository(Path.of(
                System.getProperty("user.home"), ".tunebox", "playlists-prototype.json"))));
    }
    public static void main(String[] args) { launch(args); }
}
