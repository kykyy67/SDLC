package by.bsuir.tunebox.infrastructure;

import by.bsuir.tunebox.application.PlaylistRepository;
import by.bsuir.tunebox.application.PlaylistService;
import by.bsuir.tunebox.domain.Playlist;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.List;

public final class JsonPlaylistRepository implements PlaylistRepository {
    public record Snapshot(int schemaVersion, List<Playlist> playlists) {}
    private final Path file;
    private final ObjectMapper mapper = new ObjectMapper();

    public JsonPlaylistRepository(Path file) { this.file = file.toAbsolutePath(); }
    @Override public List<Playlist> load() throws IOException {
        if (Files.notExists(file)) return List.of();
        return read(file);
    }
    private List<Playlist> read(Path source) throws IOException {
        try {
            var snapshot = mapper.readValue(source.toFile(), Snapshot.class);
            if (snapshot == null || snapshot.schemaVersion() != 1 || snapshot.playlists() == null)
                throw new IOException("Неподдерживаемая схема хранилища");
            var result = List.copyOf(snapshot.playlists());
            PlaylistService.validate(result);
            return result;
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IOException("Некорректное хранилище плейлистов", e);
        }
    }
    @Override public void save(List<Playlist> playlists) throws IOException {
        PlaylistService.validate(playlists);
        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), ".playlists-", ".tmp");
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(temp.toFile(), new Snapshot(1, playlists));
            read(temp);
            try (var channel = FileChannel.open(temp, StandardOpenOption.WRITE)) { channel.force(true); }
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temp); }
    }
}
