package ru.astronika.website;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class ReleaseCatalogTest {
    @TempDir Path temp;
    static final String REPO="https://github.com/PaCcBeTu3aKaT/Irkut";
    @Test void missingSnapshotIsOfflineNotEmpty() throws Exception {
        assertEquals("offline",ReleaseCatalog.load(null).find("irkut",REPO).state());
    }
    @Test void distinguishesEmptyAndUnavailable() throws Exception {
        var file=Files.writeString(temp.resolve("catalog.properties"),"irkut.state=empty\norbita.state=unavailable\n");
        var catalog=ReleaseCatalog.load(file);
        assertEquals("empty",catalog.find("irkut",REPO).state());assertEquals("unavailable",catalog.find("orbita",REPO).state());
    }
    @Test void filtersUntrustedAssetUrls() throws Exception {
        var file=Files.writeString(temp.resolve("catalog.properties"),"""
            irkut.state=published
            irkut.version=v1
            irkut.url=https://github.com/PaCcBeTu3aKaT/Irkut/releases/tag/v1
            irkut.assets=2
            irkut.asset.0.name=install.zip
            irkut.asset.0.url=https://github.com/PaCcBeTu3aKaT/Irkut/releases/download/v1/install.zip
            irkut.asset.1.name=bad.zip
            irkut.asset.1.url=https://example.com/bad.zip
            """);
        var release=ReleaseCatalog.load(file).find("irkut",REPO).release();
        assertEquals("v1",release.version());assertEquals(1,release.assets().size());assertEquals("install.zip",release.assets().getFirst().name());
    }
    @Test void rejectsUntrustedReleaseUrl() throws Exception {
        var file=Files.writeString(temp.resolve("catalog.properties"),"irkut.state=published\nirkut.version=v1\nirkut.url=https://evil.example/\n");
        assertEquals("unavailable",ReleaseCatalog.load(file).find("irkut",REPO).state());
    }
}
