package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ItemTest
{
    @Test
    void shouldKeepItemProperties()
    {
        Item item = new Item("notebook", "a course notebook", 2);

        assertEquals("notebook", item.getName());
        assertEquals("a course notebook", item.getDescription());
        assertEquals(2, item.getWeight());
    }

    @Test
    void shouldRejectBlankName()
    {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Item(" ", "invalid item", 1));
    }

    @Test
    void shouldRejectNegativeWeight()
    {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Item("cookie", "invalid weight", -1));
    }
}
