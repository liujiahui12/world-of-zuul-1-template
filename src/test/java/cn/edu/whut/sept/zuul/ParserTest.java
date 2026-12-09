package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class ParserTest
{
    @Test
    void shouldParseCommandWithSecondWord()
    {
        Command command = parse("go east\n");

        assertEquals("go", command.getCommandWord());
        assertEquals("east", command.getSecondWord());
        assertFalse(command.isUnknown());
    }

    @Test
    void shouldParseCommandWithoutSecondWord()
    {
        Command command = parse("help\n");

        assertEquals("help", command.getCommandWord());
        assertFalse(command.hasSecondWord());
    }

    @Test
    void shouldMarkUnknownCommand()
    {
        Command command = parse("dance\n");

        assertTrue(command.isUnknown());
        assertNull(command.getCommandWord());
    }

    @Test
    void shouldIgnoreWordsAfterSecond()
    {
        Command command = parse("go east extra\n");

        assertEquals("go", command.getCommandWord());
        assertEquals("east", command.getSecondWord());
    }

    @Test
    void shouldTreatBlankInputAsUnknown()
    {
        Command command = parse("\n");

        assertTrue(command.isUnknown());
    }

    private Command parse(String input)
    {
        InputStream original = System.in;

        try {
            System.setIn(new ByteArrayInputStream(
                    input.getBytes(StandardCharsets.UTF_8)));
            Parser parser = new Parser(new CommandRegistry());
            return parser.getCommand();
        }
        finally {
            System.setIn(original);
        }
    }
}
