package by.bsuir.tunebox.application;

import by.bsuir.tunebox.domain.Playlist;
import java.io.IOException;
import java.util.List;

public interface PlaylistRepository {
    List<Playlist> load() throws IOException;
    void save(List<Playlist> playlists) throws IOException;
}
