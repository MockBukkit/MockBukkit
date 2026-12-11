package org.mockbukkit.mockbukkit.tags;

import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Fluid;
import org.bukkit.GameEvent;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockbukkit.mockbukkit.MockBukkitExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockBukkitExtension.class)
class TagRegistryTest
{

	@ParameterizedTest
	@EnumSource(TagRegistry.class)
	void getByRegistryKeyReturnsMatchingTagRegistry(TagRegistry tagRegistry)
	{
		assertEquals(tagRegistry, TagRegistry.getByRegistryKey(tagRegistry.getTagRegistryKey()));
	}

	@Test
	void getByRegistryKeyReturnsNullWhenNoMatchingTagRegistry()
	{
		assertNull(TagRegistry.getByRegistryKey(RegistryKey.STRUCTURE));
	}

	@Nested
	class Blocks
	{

		@Test
		void givenEntityTypes()
		{
			@NotNull Map<NamespacedKey, Tag<?>> actual = TagRegistry.BLOCKS.getTags();
			assertNotNull(actual);
			assertTrue(182 < actual.size());
		}

		@Test
		void getRegistryIsCorrect()
		{
			assertEquals("blocks", TagRegistry.BLOCKS.getRegistry());
		}

		@Test
		void getTypeIsCorrect()
		{
			assertEquals(Material.class, TagRegistry.BLOCKS.getTagType());
		}

	}

	@Nested
	class EntityTypes
	{

		@Test
		void givenEntityTypes()
		{
			@NotNull Map<NamespacedKey, Tag<?>> actual = TagRegistry.ENTITY_TYPES.getTags();
			assertNotNull(actual);
			assertTrue(35 < actual.size());
		}

		@Test
		void getRegistryIsCorrect()
		{
			assertEquals("entity_types", TagRegistry.ENTITY_TYPES.getRegistry());
		}

		@Test
		void getTypeIsCorrect()
		{
			assertEquals(EntityType.class, TagRegistry.ENTITY_TYPES.getTagType());
		}

	}

	@Nested
	class Items
	{

		@Test
		void givenItems()
		{
			@NotNull Map<NamespacedKey, Tag<?>> actual = TagRegistry.ITEMS.getTags();
			assertNotNull(actual);
			assertTrue(154 < actual.size());
		}

		@Test
		void getRegistryIsCorrect()
		{
			assertEquals("items", TagRegistry.ITEMS.getRegistry());
		}

		@Test
		void getTypeIsCorrect()
		{
			assertEquals(Material.class, TagRegistry.ITEMS.getTagType());
		}

	}

	@Nested
	class Fluids
	{

		@Test
		void givenFluids()
		{
			@NotNull Map<NamespacedKey, Tag<?>> actual = TagRegistry.FLUIDS.getTags();
			assertNotNull(actual);
			assertEquals(11, actual.size());
		}

		@Test
		void getRegistryIsCorrect()
		{
			assertEquals("fluids", TagRegistry.FLUIDS.getRegistry());
		}

		@Test
		void getTypeIsCorrect()
		{
			assertEquals(Fluid.class, TagRegistry.FLUIDS.getTagType());
		}

	}

	@Nested
	class GameEvents
	{

		@Test
		void givenGameEvents()
		{
			@NotNull Map<NamespacedKey, Tag<?>> actual = TagRegistry.GAME_EVENTS.getTags();
			assertNotNull(actual);
			assertEquals(5, actual.size());
		}

		@Test
		void getRegistryIsCorrect()
		{
			assertEquals("game_events", TagRegistry.GAME_EVENTS.getRegistry());
		}

		@Test
		void getTypeIsCorrect()
		{
			assertEquals(GameEvent.class, TagRegistry.GAME_EVENTS.getTagType());
		}

	}

	@Nested
	class DamageTypes
	{

		@Test
		void givenDamageTypes()
		{
			@NotNull Map<NamespacedKey, Tag<?>> actual = TagRegistry.DAMAGE_TYPES.getTags();
			assertNotNull(actual);
			assertEquals(38, actual.size());
		}

		@Test
		void getRegistryIsCorrect()
		{
			assertEquals("damage_types", TagRegistry.DAMAGE_TYPES.getRegistry());
		}

		@Test
		void getTypeIsCorrect()
		{
			assertEquals(DamageType.class, TagRegistry.DAMAGE_TYPES.getTagType());
		}

	}

}
