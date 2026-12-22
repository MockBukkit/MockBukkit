package org.mockbukkit.mockbukkit.world;

import com.google.common.base.Preconditions;
import com.google.gson.JsonObject;
import io.papermc.paper.world.WorldClock;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.mockbukkit.mockbukkit.registry.RegistryElementMock;
import org.mockbukkit.mockbukkit.util.NbtParser;

/**
 * Mock implementation of a {@link WorldClock}.
 */
@NullMarked
public class WorldClockMock implements WorldClock, RegistryElementMock<WorldClock>
{

	private final NamespacedKey key;

	/**
	 * Constructs a new {@link WorldClockMock}.
	 *
	 * @param key The key of this clock.
	 */
	public WorldClockMock(NamespacedKey key)
	{
		this.key = Preconditions.checkNotNull(key, "key cannot be null");
	}

	@Override
	public NamespacedKey getKey()
	{
		return this.key;
	}

	/**
	 * Creates a {@link WorldClockMock} from its registry JSON data.
	 *
	 * @param jsonObject The JSON data.
	 * @return The world clock.
	 */
	@ApiStatus.Internal
	public static WorldClockMock from(JsonObject jsonObject)
	{
		NamespacedKey key = NbtParser.parseNamespacedKey(jsonObject.get("key").getAsString());
		Preconditions.checkNotNull(key, "key cannot be null");
		return new WorldClockMock(key);
	}

}
