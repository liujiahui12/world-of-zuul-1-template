package cn.edu.whut.sept.zuul.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameDatabaseTest
{
    @TempDir
    Path tempDirectory;

    private GameDatabase openDatabase() throws Exception
    {
        return new GameDatabase(
                tempDirectory.resolve("zuul-test.db").toString());
    }

    @Test
    void shouldCreateAndReusePlayer() throws Exception
    {
        try (GameDatabase database = openDatabase()) {
            database.loginOrCreate("alice");
            database.loginOrCreate("alice");

            assertTrue(database.playerExists("alice"));
            assertFalse(database.playerExists("bob"));
        }
    }

    @Test
    void shouldSaveAndOverwriteSetting() throws Exception
    {
        try (GameDatabase database = openDatabase()) {
            database.loginOrCreate("alice");
            database.saveSetting("alice", "window_size", "1000x580");
            database.saveSetting("alice", "window_size", "1200x700");

            assertEquals("1200x700",
                    database.loadSetting("alice", "window_size"));
            assertEquals(null,
                    database.loadSetting("alice", "missing"));
        }
    }

    @Test
    void shouldRejectBlankUsername() throws Exception
    {
        try (GameDatabase database = openDatabase()) {
            assertThrows(IllegalArgumentException.class,
                    () -> database.loginOrCreate("  "));
        }
    }
}
