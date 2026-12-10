package by.bsuir.tunebox.domain;

import java.util.Objects;
import java.util.UUID;

public record Playlist(UUID id, String name) {
    public Playlist {
        Objects.requireNonNull(id, "ID обязателен");
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Введите имя плейлиста");
        name = name.trim();
    }
    @Override public String toString() { return name; }
}
