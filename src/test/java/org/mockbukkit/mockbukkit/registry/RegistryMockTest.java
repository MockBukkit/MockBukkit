package org.mockbukkit.mockbukkit.registry;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.tag.Tag;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.block.BlockType;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.EntityType;
import org.bukkit.generator.structure.Structure;
import org.bukkit.inventory.ItemType;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockbukkit.mockbukkit.MockBukkitExtension;
import org.mockbukkit.mockbukkit.exception.InternalDataLoadException;
import org.mockbukkit.mockbukkit.tags.TagRegistry;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockBukkitExtension.class)
class RegistryMockTest
{

	@Test
	void get_Structure()
	{
		RegistryMock<Structure> structureRegistryMock = new RegistryMock<>(RegistryKey.STRUCTURE);
		assertNotNull(structureRegistryMock.get(Structure.MANSION.getKey()));
	}

	@Test
	void getOrThrow_StructureThrows()
	{
		RegistryMock<Structure> structureRegistryMock = new RegistryMock<>(RegistryKey.STRUCTURE);
		assertThrows(NoSuchElementException.class, () -> structureRegistryMock.getOrThrow(NamespacedKey.minecraft("invalid")));
	}

	@ParameterizedTest
	@MethodSource("getStructures")
	void getStructureType_NonNull(Structure structure)
	{
		assertNotNull(structure.getStructureType());
	}

	@ParameterizedTest
	@MethodSource("getValues")
	void stream(RegistryKey<? extends Keyed> key)
	{
		assertNotEquals(0, RegistryAccess.registryAccess().getRegistry(key).stream().count());
	}

	@ParameterizedTest
	@MethodSource("getValues")
	void iterator(RegistryKey<? extends Keyed> key)
	{
		assertTrue(RegistryAccess.registryAccess().getRegistry(key).iterator().hasNext());
	}

	@ParameterizedTest
	@MethodSource("getValues")
	void size(RegistryKey<? extends Keyed> key)
	{
		assertTrue(RegistryAccess.registryAccess().getRegistry(key).size() > 0);
	}

	@ParameterizedTest
	@MethodSource("getItems")
	void testGetOrThrow(ItemType item)
	{
		assertDoesNotThrow(() -> Registry.ITEM.getOrThrow(item.key()));
		assertThrows(NoSuchElementException.class, () -> Registry.ITEM.getOrThrow(NamespacedKey.fromString("minecraft:yolo")));
	}

	@Test
	void namespaced_key_NotNull()
	{
		RegistryMock<Structure> structureRegistryMock = new RegistryMock<>(RegistryKey.STRUCTURE);
		assertThrows(NullPointerException.class, () -> structureRegistryMock.get((NamespacedKey) null));
	}

	@Test
	void typed_key_NotNull()
	{
		RegistryMock<Structure> structureRegistryMock = new RegistryMock<>(RegistryKey.STRUCTURE);
		assertThrows(IllegalArgumentException.class, () -> structureRegistryMock.get((TypedKey<Structure>) null));
	}

	@Test
	void key_Invalid()
	{
		assertNull(new RegistryMock<>(RegistryKey.STRUCTURE).get(NamespacedKey.minecraft("invalid")));
	}

	@Test
	void entityType_Registry_LoadsCorrectly()
	{
		Registry<?> registry = new RegistryMock<>(RegistryKey.ENTITY_TYPE);
		assertNotNull(registry.get(NamespacedKey.minecraft("zombie")));
		assertEquals(org.bukkit.entity.EntityType.ZOMBIE, registry.get(NamespacedKey.minecraft("zombie")));
	}

	@Test
	void particle_Registry_LoadsCorrectly()
	{
		Registry<?> registry = new RegistryMock<>(RegistryKey.PARTICLE_TYPE);
		assertNotNull(registry.get(NamespacedKey.minecraft("flame")));
		assertEquals(org.bukkit.Particle.FLAME, registry.get(NamespacedKey.minecraft("flame")));
	}

	@Test
	void potion_Registry_LoadsCorrectly()
	{
		Registry<?> registry = new RegistryMock<>(RegistryKey.POTION);
		assertNotNull(registry.get(NamespacedKey.minecraft("strength")));
		assertEquals(org.bukkit.potion.PotionType.STRENGTH, registry.get(NamespacedKey.minecraft("strength")));
	}

	@Test
	void enum_Registry_HandlesInvalidKey()
	{
		Registry<?> registry = new RegistryMock<>(RegistryKey.ENTITY_TYPE);
		assertNull(registry.get(NamespacedKey.minecraft("not_an_entity")));
	}

	@Test
	void enum_Registry_StreamContainsAllValues()
	{
		Registry<?> registry = new RegistryMock<>(RegistryKey.ENTITY_TYPE);
		long registryCount = registry.stream().count();
		long enumCount = Arrays.stream(org.bukkit.entity.EntityType.values())
				.filter(entityType -> entityType != org.bukkit.entity.EntityType.UNKNOWN)
				.count();
		assertEquals(enumCount, registryCount);
	}

	@Test
	void getKey()
	{
		BlockType.Typed<@NonNull BlockData> key = BlockType.STONE;
		@Nullable NamespacedKey actual = Registry.BLOCK.getKey(key);
		assertNotNull(actual);
		assertEquals("minecraft:stone", actual.asString());
	}

	@Test
	void keyStream_LoadsRegistry()
	{
		RegistryMock<Structure> registry = new RegistryMock<>(RegistryKey.STRUCTURE);
		assertTrue(registry.keyStream().anyMatch(key -> key.equals(Structure.MANSION.getKey())));
	}

	@Test
	void hasTag_KnownTag_ReturnsTrue()
	{
		RegistryMock<ItemType> registry = new RegistryMock<>(RegistryKey.ITEM);
		assertTrue(registry.hasTag(TagKey.create(RegistryKey.ITEM, Key.key("minecraft", "swords"))));
	}

	@Test
	void hasTag_UnknownTag_ReturnsFalse()
	{
		RegistryMock<ItemType> registry = new RegistryMock<>(RegistryKey.ITEM);
		assertFalse(registry.hasTag(TagKey.create(RegistryKey.ITEM, Key.key("minecraft", "not_a_tag"))));
	}

	@Test
	void hasTag_UnsupportedRegistry_ThrowsUnsupportedOperationException()
	{
		RegistryMock<Structure> registry = new RegistryMock<>(RegistryKey.STRUCTURE);
		TagKey<Structure> tagKey = TagKey.create(RegistryKey.STRUCTURE, Key.key("minecraft", "village"));
		assertThrows(UnsupportedOperationException.class, () -> registry.hasTag(tagKey));
	}

	@Test
	void getTag_UnknownTag_ThrowsNoSuchElementException()
	{
		RegistryMock<ItemType> registry = new RegistryMock<>(RegistryKey.ITEM);
		TagKey<ItemType> tagKey = TagKey.create(RegistryKey.ITEM, Key.key("minecraft", "not_a_tag"));
		assertThrows(NoSuchElementException.class, () -> registry.getTag(tagKey));
	}

	@Test
	void getTag_UnsupportedRegistry_ThrowsUnsupportedOperationException()
	{
		RegistryMock<Structure> registry = new RegistryMock<>(RegistryKey.STRUCTURE);
		TagKey<Structure> tagKey = TagKey.create(RegistryKey.STRUCTURE, Key.key("minecraft", "village"));
		assertThrows(UnsupportedOperationException.class, () -> registry.getTag(tagKey));
	}

	@Test
	void enum_Registry_LoadsUnderTurkishLocale()
	{
		Locale previous = Locale.getDefault();
		Locale.setDefault(Locale.forLanguageTag("tr-TR"));
		try
		{
			RegistryMock<EntityType> registry = new RegistryMock<>(RegistryKey.ENTITY_TYPE);
			assertEquals(EntityType.ZOMBIE, registry.get(NamespacedKey.minecraft("zombie")));
		}
		finally
		{
			Locale.setDefault(previous);
		}
	}

	@Test
	void getTags_SupportedRegistry_ReturnsAllTags()
	{
		RegistryMock<ItemType> registry = new RegistryMock<>(RegistryKey.ITEM);
		Collection<Tag<ItemType>> tags = registry.getTags();

		assertNotNull(tags);
		assertFalse(tags.isEmpty());

		Tag<ItemType> swords = tags.stream()
				.filter(tag -> tag.tagKey().key().equals(Key.key("minecraft", "swords")))
				.findFirst()
				.orElse(null);
		assertNotNull(swords);
		assertEquals(RegistryKey.ITEM, swords.registryKey());
		assertTrue(swords.contains(RegistryKey.ITEM.typedKey(Key.key("minecraft", "diamond_sword"))));
		assertEquals(registry.getTag(swords.tagKey()).resolve(), swords.resolve());
	}

	@Test
	void getTags_UnsupportedRegistry_ThrowsUnsupportedOperationException()
	{
		RegistryMock<Structure> registry = new RegistryMock<>(RegistryKey.STRUCTURE);
		assertThrows(UnsupportedOperationException.class, registry::getTags);
	}

	@ParameterizedTest
	@EnumSource(TagRegistry.class)
	@SuppressWarnings("rawtypes")
	void getTags_AllSupportedRegistries_ReturnsRegistryTags(TagRegistry tagRegistry)
	{
		RegistryMock registry = new RegistryMock(tagRegistry.getTagRegistryKey());
		Collection<? extends Tag<?>> tags = registry.getTags();

		assertEquals(tagRegistry.getTags().size(), tags.size());
		Set<Key> expectedKeys = tagRegistry.getTags().keySet().stream()
				.map(key -> Key.key(key.getNamespace(), key.getKey()))
				.collect(Collectors.toSet());
		Set<Key> actualKeys = tags.stream()
				.map(tag -> tag.tagKey().key())
				.collect(Collectors.toSet());
		assertEquals(expectedKeys, actualKeys);
		tags.forEach(tag -> assertEquals(tagRegistry.getTagRegistryKey(), tag.registryKey()));
	}

	@Test
	void getTags_CachesResult()
	{
		RegistryMock<ItemType> registry = new RegistryMock<>(RegistryKey.ITEM);
		Collection<Tag<ItemType>> tags = registry.getTags();
		assertSame(tags, registry.getTags());
	}

	@Test
	void getTags_EntityTypeRegistry_ResolvesTagValues()
	{
		RegistryMock<EntityType> registry = new RegistryMock<>(RegistryKey.ENTITY_TYPE);
		Tag<EntityType> arrows = registry.getTags().stream()
				.filter(tag -> tag.tagKey().key().equals(Key.key("minecraft", "arrows")))
				.findFirst()
				.orElseThrow();

		assertTrue(arrows.resolve().contains(EntityType.ARROW));
		assertTrue(arrows.resolve().contains(EntityType.SPECTRAL_ARROW));
	}

	static Stream<RegistryKey<? extends Keyed>> getValues()
	{
		return Arrays.stream(RegistryKey.class.getFields()).filter(field -> field.getType() == RegistryKey.class)
				.map(RegistryMockTest::getRegistryKey);
	}

	static RegistryKey<? extends Keyed> getRegistryKey(Field field)
	{
		try
		{
			return (RegistryKey<? extends Keyed>) field.get(null);
		}
		catch (IllegalAccessException e)
		{
			throw new InternalDataLoadException(e);
		}
	}

	static Stream<Structure> getStructures()
	{
		return Registry.STRUCTURE.stream();
	}

	static Stream<ItemType> getItems()
	{
		return Registry.ITEM.stream();
	}

}
