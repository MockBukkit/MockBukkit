package org.mockbukkit.mockbukkit.command.brigadier.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnumArgumentTypeMockTest
{

	private enum TestValue
	{
		FIRST_VALUE,
		SECOND_VALUE
	}

	@Nested
	class DefaultEnumNames
	{

		private final EnumArgumentTypeMock<TestValue> argumentType = new EnumArgumentTypeMock<>(TestValue.class);

		@Test
		void parsesLowercaseEnumName() throws CommandSyntaxException
		{
			assertEquals(TestValue.FIRST_VALUE, this.argumentType.parse(new StringReader("first_value")));
		}

		@Test
		void parsesAtCursorAndLeavesTrailingInput() throws CommandSyntaxException
		{
			StringReader reader = new StringReader("prefix second_value tail");
			reader.setCursor("prefix ".length());

			assertEquals(TestValue.SECOND_VALUE, this.argumentType.parse(reader));
			assertEquals("prefix second_value".length(), reader.getCursor());
		}

		@Test
		void rejectsUnknownAndEmptyNamesWithoutAdvancingReader()
		{
			StringReader unknown = new StringReader("unknown");
			StringReader empty = new StringReader("");

			assertThrows(CommandSyntaxException.class, () -> this.argumentType.parse(unknown));
			assertThrows(CommandSyntaxException.class, () -> this.argumentType.parse(empty));
			assertEquals(0, unknown.getCursor());
			assertEquals(0, empty.getCursor());
		}
	}

	@Nested
	class CustomNames
	{

		private final EnumArgumentTypeMock<TestValue> argumentType = new EnumArgumentTypeMock<>(
				Map.of("first", TestValue.FIRST_VALUE, "second", TestValue.SECOND_VALUE)
		);

		@Test
		void parsesMappedName() throws CommandSyntaxException
		{
			assertEquals(TestValue.SECOND_VALUE, this.argumentType.parse(new StringReader("second")));
		}
	}

}
