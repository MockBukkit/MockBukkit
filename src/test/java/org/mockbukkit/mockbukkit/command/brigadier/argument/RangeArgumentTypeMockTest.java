package org.mockbukkit.mockbukkit.command.brigadier.argument;

import com.google.common.collect.Range;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.argument.range.DoubleRangeProvider;
import io.papermc.paper.command.brigadier.argument.range.IntegerRangeProvider;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RangeArgumentTypeMockTest
{

	@Nested
	class IntegerRanges
	{

		private final RangeArgumentTypeMock<Integer, IntegerRangeProvider> argumentType = new RangeArgumentTypeMock<>(
				IntegerArgumentType.integer(), range -> () -> range
		);

		@Test
		void parsesBoundedRange() throws CommandSyntaxException
		{
			assertEquals(Range.closed(2, 8), this.argumentType.parse(new StringReader("2..8")).range());
		}

		@Test
		void parsesNegativeBoundsAtCursorAndLeavesTrailingInput() throws CommandSyntaxException
		{
			String input = "prefix -10..10 tail";
			StringReader reader = new StringReader(input);
			reader.setCursor("prefix ".length());

			assertEquals(Range.closed(-10, 10), this.argumentType.parse(reader).range());
			assertEquals(input.indexOf(" tail"), reader.getCursor());
		}

		@Test
		void rejectsEmptyReversedAndOverflowingRanges()
		{
			assertThrows(CommandSyntaxException.class, () -> this.argumentType.parse(new StringReader("..")));
			assertThrows(CommandSyntaxException.class, () -> this.argumentType.parse(new StringReader("8..2")));
			assertThrows(CommandSyntaxException.class, () -> this.argumentType.parse(new StringReader("2147483648")));
		}
	}

	@Nested
	class DoubleRanges
	{

		private final RangeArgumentTypeMock<Double, DoubleRangeProvider> argumentType = new RangeArgumentTypeMock<>(
				DoubleArgumentType.doubleArg(), range -> () -> range
		);

		@Test
		void parsesDecimalRange() throws CommandSyntaxException
		{
			assertEquals(Range.closed(0.5, 1.5), this.argumentType.parse(new StringReader(".5..1.5")).range());
		}

		@Test
		void parsesOpenEndedRange() throws CommandSyntaxException
		{
			assertEquals(Range.atMost(2.5), this.argumentType.parse(new StringReader("..2.5")).range());
		}

		@Test
		void parsesAtCursorAndLeavesTrailingInput() throws CommandSyntaxException
		{
			String input = "prefix 1.25 tail";
			StringReader reader = new StringReader(input);
			reader.setCursor("prefix ".length());

			assertEquals(Range.closed(1.25, 1.25), this.argumentType.parse(reader).range());
			assertEquals("prefix 1.25".length(), reader.getCursor());
		}

		@Test
		void rejectsReversedAndNonFiniteRanges()
		{
			assertThrows(CommandSyntaxException.class, () -> this.argumentType.parse(new StringReader("2.5..1.5")));
			assertThrows(CommandSyntaxException.class, () -> this.argumentType.parse(new StringReader("NaN")));
			assertThrows(CommandSyntaxException.class, () -> this.argumentType.parse(new StringReader("Infinity")));
		}
	}

}
