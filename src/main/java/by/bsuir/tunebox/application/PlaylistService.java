package by.bsuir.tunebox.application;

import by.bsuir.tunebox.domain.Playlist;
import java.io.IOException;
import java.util.*;

public final class PlaylistService {
    private final PlaylistRepository repository;
    private List<Playlist> playlists;

    public PlaylistService(PlaylistRepository repository) throws IOException {
        this.repository = repository;
        playlists = List.copyOf(repository.load());
        validate(playlists);
    }
    public synchronized List<Playlist> list() { return playlists; }
    public synchronized Playlist create(String name) throws IOException {
        var playlist = new Playlist(UUID.randomUUID(), name);
        var next = new ArrayList<>(playlists);
        next.add(playlist);
        commit(next);
        return playlist;
    }
    public synchronized void rename(UUID id, String name) throws IOException {
        int index = indexOf(id);
        var next = new ArrayList<>(playlists);
        next.set(index, new Playlist(id, name));
        commit(next);
    }
    public synchronized void delete(UUID id) throws IOException {
        int index = indexOf(id);
        var next = new ArrayList<>(playlists);
        next.remove(index);
        commit(next);
    }
    private int indexOf(UUID id) {
        for (int i = 0; i < playlists.size(); i++) if (playlists.get(i).id().equals(id)) return i;
        throw new IllegalArgumentException("Плейлист не найден");
    }
    private void commit(List<Playlist> next) throws IOException {
        validate(next);
        var snapshot = List.copyOf(next);
        repository.save(snapshot);
        playlists = snapshot;
    }
    public static void validate(List<Playlist> values) {
        var ids = new HashSet<UUID>();
        var names = new HashSet<String>();
        for (var p : values) {
            if (!ids.add(p.id())) throw new IllegalArgumentException("Повторный ID плейлиста");
            if (!names.add(p.name().toLowerCase(Locale.ROOT))) throw new IllegalArgumentException("Плейлист с таким именем уже существует");
        }
    }
}
