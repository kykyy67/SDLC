package TuneBoxArchitecture {
    // SysML v2 structural model for SDD V-01.
    // Containment denotes composition; dependencies below denote usage,
    // not runtime data flows. Algorithms and contracts are specified in SDD.

    part def PlaylistSidebarPanel;
    part def TrackTableGrid;
    part def TrackControlPanel;
    part def ScanDialog;

    part def MainWindow {
        part sidebar : PlaylistSidebarPanel;
        part table : TrackTableGrid;
        part controls : TrackControlPanel;
        part scan : ScanDialog;
    }

    part def PlaylistService;
    part def TrackService;
    part def SearchService;
    part def ExportService;
    part def ImportService;
    part def DeduplicationService;
    part def CollectionModel;
    part def CollectionRepository;
    part def AudioTagReader;
    part def JsonCollectionRepository :> CollectionRepository;
    part def LibraryAudioTagReader :> AudioTagReader;
    part def AtomicFileWriter;
    part def LocalFileSystem;

    part def TuneBox {
        part ui : MainWindow;
        part playlists : PlaylistService;
        part tracks : TrackService;
        part search : SearchService;
        part exportService : ExportService;
        part importService : ImportService;
        part deduplication : DeduplicationService;
        part collection : CollectionModel;
        part repository : JsonCollectionRepository;
        part tagReader : LibraryAudioTagReader;
        part writer : AtomicFileWriter;
    }

    dependency from MainWindow to PlaylistService;
    dependency from MainWindow to TrackService;
    dependency from MainWindow to SearchService;
    dependency from MainWindow to ExportService;
    dependency from MainWindow to ImportService;
    dependency from PlaylistService to CollectionRepository;
    dependency from TrackService to CollectionRepository;
    dependency from SearchService to CollectionModel;
    dependency from ExportService to CollectionModel;
    dependency from ExportService to AtomicFileWriter;
    dependency from ImportService to AudioTagReader;
    dependency from ImportService to DeduplicationService;
    dependency from ImportService to CollectionRepository;
    dependency from DeduplicationService to CollectionModel;
    dependency from JsonCollectionRepository to AtomicFileWriter;
    dependency from AtomicFileWriter to LocalFileSystem;
    dependency from LibraryAudioTagReader to LocalFileSystem;
}
