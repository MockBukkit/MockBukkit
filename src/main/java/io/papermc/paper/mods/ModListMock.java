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
 * Mock implementation of a {@link ModList}.
 */
@NullMarked
@SuppressWarnings("UnstableApiUsage")
public class ModListMock implements ModList
{

	private final Map<Key, ClientMod> mods = new LinkedHashMap<>();

	/**
	 * Constructs a new empty {@link ModListMock}.
	 */
	public ModListMock()
	{
	}

	/**
	 * Constructs a new {@link ModListMock} with the given mods.
	 *
	 * @param mods The mods sent by the client.
	 */
	public ModListMock(Collection<? extends ClientMod> mods)
	{
		for (ClientMod mod : Preconditions.checkNotNull(mods, "mods cannot be null"))
		{
			this.addMod(mod);
		}
	}

	/**
	 * Adds a mod to this list.
	 *
	 * @param mod The mod to add.
	 */
	public void addMod(ClientMod mod)
	{
		Preconditions.checkNotNull(mod, "mod cannot be null");
		this.mods.put(mod.key(), mod);
	}

	/**
	 * Removes a mod from this list.
	 *
	 * @param key The key of the mod to remove.
	 */
	public void removeMod(Key key)
	{
		Preconditions.checkNotNull(key, "key cannot be null");
		this.mods.remove(key);
	}

	@Override
	public @Unmodifiable Collection<? extends ClientMod> mods()
	{
		return Collections.unmodifiableCollection(this.mods.values());
	}

	@Override
	public @Nullable ClientMod mod(Key key)
	{
		Preconditions.checkNotNull(key, "key cannot be null");
		return this.mods.get(key);
	}

}
