package TuneBoxUI {
    private import ScalarValues::*;

    // Структурная модель интерфейса. Воспроизведение аудио исключено.
    part def Button {
        attribute caption : String;
    }
    part def TextInput {
        attribute placeholder : String;
    }
    part def GenreFilter {
        attribute selectedGenre : String;
    }
    part def PlaylistList {
        attribute selectedPlaylistName : String;
    }
    part def TrackTable {
        attribute columns : String[5];
    }
    part def PlaylistSidebarPanel {
        part playlists : PlaylistList;
        part createPlaylist : Button;
        part renamePlaylist : Button;
        part deletePlaylist : Button;
    }
    part def TrackTableGrid {
        part search : TextInput;
        part genre : GenreFilter;
        part tracks : TrackTable;
    }
    part def TrackControlPanel {
        part addTrack : Button;
        part editTrack : Button;
        part removeTrack : Button;
        part exportPlaylist : Button;
    }
    part def MainWindow {
        attribute title : String;
        attribute theme : String;
        part sidebar : PlaylistSidebarPanel;
        part content : TrackTableGrid;
        part controls : TrackControlPanel;
    }
    part tuneBoxWindow : MainWindow;
}
