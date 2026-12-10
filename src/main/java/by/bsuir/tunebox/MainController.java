package by.bsuir.tunebox;

import by.bsuir.tunebox.application.PlaylistService;
import by.bsuir.tunebox.domain.Playlist;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.util.concurrent.Callable;

public final class MainController {
    @FXML private VBox actions;
    @FXML private ListView<Playlist> playlists;
    @FXML private Label status;
    @FXML private Button renameButton;
    @FXML private Button deleteButton;
    private PlaylistService service;

    @FXML private void initialize() {
        renameButton.disableProperty().bind(playlists.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.disableProperty().bind(playlists.getSelectionModel().selectedItemProperty().isNull());
        playlists.setPlaceholder(new Label("Создайте первый плейлист"));
    }
    public void load(Callable<PlaylistService> factory) {
        run(() -> { service = factory.call(); return null; });
    }
    @FXML private void create() { edit(false); }
    @FXML private void rename() { edit(true); }
    private void edit(boolean rename) {
        Playlist selected = playlists.getSelectionModel().getSelectedItem();
        if (rename && selected == null) return;
        var dialog = new TextInputDialog(rename ? selected.name() : "");
        dialog.setTitle(rename ? "Переименовать плейлист" : "Создать плейлист");
        dialog.setHeaderText("Имя должно быть непустым и уникальным");
        dialog.setContentText("Название:");
        // Validate before closing so invalid input can be corrected in place.
        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String name = dialog.getEditor().getText().trim();
            boolean duplicate = service.list().stream().anyMatch(p ->
                (!rename || !p.id().equals(selected.id())) &&
                p.name().toLowerCase(java.util.Locale.ROOT).equals(name.toLowerCase(java.util.Locale.ROOT)));
            if (name.isEmpty() || duplicate) {
                dialog.setHeaderText(name.isEmpty() ? "Введите название" : "Такое название уже существует");
                event.consume();
            }
        });
        dialog.showAndWait().ifPresent(name -> run(() -> {
            if (rename) service.rename(selected.id(), name); else service.create(name);
            return null;
        }));
    }
    @FXML private void delete() {
        Playlist selected = playlists.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        var confirm = new Alert(Alert.AlertType.CONFIRMATION, "Удалить плейлист «" + selected.name() + "»?", ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText("Подтверждение удаления");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK)
            run(() -> { service.delete(selected.id()); return null; });
    }
    private void run(Callable<Void> operation) {
        actions.setDisable(true);
        status.setText("Выполняется…");
        var task = new Task<Void>() { @Override protected Void call() throws Exception { return operation.call(); } };
        task.setOnSucceeded(event -> {
            playlists.getItems().setAll(service.list());
            actions.setDisable(false);
            status.setText("Плейлистов: " + service.list().size());
        });
        task.setOnFailed(event -> {
            actions.setDisable(service == null);
            status.setText("Операция не выполнена");
            new Alert(Alert.AlertType.ERROR, task.getException().getMessage(), ButtonType.OK).showAndWait();
        });
        var worker = new Thread(task, "tunebox-storage");
        // Finish a pending save even if the window closes.
        worker.setDaemon(false);
        worker.start();
    }
}
