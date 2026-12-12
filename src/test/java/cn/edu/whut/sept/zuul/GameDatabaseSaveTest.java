package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import cn.edu.whut.sept.zuul.persistence.GameDatabase;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameDatabaseSaveTest
{
    @TempDir
    Path tempDirectory;

    @Test
    void shouldSaveAndLoadGame() throws Exception
    {
        try (GameDatabase database = new GameDatabase(
                tempDirectory.resolve("save-test.db").toString())) {
            database.loginOrCreate("alice");

            Game game = new Game();
            game.goRoom(new Command("go", "south"));
            game.takeItem("cookie");

            database.saveGame("alice", game.createSave());

            GameSave loaded = database.loadGame("alice");
            assertNotNull(loaded);

            Game restored = new Game();
            restored.restore(loaded);

            assertEquals("in a computing lab",
                    restored.getCurrentRoom().getShortDescription());
            assertNotNull(restored.getPlayer().getItem("cookie"));
        }
    }
}
