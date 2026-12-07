package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RoomItemTest
{
    @Test
    void newRoomShouldHaveNoItems()
    {
        Room room = new Room("lab");

        assertTrue(room.getItems().isEmpty());
        assertEquals(0, room.getTotalItemWeight());
    }

    @Test
    void shouldAddAndFindItem()
    {
        Room room = new Room("lab");
        Item cookie = new Item("cookie", "a magic cookie", 1);

        room.addItem(cookie);

        assertSame(cookie, room.getItem("cookie"));
        assertEquals(1, room.getItems().size());
    }

    @Test
    void shouldRejectDuplicateItemName()
    {
        Room room = new Room("lab");

        room.addItem(new Item("cookie", "a magic cookie", 1));

        assertThrows(
                IllegalArgumentException.class,
                () -> room.addItem(new Item("cookie", "another cookie", 1)));
    }

    @Test
    void shouldRemoveItem()
    {
        Room room = new Room("office");
        room.addItem(new Item("notebook", "a course notebook", 2));

        Item removed = room.removeItem("notebook");

        assertEquals("notebook", removed.getName());
        assertNull(room.getItem("notebook"));
        assertTrue(room.getItems().isEmpty());
    }

    @Test
    void shouldCalculateTotalWeight()
    {
        Room room = new Room("lab");

        room.addItem(new Item("cookie", "a magic cookie", 1));
        room.addItem(new Item("notebook", "a course notebook", 2));

        assertEquals(3, room.getTotalItemWeight());
    }
}
