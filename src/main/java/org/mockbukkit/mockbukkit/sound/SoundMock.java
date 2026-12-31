package org.mockbukkit.mockbukkit.sound;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.mockbukkit.mockbukkit.registry.RegistryElementMock;
import org.mockbukkit.mockbukkit.util.OldKeyedEnumMock;

@NullMarked
public class SoundMock extends OldKeyedEnumMock<Sound> implements Sound, RegistryElementMock<Sound>
{
	private final Key locationKey;
	private final @Nullable Float fixedRange;

	public SoundMock(String name, int ordinal, NamespacedKey key, Key locationKey)
	{
		this(name, ordinal, key, locationKey, null);
	}

	public SoundMock(String name, int ordinal, NamespacedKey key, Key locationKey, @Nullable Float fixedRange)
	{
		super(name, ordinal, key);
		this.locationKey = locationKey;
		this.fixedRange = fixedRange;
	}

	@Override
	public Key location()
	{
		return this.locationKey;
	}

	@Override
	public @Nullable Float getFixedRange()
	{
		return this.fixedRange;
	}

	public static SoundMock from(JsonObject jsonObject)
	{
		String name = jsonObject.get("name").getAsString();
		NamespacedKey key = NamespacedKey.fromString(jsonObject.get("key").getAsString());
		int ordinal = jsonObject.get("ordinal").getAsInt();
		NamespacedKey locationKey = NamespacedKey.fromString(jsonObject.get("location").getAsString());
		JsonElement fixedRangeElement = jsonObject.get("fixedRange");
		Float fixedRange = fixedRangeElement == null || fixedRangeElement.isJsonNull() ? null : fixedRangeElement.getAsFloat();

		return new SoundMock(name, ordinal, key, locationKey, fixedRange);
	}

}
