package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PlayerTest
{
    @Test
    void shouldKeepBasicState()
    {
        Room room = new Room("lab");
        Player player = new Player("Alice", room, 10);

        assertEquals("Alice", player.getName());
        assertSame(room, player.getCurrentRoom());
        assertEquals(10, player.getMaxWeight());
        assertEquals(0, player.getTotalWeight());
        assertTrue(player.getInventory().isEmpty());
    }

    @Test
    void shouldAddAndRemoveItem()
    {
        Player player = new Player("Alice", new Room("lab"), 10);
        Item cookie = new Item("cookie", "a magic cookie", 1);

        player.addItem(cookie);

        assertSame(cookie, player.getItem("cookie"));
        assertEquals(1, player.getTotalWeight());
        assertSame(cookie, player.removeItem("cookie"));
        assertNull(player.getItem("cookie"));
        assertEquals(0, player.getTotalWeight());
    }

    @Test
    void shouldRejectOverweightItem()
    {
        Player player = new Player("Bob", new Room("lab"), 3);
        Item printer = new Item("printer", "a heavy printer", 4);

        assertFalse(player.canCarry(printer));
        assertThrows(IllegalArgumentException.class, () -> player.addItem(printer));
        assertEquals(0, player.getTotalWeight());
    }

    @Test
    void shouldAllowWeightExactlyAtCapacity()
    {
        Player player = new Player("Bob", new Room("lab"), 3);

        player.addItem(new Item("cookie", "a magic cookie", 1));
        player.addItem(new Item("notebook", "a course notebook", 2));

        assertTrue(player.canCarry(new Item("zero", "zero weight", 0)));
        assertEquals(3, player.getTotalWeight());
    }

    @Test
    void shouldRejectDuplicateItemName()
    {
        Player player = new Player("Alice", new Room("lab"), 10);
        player.addItem(new Item("cookie", "a magic cookie", 1));

        assertThrows(
                IllegalArgumentException.class,
                () -> player.addItem(new Item("cookie", "another cookie", 1)));
    }

    @Test
    void shouldIncreaseMaxWeight()
    {
        Player player = new Player("Alice", new Room("lab"), 10);

        player.increaseMaxWeight(5);

        assertEquals(15, player.getMaxWeight());
    }
}
