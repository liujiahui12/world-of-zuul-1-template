package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class RoomTest {

    @Test
    void shouldKeepRoomDescription() {
        Room room = new Room("in a test room");

        assertEquals("in a test room", room.getShortDescription());
    }

    @Test
    void shouldReturnConnectedRoomForKnownExit() {
        Room outside = new Room("outside");
        Room lab = new Room("lab");

        outside.setExit("south", lab);

        assertSame(lab, outside.getExit("south"));
    }

    @Test
    void shouldReturnNullForUnknownExit() {
        Room room = new Room("room");

        assertNull(room.getExit("north"));
    }
}
