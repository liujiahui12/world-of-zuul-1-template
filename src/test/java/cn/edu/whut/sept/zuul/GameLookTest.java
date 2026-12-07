package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class GameLookTest
{
    @Test
    void shouldDescribeEmptyCurrentRoom()
    {
        Game game = new Game();

        String output = capture(game::look);

        assertTrue(output.contains("Items in this room:"));
        assertTrue(output.contains("There are no items here."));
        assertTrue(output.contains("Total weight: 0 kg"));
    }

    @Test
    void shouldDescribeItemsInCurrentRoom()
    {
        Game game = new Game();
        game.getCurrentRoom().addItem(
                new Item("cookie", "a magic cookie", 1));

        String output = capture(game::look);

        assertTrue(output.contains("cookie"));
        assertTrue(output.contains("a magic cookie"));
        assertTrue(output.contains("Total weight: 1 kg"));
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
