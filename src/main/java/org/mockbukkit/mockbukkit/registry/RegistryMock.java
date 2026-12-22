package org.mockbukkit.mockbukkit.registry;

import com.google.common.base.Preconditions;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.papermc.paper.entity.poi.PoiTypeMock;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.Tag;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.mockbukkit.mockbukkit.GameRuleMock;
import org.mockbukkit.mockbukkit.art.ArtMock;
import org.mockbukkit.mockbukkit.attribute.AttributeMock;
import org.mockbukkit.mockbukkit.block.BiomeMock;
import org.mockbukkit.mockbukkit.block.BlockTypeMock;
import org.mockbukkit.mockbukkit.block.banner.PatternTypeMock;
import org.mockbukkit.mockbukkit.block.pot.PotPatternTypeMock;
import org.mockbukkit.mockbukkit.damage.DamageTypeMock;
import org.mockbukkit.mockbukkit.datacomponent.DataComponentTypeMock;
import org.mockbukkit.mockbukkit.dialog.DialogMock;
import org.mockbukkit.mockbukkit.enchantments.EnchantmentMock;
import org.mockbukkit.mockbukkit.entity.SulfurCubeMock;
import org.mockbukkit.mockbukkit.entity.ZombieNautilusMock;
import org.mockbukkit.mockbukkit.entity.memory.MemoryModuleMock;
import org.mockbukkit.mockbukkit.entity.variant.CatSoundVariantMock;
import org.mockbukkit.mockbukkit.entity.variant.CatVariantMock;
import org.mockbukkit.mockbukkit.entity.variant.ChickenSoundVariantMock;
import org.mockbukkit.mockbukkit.entity.variant.ChickenVariantMock;
import org.mockbukkit.mockbukkit.entity.variant.CowSoundVariantMock;
import org.mockbukkit.mockbukkit.entity.variant.CowVariantMock;
import org.mockbukkit.mockbukkit.entity.variant.FrogVariantMock;
import org.mockbukkit.mockbukkit.entity.variant.PigSoundVariantMock;
import org.mockbukkit.mockbukkit.entity.variant.PigVariantMock;
import org.mockbukkit.mockbukkit.entity.variant.VillagerProfessionMock;
import org.mockbukkit.mockbukkit.entity.variant.VillagerTypeMock;
import org.mockbukkit.mockbukkit.entity.variant.WolfSoundVariantMock;
import org.mockbukkit.mockbukkit.entity.variant.WolfVariantMock;
import org.mockbukkit.mockbukkit.event.GameEventMock;
import org.mockbukkit.mockbukkit.exception.IncompatiblePaperVersionException;
import org.mockbukkit.mockbukkit.exception.UnimplementedOperationException;
import org.mockbukkit.mockbukkit.fluid.FluidMock;
import org.mockbukkit.mockbukkit.generator.structure.StructureMock;
import org.mockbukkit.mockbukkit.generator.structure.StructureTypeMock;
import org.mockbukkit.mockbukkit.inventory.ItemTypeMock;
import org.mockbukkit.mockbukkit.inventory.MenuTypeMock;
import org.mockbukkit.mockbukkit.inventory.meta.trim.TrimMaterialMock;
import org.mockbukkit.mockbukkit.inventory.meta.trim.TrimPatternMock;
import org.mockbukkit.mockbukkit.map.MapCursorTypeMock;
import org.mockbukkit.mockbukkit.potion.PotionEffectTypeMock;
import org.mockbukkit.mockbukkit.registry.tag.TagMock;
import org.mockbukkit.mockbukkit.sound.JukeboxSongMock;
import org.mockbukkit.mockbukkit.sound.MusicInstrumentMock;
import org.mockbukkit.mockbukkit.sound.SoundMock;
import org.mockbukkit.mockbukkit.tags.TagRegistry;
import org.mockbukkit.mockbukkit.util.ResourceLoader;
import org.mockbukkit.mockbukkit.world.TimelineMock;
import org.mockbukkit.mockbukkit.world.WorldClockMock;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.stream.Stream;

public class RegistryMock<T extends Keyed> implements Registry<T>
{

	private static final Map<RegistryKey<?>, Function<JsonObject, ? extends Keyed>> CONSTRUCTORS = createConstructors();
	private static final Map<RegistryKey<?>, Class<? extends Enum<?>>> ENUM_REGISTRIES = Map.of(
			RegistryKey.ENTITY_TYPE, org.bukkit.entity.EntityType.class,
			RegistryKey.PARTICLE_TYPE, org.bukkit.Particle.class,
			RegistryKey.POTION, org.bukkit.potion.PotionType.class
	);

	private final Map<NamespacedKey, T> keyedMap = new HashMap<>();
	private final RegistryKey<T> registryKey;
	private JsonArray keyedData;
	private Function<JsonObject, T> constructor;
	private Collection<Tag<T>> tags;
	private boolean loaded;

	public RegistryMock(RegistryKey<T> key)
	{
		this.registryKey = key;
		loadKeyedToRegistry(key);
	}

	private void loadKeyedToRegistry(@NotNull RegistryKey<T> key)
	{
		String fileName = "/keyed/" + key.key().value() + ".json";
		this.constructor = (Function<JsonObject, T>) getConstructorFunction(key);
		keyedData = ResourceLoader.loadResource(fileName).getAsJsonObject().get("values").getAsJsonArray();
	}

	private Function<JsonObject, T> getConstructorFunction(RegistryKey<T> key)
	{
		if (ENUM_REGISTRIES.containsKey(key))
		{
			return jsonObject -> createEnumWrapper(jsonObject, key);
		}

		Function<JsonObject, ? extends Keyed> constructorFunction = CONSTRUCTORS.get(key);
		if (constructorFunction == null)
		{
			throw new UnimplementedOperationException();
		}

		return (Function<JsonObject, T>) constructorFunction;
	}

	private static Map<RegistryKey<?>, Function<JsonObject, ? extends Keyed>> createConstructors()
	{
		Map<RegistryKey<?>, Function<JsonObject, ? extends Keyed>> constructors = new HashMap<>();
		constructors.put(RegistryKey.CHICKEN_SOUND_VARIANT, ChickenSoundVariantMock::from);
		constructors.put(RegistryKey.DECORATED_POT_PATTERN, PotPatternTypeMock::from);
		constructors.put(RegistryKey.DIALOG, DialogMock::from);
		constructors.put(RegistryKey.STRUCTURE, StructureMock::from);
		constructors.put(RegistryKey.STRUCTURE_TYPE, StructureTypeMock::from);
		constructors.put(RegistryKey.TRIM_MATERIAL, TrimMaterialMock::from);
		constructors.put(RegistryKey.TRIM_PATTERN, TrimPatternMock::from);
		constructors.put(RegistryKey.INSTRUMENT, MusicInstrumentMock::from);
		constructors.put(RegistryKey.GAME_EVENT, GameEventMock::from);
		constructors.put(RegistryKey.ENCHANTMENT, EnchantmentMock::from);
		constructors.put(RegistryKey.MOB_EFFECT, PotionEffectTypeMock::from);
		constructors.put(RegistryKey.DAMAGE_TYPE, DamageTypeMock::from);
		constructors.put(RegistryKey.ITEM, ItemTypeMock::from);
		constructors.put(RegistryKey.BLOCK, BlockTypeMock::from);
		constructors.put(RegistryKey.WOLF_VARIANT, WolfVariantMock::from);
		constructors.put(RegistryKey.JUKEBOX_SONG, JukeboxSongMock::from);
		constructors.put(RegistryKey.CAT_VARIANT, CatVariantMock::from);
		constructors.put(RegistryKey.CAT_SOUND_VARIANT, CatSoundVariantMock::from);
		constructors.put(RegistryKey.VILLAGER_PROFESSION, VillagerProfessionMock::from);
		constructors.put(RegistryKey.VILLAGER_TYPE, VillagerTypeMock::from);
		constructors.put(RegistryKey.FROG_VARIANT, FrogVariantMock::from);
		constructors.put(RegistryKey.CHICKEN_VARIANT, ChickenVariantMock::from);
		constructors.put(RegistryKey.COW_VARIANT, CowVariantMock::from);
		constructors.put(RegistryKey.COW_SOUND_VARIANT, CowSoundVariantMock::from);
		constructors.put(RegistryKey.PIG_VARIANT, PigVariantMock::from);
		constructors.put(RegistryKey.WOLF_SOUND_VARIANT, WolfSoundVariantMock::from);
		constructors.put(RegistryKey.MAP_DECORATION_TYPE, MapCursorTypeMock::from);
		constructors.put(RegistryKey.MENU, MenuTypeMock::from);
		constructors.put(RegistryKey.BANNER_PATTERN, PatternTypeMock::from);
		constructors.put(RegistryKey.PAINTING_VARIANT, ArtMock::from);
		constructors.put(RegistryKey.ATTRIBUTE, AttributeMock::from);
		constructors.put(RegistryKey.BIOME, BiomeMock::from);
		constructors.put(RegistryKey.SOUND_EVENT, SoundMock::from);
		constructors.put(RegistryKey.FLUID, FluidMock::from);
		constructors.put(RegistryKey.DATA_COMPONENT_TYPE, DataComponentTypeMock::from);
		constructors.put(RegistryKey.MEMORY_MODULE_TYPE, MemoryModuleMock::from);
		constructors.put(RegistryKey.GAME_RULE, GameRuleMock::from);
		constructors.put(RegistryKey.PIG_SOUND_VARIANT, PigSoundVariantMock::from);
		constructors.put(RegistryKey.POINT_OF_INTEREST_TYPE, PoiTypeMock::from);
		constructors.put(RegistryKey.ZOMBIE_NAUTILUS_VARIANT, ZombieNautilusMock.VariantMock::from);
		constructors.put(RegistryKey.SULFUR_CUBE_ARCHETYPE, SulfurCubeMock.ArchetypeMock::from);
		constructors.put(RegistryKey.WORLD_CLOCK, WorldClockMock::from);
		constructors.put(RegistryKey.TIMELINE, TimelineMock::from);
		return Map.copyOf(constructors);
	}

	private T createEnumWrapper(JsonObject jsonObject, RegistryKey<T> key)
	{
		// Extract the key from the JSON object
		String id = jsonObject.get("key").getAsString();
		NamespacedKey namespacedKey = NamespacedKey.fromString(id);

		// Get the enum class from the registry key's type parameter
		Class<? extends Enum<?>> enumClass = ENUM_REGISTRIES.get(key);
		if (enumClass == null)
		{
			throw new IllegalStateException("Registry key " + key + " is marked as enum but has no enum class");
		}

		// Find the enum constant by name
		String enumName = namespacedKey.getKey().toUpperCase(Locale.ROOT);
		try
		{
			// Convert the enum name to the corresponding enum constant
			Enum<?> enumValue = Enum.valueOf((Class<? extends Enum>) enumClass, enumName);
			return (T) enumValue;
		}
		catch (IllegalArgumentException | ClassCastException e)
		{
			throw new IllegalStateException("Could not find enum constant " + enumName + " in " + enumClass, e);
		}
	}

	@Override
	public @Nullable T get(@NotNull NamespacedKey key)
	{
		Preconditions.checkNotNull(key);
		loadIfEmpty();
		return keyedMap.get(key);
	}

	@Override
	public @Nullable NamespacedKey getKey(T value)
	{
		return value.getKey();
	}

	@Override
	public boolean hasTag(TagKey<T> tagKey)
	{
		Preconditions.checkNotNull(tagKey, "tagKey");
		Preconditions.checkArgument(this.registryKey.equals(tagKey.registryKey()), "Tag key belongs to a different registry");

		TagRegistry tagRegistry = getTagRegistry();
		if (tagRegistry == null)
		{
			throw new UnsupportedOperationException("Registry " + this.registryKey + " does not support tags");
		}
		NamespacedKey key = NamespacedKey.fromString(tagKey.key().asString());
		return key != null && tagRegistry.getTags().containsKey(key);
	}

	@Override
	public Tag<T> getTag(TagKey<T> tagKey)
	{
		Preconditions.checkNotNull(tagKey, "tagKey");
		Preconditions.checkArgument(this.registryKey.equals(tagKey.registryKey()), "Tag key belongs to a different registry");

		TagRegistry tagRegistry = getTagRegistry();
		if (tagRegistry == null)
		{
			throw new UnsupportedOperationException("Registry " + this.registryKey + " does not support tags");
		}

		org.bukkit.Tag<?> sourceTag = tagRegistry.getTags().get(NamespacedKey.fromString(tagKey.key().asString()));
		if (sourceTag == null)
		{
			throw new NoSuchElementException("No tag " + tagKey + " in " + this);
		}
		return createTag(tagKey, sourceTag);
	}

	@Override
	public Collection<Tag<T>> getTags()
	{
		TagRegistry tagRegistry = getTagRegistry();
		if (tagRegistry == null)
		{
			throw new UnsupportedOperationException("Registry " + this.registryKey + " does not support tags");
		}

		if (this.tags == null)
		{
			this.tags = tagRegistry.getTags().entrySet().stream()
					.map(entry -> createTag(
							TagKey.create(this.registryKey, Key.key(entry.getKey().getNamespace(), entry.getKey().getKey())),
							entry.getValue()))
					.toList();
		}
		return this.tags;
	}

	private Tag<T> createTag(TagKey<T> tagKey, org.bukkit.Tag<?> sourceTag)
	{
		Collection<T> values = sourceTag.getValues().stream()
				.map(value -> this.getOrThrow(value.getKey()))
				.toList();
		return new TagMock<>(tagKey, values);
	}

	@Override
	public @NotNull T getOrThrow(@NotNull NamespacedKey namespacedKey)
	{
		Preconditions.checkNotNull(namespacedKey);
		loadIfEmpty();
		T value = this.keyedMap.get(namespacedKey);
		if (value == null)
		{
			throw new java.util.NoSuchElementException("No value for " + namespacedKey + " in " + this);
		}
		return value;
	}

	@Override
	public @NotNull Stream<T> stream()
	{
		loadIfEmpty();
		return keyedMap.values().stream();
	}

	@Override
	public @NotNull Stream<NamespacedKey> keyStream()
	{
		loadIfEmpty();
		return keyedMap.keySet().stream();
	}

	@NotNull
	@Override
	public Iterator<T> iterator()
	{
		loadIfEmpty();
		return keyedMap.values().iterator();
	}

	@Override
	public int size()
	{
		loadIfEmpty();
		return keyedMap.size();
	}

	private void loadIfEmpty()
	{
		if (loaded || !keyedMap.isEmpty())
		{
			return;
		}
		try
		{
			for (JsonElement structureJSONElement : keyedData)
			{
				JsonObject structureJSONObject = structureJSONElement.getAsJsonObject();
				T tObject = constructor.apply(structureJSONObject);

				/*
				 * putIfAbsent fixes the edge case scenario where the constructor initializes class loading of the keyed object.
				 * During this initialization, the loadIfEmpty method might be triggered again, leading to potential duplicate
				 * instances of each keyed object. By using putIfAbsent, we ensure that only one instance of each keyed object
				 * is added to the map, preventing duplicates.
				 */
				keyedMap.putIfAbsent(tObject.getKey(), tObject);
			}
			loaded = true;
			keyedData = null;
		} catch (ExceptionInInitializerError e)
		{
			throw new IncompatiblePaperVersionException(e);
		}
	}

	private TagRegistry getTagRegistry()
	{
		return TagRegistry.getByRegistryKey(this.registryKey);
	}

}
