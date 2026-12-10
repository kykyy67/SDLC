package by.bsuir.tunebox;

import by.bsuir.tunebox.application.*;
import by.bsuir.tunebox.domain.Playlist;
import by.bsuir.tunebox.infrastructure.JsonPlaylistRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class PlaylistServiceTest {
    @TempDir Path temp;
    private PlaylistService open() throws IOException {
        return new PlaylistService(new JsonPlaylistRepository(temp.resolve("playlists.json")));
    }
    @Test void createRenameDeleteSurviveReload() throws IOException {
        var service = open();
        var first = service.create("  Рок  ");
        service.create("Джаз");
        assertEquals("Рок", open().list().get(0).name());
        service.rename(first.id(), "Любимое");
        assertEquals(new Playlist(first.id(), "Любимое"), open().list().get(0));
        service.delete(first.id());
        assertEquals(List.of("Джаз"), open().list().stream().map(Playlist::name).toList());
    }
    @Test void rejectsBlankDuplicateAndMissingIds() throws IOException {
        var service = open();
        var rock = service.create("Rock");
        var jazz = service.create("Jazz");
        assertThrows(IllegalArgumentException.class, () -> service.create("  "));
        assertThrows(IllegalArgumentException.class, () -> service.create(" rock "));
        assertThrows(IllegalArgumentException.class, () -> service.rename(jazz.id(), "ROCK"));
        assertThrows(IllegalArgumentException.class, () -> service.delete(UUID.randomUUID()));
        service.rename(rock.id(), "ROCK");
        assertEquals(2, open().list().size());
        assertThrows(UnsupportedOperationException.class, () -> service.list().clear());
    }
    @Test void failedSaveDoesNotPublishAnyMutation() throws IOException {
        var original = new Playlist(UUID.randomUUID(), "Рок");
        var service = new PlaylistService(new PlaylistRepository() {
            public List<Playlist> load() { return List.of(original); }
            public void save(List<Playlist> values) throws IOException { throw new IOException("disk failure"); }
        });
        assertThrows(IOException.class, () -> service.create("Джаз"));
        assertThrows(IOException.class, () -> service.rename(original.id(), "Новое"));
        assertThrows(IOException.class, () -> service.delete(original.id()));
        assertEquals(List.of(original), service.list());
    }
    @Test void invalidStoreIsNotOverwritten() throws IOException {
        Path file = temp.resolve("playlists.json");
        for (String invalid : List.of("broken", "null", "{\"schemaVersion\":2,\"playlists\":[]}",
                "{\"schemaVersion\":1,\"playlists\":[null]}")) {
            Files.writeString(file, invalid);
            assertThrows(IOException.class, this::open);
            assertEquals(invalid, Files.readString(file));
        }
    }
    @Test void failedAtomicReplacementCleansTemporaryFile() throws IOException {
        Path destination = temp.resolve("directory");
        Files.createDirectory(destination);
        Files.writeString(destination.resolve("keep.txt"), "keep");
        var repository = new JsonPlaylistRepository(destination);
        assertThrows(IOException.class, () -> repository.save(List.of(new Playlist(UUID.randomUUID(), "Rock"))));
        assertEquals("keep", Files.readString(destination.resolve("keep.txt")));
        try (var files = Files.list(temp)) { assertEquals(1, files.count()); }
    }
}
