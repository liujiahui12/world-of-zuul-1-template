package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WinConditionTest
{
    @Test
    void shouldNotWinWithoutDiploma()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "south"));
        game.goRoom(new Command("go", "north"));

        assertFalse(game.hasWon());
    }

    @Test
    void shouldNotWinWhenOnlyTakingDiploma()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "south"));
        game.goRoom(new Command("go", "east"));
        game.takeItem("diploma");

        assertFalse(game.hasWon());
    }

    @Test
    void shouldWinWhenReturningWithDiploma()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "south"));
        game.goRoom(new Command("go", "east"));
        game.takeItem("diploma");
        game.goRoom(new Command("go", "west"));
        game.goRoom(new Command("go", "north"));

        assertTrue(game.hasWon());
    }
}
