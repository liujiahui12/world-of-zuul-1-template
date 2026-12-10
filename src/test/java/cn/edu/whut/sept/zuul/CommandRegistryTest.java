package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

class CommandRegistryTest
{
    @Test
    void shouldRegisterBuiltInCommandsInHelpOrder()
    {
        CommandRegistry registry = new CommandRegistry();

        assertEquals(
                List.of("go", "look", "map", "back", "take", "drop",
                        "items", "eat", "quit", "help"),
                List.copyOf(registry.getCommandWords()));
    }

    @Test
    void shouldReturnNullForUnknownCommand()
    {
        CommandRegistry registry = new CommandRegistry();

        assertFalse(registry.isCommand("dance"));
        assertNull(registry.getHandler("dance"));
    }

    @Test
    void shouldAllowRegisteringNewCommand()
    {
        CommandRegistry registry = new CommandRegistry();
        AtomicBoolean executed = new AtomicBoolean(false);

        registry.register("dance", (game, command) -> {
            executed.set(true);
            return false;
        });

        CommandHandler handler = registry.getHandler("dance");

        assertNotNull(handler);
        assertTrue(registry.isCommand("dance"));
        assertFalse(handler.execute(null, new Command("dance", null)));
        assertTrue(executed.get());
    }
}
