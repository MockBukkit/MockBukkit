package org.mockbukkit.mockbukkit.world;

import com.google.common.base.Preconditions;
import com.google.gson.JsonObject;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.world.Timeline;
import io.papermc.paper.world.WorldClock;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.mockbukkit.mockbukkit.registry.RegistryElementMock;
import org.mockbukkit.mockbukkit.util.NbtParser;

import java.util.OptionalInt;

/**
 * Mock implementation of a {@link Timeline}.
 */
@NullMarked
public class TimelineMock implements Timeline, RegistryElementMock<Timeline>
{

	private final NamespacedKey key;
	private final WorldClock clock;
	private final OptionalInt periodTicks;

	/**
	 * Constructs a new {@link TimelineMock}.
	 *
	 * @param key         The key of this timeline.
	 * @param clock       The clock driving this timeline.
	 * @param periodTicks The period of this timeline in ticks, if it loops.
	 */
	public TimelineMock(NamespacedKey key, WorldClock clock, OptionalInt periodTicks)
	{
		this.key = Preconditions.checkNotNull(key, "key cannot be null");
		this.clock = Preconditions.checkNotNull(clock, "clock cannot be null");
		this.periodTicks = Preconditions.checkNotNull(periodTicks, "periodTicks cannot be null");
	}

	@Override
	public NamespacedKey getKey()
	{
		return this.key;
	}

	@Override
	public WorldClock clock()
	{
		return this.clock;
	}

	@Override
	public OptionalInt periodTicks()
	{
		return this.periodTicks;
	}

	/**
	 * Creates a {@link TimelineMock} from its registry JSON data.
	 *
	 * @param jsonObject The JSON data.
	 * @return The timeline.
	 */
	@ApiStatus.Internal
	public static TimelineMock from(JsonObject jsonObject)
	{
		NamespacedKey key = NbtParser.parseNamespacedKey(jsonObject.get("key").getAsString());
		NamespacedKey clockKey = NbtParser.parseNamespacedKey(jsonObject.get("clock").getAsString());
		Preconditions.checkNotNull(key, "key cannot be null");
		Preconditions.checkNotNull(clockKey, "clock cannot be null");
		WorldClock clock = RegistryAccess.registryAccess().getRegistry(RegistryKey.WORLD_CLOCK).getOrThrow(clockKey);
		OptionalInt periodTicks = jsonObject.has("periodTicks")
				? OptionalInt.of(jsonObject.get("periodTicks").getAsInt())
				: OptionalInt.empty();
		return new TimelineMock(key, clock, periodTicks);
	}

}
