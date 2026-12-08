package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class BackCommandTest
{
    @Test
    void shouldRejectBackAtStart()
    {
        Game game = new Game();

        String output = capture(game::goBack);

        assertEquals(
                "outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
        assertTrue(output.contains("at the beginning"));
    }

    @Test
    void shouldBackOneRoom()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "south"));

        String output = capture(game::goBack);

        assertEquals(
                "outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
        assertTrue(output.contains("outside the main entrance"));
    }

    @Test
    void shouldBackMultipleRooms()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "south"));
        game.goRoom(new Command("go", "east"));

        capture(game::goBack);
        assertEquals(
                "in a computing lab",
                game.getCurrentRoom().getShortDescription());

        capture(game::goBack);
        assertEquals(
                "outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
    }

    @Test
    void shouldNotRecordFailedMove()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "north"));

        String output = capture(game::goBack);

        assertTrue(output.contains("at the beginning"));
        assertEquals(
                "outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
    }

    @Test
    void shouldRecordNewPathAfterBack()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "south"));
        game.goRoom(new Command("go", "east"));
        game.goBack();

        game.goRoom(new Command("go", "north"));

        game.goBack();
        assertEquals(
                "in a computing lab",
                game.getCurrentRoom().getShortDescription());

        game.goBack();
        assertEquals(
                "outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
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
