package org.mockbukkit.mockbukkit.command.brigadier.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ApiStatus.Internal
public class PatternArgumentTypeMock implements ArgumentType<String>
{

	private static final SimpleCommandExceptionType ERROR_NOT_MATCHED = new SimpleCommandExceptionType(
			MessageComponentSerializer.message().serialize(Component.translatable("argument.pattern.not_matched"))
	);

	private final Pattern pattern;
	private final @Nullable Component errorMessage;

	public PatternArgumentTypeMock(Pattern pattern, @Nullable Component errorMessage)
	{
		this.pattern = pattern;
		this.errorMessage = errorMessage;
	}

	@Override
	public String parse(StringReader reader) throws CommandSyntaxException
	{
		String input = reader.getString();
		Matcher matcher = this.pattern.matcher(input).region(reader.getCursor(), input.length());
		if (!matcher.lookingAt())
		{
			CommandSyntaxException exception = ERROR_NOT_MATCHED.createWithContext(reader);
			if (this.errorMessage != null)
			{
				exception = new CommandSyntaxException(exception.getType(),
						MessageComponentSerializer.message().serialize(this.errorMessage),
						exception.getInput(), exception.getCursor());
			}
			throw exception;
		}

		reader.setCursor(matcher.end());
		return matcher.group();
	}

}
