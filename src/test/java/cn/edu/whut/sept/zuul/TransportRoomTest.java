package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TransportRoomTest
{
    @Test
    void shouldMarkRoomAsTransport()
    {
        Room room = new Room("portal");

        assertFalse(room.isTransport());
        room.setTransport(true);
        assertTrue(room.isTransport());
    }

    @Test
    void shouldTeleportAwayFromPortal()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "east"));
        game.goRoom(new Command("go", "south"));

        assertNotEquals(
                "in a mysterious portal room",
                game.getCurrentRoom().getShortDescription());
        assertFalse(game.getCurrentRoom().isTransport());
    }

    @Test
    void shouldBackToRoomBeforePortal()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "east"));
        game.goRoom(new Command("go", "south"));

        game.goBack();

        assertEquals(
                "in a lecture theater",
                game.getCurrentRoom().getShortDescription());
    }
}
