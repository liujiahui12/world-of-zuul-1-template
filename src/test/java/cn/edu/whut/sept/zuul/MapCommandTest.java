package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class MapCommandTest
{
    @Test
    void shouldShowAllRoomsAndCurrentRoom()
    {
        Game game = new Game();

        String output = capture(game::showMap);

        assertTrue(output.contains("Map:"));
        assertTrue(output.contains("* outside the main entrance"));
        assertTrue(output.contains("in a lecture theater"));
        assertTrue(output.contains("in a mysterious portal room [transport]"));
    }

    @Test
    void shouldShowExitDirections()
    {
        Game game = new Game();

        String output = capture(game::showMap);

        assertTrue(output.contains("east -> in a lecture theater"));
        assertTrue(output.contains("south -> in a computing lab"));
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
