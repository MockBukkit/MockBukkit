package org.mockbukkit.mockbukkit.command.brigadier.argument;

import com.google.common.collect.Range;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import io.papermc.paper.command.brigadier.argument.range.RangeProvider;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;

import java.util.function.Function;

@ApiStatus.Internal
public class RangeArgumentTypeMock<T extends Comparable<T>, P extends RangeProvider<T>> implements ArgumentType<P>
{

	private static final SimpleCommandExceptionType ERROR_EMPTY_RANGE = new SimpleCommandExceptionType(
			MessageComponentSerializer.message().serialize(Component.translatable("argument.range.empty"))
	);
	private static final SimpleCommandExceptionType ERROR_SWAPPED_RANGE = new SimpleCommandExceptionType(
			MessageComponentSerializer.message().serialize(Component.translatable("argument.range.swapped"))
	);

	private final ArgumentType<T> numberArgumentType;
	private final Function<Range<T>, P> rangeProvider;

	public RangeArgumentTypeMock(ArgumentType<T> numberArgumentType, Function<Range<T>, P> rangeProvider)
	{
		this.numberArgumentType = numberArgumentType;
		this.rangeProvider = rangeProvider;
	}

	@Override
	public P parse(StringReader reader) throws CommandSyntaxException
	{
		T min = null;
		T max = null;

		if (reader.canRead() && !startsRangeDelimiter(reader))
		{
			min = readNumber(reader);
		}

		if (startsRangeDelimiter(reader))
		{
			reader.skip();
			reader.skip();
			if (reader.canRead() && !startsRangeDelimiter(reader))
			{
				max = readNumber(reader);
			}
		}
		else if (min != null)
		{
			max = min;
		}

		if (min == null && max == null)
		{
			throw ERROR_EMPTY_RANGE.createWithContext(reader);
		}
		if (min != null && max != null && min.compareTo(max) > 0)
		{
			throw ERROR_SWAPPED_RANGE.createWithContext(reader);
		}

		Range<T> range;
		if (min == null)
		{
			range = Range.atMost(max);
		}
		else if (max == null)
		{
			range = Range.atLeast(min);
		}
		else
		{
			range = Range.closed(min, max);
		}

		return this.rangeProvider.apply(range);
	}

	private T readNumber(StringReader reader) throws CommandSyntaxException
	{
		int start = reader.getCursor();
		String input = reader.getString();
		int end = start;
		while (end < input.length() && !Character.isWhitespace(input.charAt(end)))
		{
			if (input.charAt(end) == '.' && end + 1 < input.length() && input.charAt(end + 1) == '.')
			{
				break;
			}
			end++;
		}

		StringReader numberReader = new StringReader(input.substring(start, end));
		try
		{
			T number = this.numberArgumentType.parse(numberReader);
			reader.setCursor(start + numberReader.getCursor());
			return number;
		}
		catch (CommandSyntaxException exception)
		{
			reader.setCursor(start);
			throw new CommandSyntaxException(exception.getType(), exception.getRawMessage(), input, start);
		}
	}

	private static boolean startsRangeDelimiter(StringReader reader)
	{
		return reader.canRead(2) && reader.peek() == '.' && reader.peek(1) == '.';
	}

}
