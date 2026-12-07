package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class InventoryCommandTest
{
    @Test
    void shouldTakeItemFromRoom()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "south"));

        game.takeItem("cookie");

        assertNotNull(game.getPlayer().getItem("cookie"));
        assertNull(game.getCurrentRoom().getItem("cookie"));
    }

    @Test
    void shouldRejectItemOverCapacity()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "south"));
        game.goRoom(new Command("go", "east"));

        game.takeItem("printer");

        assertNull(game.getPlayer().getItem("printer"));
        assertNotNull(game.getCurrentRoom().getItem("printer"));
    }

    @Test
    void shouldDropItem()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "south"));
        game.takeItem("cookie");

        game.dropItem("cookie");

        assertNull(game.getPlayer().getItem("cookie"));
        assertNotNull(game.getCurrentRoom().getItem("cookie"));
    }

    @Test
    void shouldDropAllItems()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "south"));
        game.takeItem("cookie");
        game.goRoom(new Command("go", "east"));
        game.takeItem("notebook");

        game.dropItem("all");

        assertTrue(game.getPlayer().getInventory().isEmpty());
        assertNotNull(game.getCurrentRoom().getItem("cookie"));
        assertNotNull(game.getCurrentRoom().getItem("notebook"));
    }

    @Test
    void shouldEatCookieAndIncreaseCapacity()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "south"));
        game.takeItem("cookie");

        game.eatCookie("cookie");

        assertEquals(15, game.getPlayer().getMaxWeight());
        assertNull(game.getPlayer().getItem("cookie"));
    }

    @Test
    void shouldShowRoomAndInventoryItems()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "south"));

        String output = capture(game::showItems);

        assertTrue(output.contains("cookie"));
        assertTrue(output.contains("Items in this room:"));
        assertTrue(output.contains("Your items:"));
        assertTrue(output.contains("Total carried weight: 0 / 10 kg"));
    }

    private String capture(Runnable action)
    {
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            action.run();
        }
        finally {
            System.setOut(original);
        }

        return output.toString(StandardCharsets.UTF_8);
    }
}
