package org.mockbukkit.mockbukkit.sound;

import com.google.gson.JsonObject;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.mockbukkit.mockbukkit.exception.UnimplementedOperationException;
import org.mockbukkit.mockbukkit.registry.RegistryElementMock;
import org.mockbukkit.mockbukkit.util.OldKeyedEnumMock;

@NullMarked
public class SoundMock extends OldKeyedEnumMock<Sound> implements Sound, RegistryElementMock<Sound>
{
	private final Key locationKey;

	public SoundMock(String name, int ordinal, NamespacedKey key, Key locationKey)
	{
		super(name, ordinal, key);
		this.locationKey = locationKey;
	}

	@Override
	public Key location()
	{
		return this.locationKey;
	}

	@Override
	public @Nullable Float getFixedRange()
	{
		//TODO: Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	public static SoundMock from(JsonObject jsonObject)
	{
		String name = jsonObject.get("name").getAsString();
		NamespacedKey key = NamespacedKey.fromString(jsonObject.get("key").getAsString());
		int ordinal = jsonObject.get("ordinal").getAsInt();
		NamespacedKey locationKey = NamespacedKey.fromString(jsonObject.get("location").getAsString());

		return new SoundMock(name, ordinal, key, locationKey);
	}

}
