package org.mockbukkit.mockbukkit.world;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.world.WorldClock;
import io.papermc.paper.world.WorldClocks;
import org.bukkit.NamespacedKey;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkitExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockBukkitExtension.class)
class WorldClockMockTest
{

	@Test
	void givenValidKey_shouldMatch()
	{
		NamespacedKey key = NamespacedKey.minecraft("overworld");

		WorldClock clock = RegistryAccess.registryAccess().getRegistry(RegistryKey.WORLD_CLOCK).get(key);

		assertNotNull(clock);
		assertEquals(key, clock.getKey());
	}

	@Test
	void constants_resolveFromRegistry()
	{
		assertEquals(NamespacedKey.minecraft("overworld"), WorldClocks.OVERWORLD.getKey());
		assertEquals(NamespacedKey.minecraft("the_end"), WorldClocks.THE_END.getKey());
	}

}
