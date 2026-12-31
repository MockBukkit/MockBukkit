package org.mockbukkit.mockbukkit.command.brigadier.argument;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import org.jetbrains.annotations.ApiStatus;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@ApiStatus.Internal
public class KeyArgumentTypeMock<T> implements ArgumentType<T>
{

	private static final DynamicCommandExceptionType ERROR_INVALID_KEY = new DynamicCommandExceptionType(
			value -> new LiteralMessage("Invalid key '" + value + "'")
	);

	private final Function<String, Optional<T>> resolver;

	public KeyArgumentTypeMock(Function<String, Optional<T>> resolver)
	{
		this.resolver = resolver;
	}

	@Override
	public T parse(StringReader reader) throws CommandSyntaxException
	{
		int start = reader.getCursor();
		String input = this.readKey(reader);
		Optional<T> value = this.resolver.apply(input);
		if (value.isEmpty())
		{
			reader.setCursor(start);
			throw ERROR_INVALID_KEY.createWithContext(reader, input);
		}
		return value.get();
	}

	@Override
	public Collection<String> getExamples()
	{
		return List.of("minecraft:example");
	}

	private String readKey(StringReader reader)
	{
		int start = reader.getCursor();
		while (reader.canRead() && !Character.isWhitespace(reader.peek()))
		{
			reader.skip();
		}
		return reader.getString().substring(start, reader.getCursor());
	}

}
