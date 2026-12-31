package io.papermc.paper.mods;

import com.google.common.base.Preconditions;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

/**
 * Mock implementation of a {@link ModProperty}.
 *
 * @param key   The key of the property.
 * @param value The value of the property.
 */
@NullMarked
@SuppressWarnings("UnstableApiUsage")
public record ModPropertyMock(Key key, String value) implements ModProperty
{

	public ModPropertyMock
	{
		Preconditions.checkNotNull(key, "key cannot be null");
		Preconditions.checkNotNull(value, "value cannot be null");
	}

}
