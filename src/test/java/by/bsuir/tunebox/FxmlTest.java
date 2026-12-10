package by.bsuir.tunebox;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import org.junit.jupiter.api.Test;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class FxmlTest {
    @Test void mainViewLoadsAndHasController() throws Exception {
        var result = new CompletableFuture<Void>();
        Platform.startup(() -> {
            try {
                var loader = new FXMLLoader(TuneBoxApp.class.getResource("main.fxml"));
                Parent root = loader.load();
                assertNotNull(root.lookup("#playlists"));
                assertInstanceOf(MainController.class, loader.getController());
                result.complete(null);
            } catch (Throwable error) { result.completeExceptionally(error); }
        });
        try { result.get(15, TimeUnit.SECONDS); }
        finally { Platform.exit(); }
    }
}
