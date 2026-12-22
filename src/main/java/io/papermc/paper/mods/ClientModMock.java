package io.papermc.paper.mods;

import com.google.common.base.Preconditions;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Mock implementation of a {@link ClientMod}.
 */
@NullMarked
@SuppressWarnings("UnstableApiUsage")
public class ClientModMock implements ClientMod
{

	private final Key key;
	private final Map<Key, ModProperty> properties = new LinkedHashMap<>();

	/**
	 * Constructs a new {@link ClientModMock} with no properties.
	 *
	 * @param key The key of the mod.
	 */
	public ClientModMock(Key key)
	{
		this(key, Collections.emptyList());
	}

	/**
	 * Constructs a new {@link ClientModMock} with the given properties.
	 *
	 * @param key        The key of the mod.
	 * @param properties The properties of the mod.
	 */
	public ClientModMock(Key key, Collection<? extends ModProperty> properties)
	{
		this.key = Preconditions.checkNotNull(key, "key cannot be null");
		for (ModProperty property : Preconditions.checkNotNull(properties, "properties cannot be null"))
		{
			this.addProperty(property);
		}
	}

	/**
	 * Adds a property to this mod.
	 *
	 * @param property The property to add.
	 */
	public void addProperty(ModProperty property)
	{
		Preconditions.checkNotNull(property, "property cannot be null");
		this.properties.put(property.key(), property);
	}

	/**
	 * Removes a property from this mod.
	 *
	 * @param key The key of the property to remove.
	 */
	public void removeProperty(Key key)
	{
		Preconditions.checkNotNull(key, "key cannot be null");
		this.properties.remove(key);
	}

	@Override
	public Key key()
	{
		return this.key;
	}

	@Override
	public @Unmodifiable Collection<? extends ModProperty> properties()
	{
		return Collections.unmodifiableCollection(this.properties.values());
	}

	@Override
	public @Nullable ModProperty property(Key key)
	{
		Preconditions.checkNotNull(key, "key cannot be null");
		return this.properties.get(key);
	}

}
