package org.mockbukkit.mockbukkit.command.brigadier.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkitExtension;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

@ExtendWith(MockBukkitExtension.class)
class PatternArgumentTypeMockTest
{

	@Test
	void patternArgumentType_ParseMatchingPrefix() throws CommandSyntaxException
	{
		StringReader reader = new StringReader("abc def");

		String actual = ArgumentTypes.pattern("[a-z]+").parse(reader);

		assertEquals("abc", actual);
		assertEquals(3, reader.getCursor());
	}

	@Test
	void patternArgumentType_ParseAtCursor() throws CommandSyntaxException
	{
		StringReader reader = new StringReader("skip 123");
		reader.setCursor(5);

		String actual = ArgumentTypes.pattern("\\d+").parse(reader);

		assertEquals("123", actual);
		assertEquals(8, reader.getCursor());
	}

	@Test
	void patternArgumentType_NotMatching_DefaultMessage()
	{
		StringReader reader = new StringReader("abc");

		CommandSyntaxException exception = assertThrowsExactly(CommandSyntaxException.class,
				() -> ArgumentTypes.pattern("\\d+").parse(reader));

		assertEquals("Failed to match pattern argument", exception.getRawMessage().getString());
	}

	@Test
	void patternArgumentType_NotMatching_CustomMessage()
	{
		StringReader reader = new StringReader("abc");

		CommandSyntaxException exception = assertThrowsExactly(CommandSyntaxException.class,
				() -> ArgumentTypes.pattern("\\d+", Component.text("Expected a number")).parse(reader));

		assertEquals("Expected a number", exception.getRawMessage().getString());
	}

	@Test
	void patternArgumentType_ParseCompiledPattern() throws CommandSyntaxException
	{
		StringReader reader = new StringReader("42");

		String actual = ArgumentTypes.pattern(Pattern.compile("\\d+")).parse(reader);

		assertEquals("42", actual);
	}

	@Test
	void patternArgumentType_NotMatching_CompiledPatternWithCustomMessage()
	{
		StringReader reader = new StringReader("abc");

		CommandSyntaxException exception = assertThrowsExactly(CommandSyntaxException.class,
				() -> ArgumentTypes.pattern(Pattern.compile("\\d+"), Component.text("Expected a number")).parse(reader));

		assertEquals("Expected a number", exception.getRawMessage().getString());
	}

	@Test
	void patternArgumentType_MatchingEmptyValue() throws CommandSyntaxException
	{
		StringReader reader = new StringReader("abc");

		String actual = ArgumentTypes.pattern("\\d*").parse(reader);

		assertEquals("", actual);
		assertEquals(0, reader.getCursor());
	}

	@Test
	void patternArgumentType_InvalidRegex()
	{
		assertThrows(PatternSyntaxException.class, () -> ArgumentTypes.pattern("["));
	}

}
