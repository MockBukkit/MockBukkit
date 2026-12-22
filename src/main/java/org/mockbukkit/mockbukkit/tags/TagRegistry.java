package org.mockbukkit.mockbukkit.tags;

import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Fluid;
import org.bukkit.GameEvent;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.EntityType;
import org.bukkit.tag.DamageTypeTags;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * An enum for all the different {@link Material} {@link Tag} registries.
 *
 * @author TheBusyBiscuit
 */
@SuppressWarnings("UnstableApiUsage")
public enum TagRegistry
{
	/**
	 * The blocks registry
	 */
	BLOCKS(Tag.REGISTRY_BLOCKS, RegistryKey.BLOCK, Material.class),

	/**
	 * The items registry
	 */
	ITEMS(Tag.REGISTRY_ITEMS, RegistryKey.ITEM, Material.class),

	/**
	 * The fluids;
	 */
	FLUIDS(Tag.REGISTRY_FLUIDS, RegistryKey.FLUID, Fluid.class),

	/**
	 * The game events;
	 */
	GAME_EVENTS(Tag.REGISTRY_GAME_EVENTS, RegistryKey.GAME_EVENT, GameEvent.class),

	/**
	 * The entity types;
	 */
	ENTITY_TYPES(Tag.REGISTRY_ENTITY_TYPES, RegistryKey.ENTITY_TYPE, EntityType.class),

	/**
	 * The damage types;
	 */
	DAMAGE_TYPES(DamageTypeTags.REGISTRY_DAMAGE_TYPES, RegistryKey.DAMAGE_TYPE, DamageType.class);

	/**
	 * Finds the tag registry associated with a Paper registry key.
	 *
	 * @param registryKey the Paper registry key
	 * @return the matching tag registry, or {@code null} if there is none
	 */
	@Nullable
	public static TagRegistry getByRegistryKey(@NotNull RegistryKey<?> registryKey)
	{
		return REGISTRIES_BY_KEY.get(Objects.requireNonNull(registryKey, "registryKey"));
	}

	/**
	 * @return the Paper registry key associated with this tag registry
	 */
	@NotNull
	public RegistryKey<?> getTagRegistryKey()
	{
		return this.registryKey;
	}

	private static final Map<RegistryKey<?>, TagRegistry> REGISTRIES_BY_KEY = createRegistryKeyMap();

	private final Map<NamespacedKey, Tag<?>> tags = new HashMap<>();
	private final String registryName;
	private final RegistryKey<?> registryKey;
	private final Class<?> tagType;

	TagRegistry(@NotNull String registryName, @NotNull RegistryKey<?> registryKey, @NotNull Class<?> tagType)
	{
		this.registryName = registryName;
		this.registryKey = registryKey;
		this.tagType = tagType;
	}

	/**
	 * @return The name of the registry.
	 */
	@NotNull
	public final String getRegistry()
	{
		return this.registryName;
	}

	/**
	 * @return The tag tpe.
	 */
	@NotNull
	public Class<?> getTagType()
	{
		return tagType;
	}

	/**
	 * @return A map of all tags.
	 */
	@NotNull
	public final Map<NamespacedKey, Tag<?>> getTags()
	{
		return this.tags;
	}

	/**
	 * @return Whether the tags are empty.
	 */
	public boolean isEmpty()
	{
		return this.tags.isEmpty();
	}

	private static Map<RegistryKey<?>, TagRegistry> createRegistryKeyMap()
	{
		Map<RegistryKey<?>, TagRegistry> registries = new HashMap<>();
		for (TagRegistry registry : values())
		{
			TagRegistry previous = registries.put(registry.registryKey, registry);
			if (previous != null)
			{
				throw new IllegalStateException("Multiple tag registries registered for " + registry.registryKey);
			}
		}
		return Map.copyOf(registries);
	}

}
