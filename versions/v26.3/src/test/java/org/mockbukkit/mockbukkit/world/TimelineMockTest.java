package org.mockbukkit.mockbukkit.world;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.world.Timeline;
import io.papermc.paper.world.Timelines;
import io.papermc.paper.world.WorldClocks;
import org.bukkit.NamespacedKey;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkitExtension;

import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockBukkitExtension.class)
class TimelineMockTest
{

	@Test
	void givenValidKey_shouldMatch()
	{
		NamespacedKey key = NamespacedKey.minecraft("day");

		Timeline timeline = RegistryAccess.registryAccess().getRegistry(RegistryKey.TIMELINE).get(key);

		assertNotNull(timeline);
		assertEquals(key, timeline.getKey());
	}

	@Test
	void clock_isResolvedFromRegistry()
	{
		assertEquals(WorldClocks.OVERWORLD, Timelines.DAY.clock());
	}

	@Test
	void periodTicks_givenLoopingTimeline()
	{
		assertEquals(OptionalInt.of(24000), Timelines.DAY.periodTicks());
	}

	@Test
	void periodTicks_givenNonLoopingTimeline()
	{
		assertEquals(OptionalInt.empty(), Timelines.EARLY_GAME.periodTicks());
	}

}
