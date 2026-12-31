package org.mockbukkit.mockbukkit.command.brigadier.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.kyori.adventure.key.Key;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KeyArgumentTypeMockTest
{

	private final KeyArgumentTypeMock<Key> argumentType = new KeyArgumentTypeMock<>(input ->
			input.equals("minecraft:stone") ? Optional.of(Key.key(input)) : Optional.empty()
	);

	@Test
	void parsesAtCursorAndLeavesTrailingInput() throws CommandSyntaxException
	{
		StringReader reader = new StringReader("prefix minecraft:stone tail");
		reader.setCursor("prefix ".length());

		assertEquals(Key.key("minecraft:stone"), this.argumentType.parse(reader));
		assertEquals("prefix minecraft:stone".length(), reader.getCursor());
	}

	@Test
	void rejectsInvalidKeyWithoutAdvancingReader()
	{
		StringReader reader = new StringReader("minecraft:unknown");

		assertThrows(CommandSyntaxException.class, () -> this.argumentType.parse(reader));
		assertEquals(0, reader.getCursor());
	}

}
