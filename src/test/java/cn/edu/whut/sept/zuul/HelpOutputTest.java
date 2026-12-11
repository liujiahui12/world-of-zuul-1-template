package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class HelpOutputTest
{
    @Test
    void shouldPrintAllCommands()
    {
        Game game = new Game();
        String output = capture(game::printHelp);

        assertTrue(output.contains("go"));
        assertTrue(output.contains("look"));
        assertTrue(output.contains("map"));
        assertTrue(output.contains("back"));
        assertTrue(output.contains("take"));
        assertTrue(output.contains("drop"));
        assertTrue(output.contains("items"));
        assertTrue(output.contains("eat"));
        assertTrue(output.contains("quit"));
        assertTrue(output.contains("help"));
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
