package org.mockbukkit.mockbukkit.command.brigadier.argument;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import org.jetbrains.annotations.ApiStatus;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

@ApiStatus.Internal
public class EnumArgumentTypeMock<E extends Enum<E>> implements ArgumentType<E>
{

	private static final DynamicCommandExceptionType ERROR_INVALID_VALUE = new DynamicCommandExceptionType(
			value -> new LiteralMessage("Invalid enum value '" + value + "'")
	);

	private final Map<String, E> values;

	public EnumArgumentTypeMock(Class<E> enumClass)
	{
		this(enumClass, value -> value.name().toLowerCase(Locale.ROOT));
	}

	public EnumArgumentTypeMock(Class<E> enumClass, Function<E, String> valueName)
	{
		Map<String, E> values = new HashMap<>();
		for (E value : enumClass.getEnumConstants())
		{
			values.put(valueName.apply(value), value);
		}
		this.values = Map.copyOf(values);
	}

	public EnumArgumentTypeMock(Map<String, E> values)
	{
		this.values = Map.copyOf(values);
	}

	@Override
	public E parse(StringReader reader) throws CommandSyntaxException
	{
		int start = reader.getCursor();
		String input = reader.readUnquotedString();
		E value = this.values.get(input);
		if (value == null)
		{
			reader.setCursor(start);
			throw ERROR_INVALID_VALUE.createWithContext(reader, input);
		}
		return value;
	}

	@Override
	public java.util.Collection<String> getExamples()
	{
		return this.values.keySet();
	}

}
