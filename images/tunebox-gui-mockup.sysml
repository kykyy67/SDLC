package TuneBoxPrototype {
    private import TuneBoxUI::*;

    // Прототип как конкретизация структуры окна из tunebox-sysml-ui.sysml.
    // Оба файла необходимо загрузить в один проект SysML v2.
    part mainWindow : MainWindow {
        attribute redefines title = "TuneBox — Избранное";
        attribute redefines theme = "dark";
        part redefines sidebar {
            part redefines playlists {
                attribute redefines selectedPlaylistName = "Избранное";
            }
            part redefines createPlaylist {
                attribute redefines caption = "Новый плейлист";
            }
            part redefines renamePlaylist {
                attribute redefines caption = "Переименовать";
            }
            part redefines deletePlaylist {
                attribute redefines caption = "Удалить плейлист";
            }
        }
        part redefines content {
            part redefines search {
                attribute redefines placeholder = "Поиск по названию или исполнителю";
            }
            part redefines genre {
                attribute redefines selectedGenre = "Все жанры";
            }
            part redefines tracks {
                attribute redefines columns = ("Название", "Исполнитель", "Альбом", "Жанр", "Длительность");
            }
        }
        part redefines controls {
            part redefines addTrack {
                attribute redefines caption = "Добавить трек";
            }
            part redefines editTrack {
                attribute redefines caption = "Изменить";
            }
            part redefines removeTrack {
                attribute redefines caption = "Убрать из плейлиста";
            }
            part redefines exportPlaylist {
                attribute redefines caption = "Экспорт плейлиста";
            }
        }
    }
}
