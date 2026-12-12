package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class GameSaveTest
{
    @Test
    void shouldRestorePlayerRoomAndInventory()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "south"));
        game.takeItem("cookie");

        GameSave save = game.createSave();

        game.goRoom(new Command("go", "north"));
        game.restore(save);

        assertEquals("in a computing lab",
                game.getCurrentRoom().getShortDescription());
        assertNotNull(game.getPlayer().getItem("cookie"));
        assertNull(game.getCurrentRoom().getItem("cookie"));
    }

    @Test
    void shouldRestoreRoomItemsAndHistory()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "south"));
        game.goRoom(new Command("go", "east"));
        game.takeItem("notebook");

        GameSave save = game.createSave();

        game.goRoom(new Command("go", "west"));
        game.restore(save);

        assertEquals("in the computing admin office",
                game.getCurrentRoom().getShortDescription());
        assertNotNull(game.getPlayer().getItem("notebook"));
        assertNotNull(game.getCurrentRoom().getItem("printer"));
        assertNotNull(game.getCurrentRoom().getItem("diploma"));

        game.goBack();
        assertEquals("in a computing lab",
                game.getCurrentRoom().getShortDescription());
    }
}
