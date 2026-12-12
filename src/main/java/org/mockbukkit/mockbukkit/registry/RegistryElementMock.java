package org.mockbukkit.mockbukkit.registry;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryElement;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Keyed;
import org.bukkit.Registry;
import org.jspecify.annotations.NullMarked;

import java.util.Objects;
import java.util.function.Supplier;

@NullMarked
@SuppressWarnings("UnstableApiUsage")
public interface RegistryElementMock<T> extends RegistryElement<T>
{

	@Override
	default boolean is(TypedKey<T> type)
	{
		return RegistryElementMock.is(type, getCurrentKey());
	}

	@Override
	default boolean is(Key type)
	{
		return RegistryElementMock.is(type, getCurrentKey());
	}

	@Override
	default boolean is(TagKey<T> type)
	{
		return RegistryElementMock.is(type, getCurrentKey());
	}

	private Supplier<Key> getCurrentKey()
	{
		if (this instanceof Keyed keyed)
		{
			return keyed::key;
		}

		throw new IllegalStateException("Cannot get current key from RegistryElement");
	}

	/**
	 * Checks whether the key provided by the supplier matches the given typed key.
	 *
	 * @param <T>                the value type of the key
	 * @param type               the expected typed key; must not be null
	 * @param currentKeySupplier the supplier providing the current key to check; must not be null
	 * @return {@code true} if the supplied key equals the underlying key of {@code type}, {@code false} otherwise
	 * @throws NullPointerException if {@code type} or {@code currentKeySupplier} is null
	 */
	public static <T> boolean is(TypedKey<T> type, Supplier<Key> currentKeySupplier)
	{
		Preconditions.checkNotNull(type, "Expected typed key must not be null");
		Preconditions.checkNotNull(currentKeySupplier, "Current key supplier must not be null");
		return is(type.key(), currentKeySupplier);
	}

	/**
	 * Checks whether the key provided by the supplier matches the given key.
	 *
	 * @param type               the expected key; must not be null
	 * @param currentKeySupplier the supplier providing the current key to check; must not be null
	 * @return {@code true} if the supplied key equals {@code type}, {@code false} otherwise
	 * @throws NullPointerException if {@code type} or {@code currentKeySupplier} is null
	 */
	public static boolean is(Key type, Supplier<Key> currentKeySupplier)
	{
		Preconditions.checkNotNull(type, "Expected key must not be null");
		Preconditions.checkNotNull(currentKeySupplier, "Current key supplier must not be null");
		return Objects.equals(currentKeySupplier.get(), type);
	}

	/**
	 * Checks whether the key provided by the supplier belongs to the given tag.
	 *
	 * @param <T>                the registry type of the tag
	 * @param type               the expected tag key; must not be null
	 * @param currentKeySupplier the supplier providing the current key to check; must not be null
	 * @return {@code true} if the supplied key belongs to the tag, {@code false} otherwise
	 * @throws NullPointerException if {@code type} or {@code currentKeySupplier} is null
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public static <T> boolean is(TagKey<T> type, Supplier<Key> currentKeySupplier)
	{
		Preconditions.checkNotNull(type, "Expected tag key must not be null");
		Preconditions.checkNotNull(currentKeySupplier, "Current key supplier must not be null");
		Key currentKey = currentKeySupplier.get();
		Registry registry = RegistryAccess.registryAccess().getRegistry((RegistryKey) type.registryKey());
		return registry.hasTag(type) && registry.getTag(type).contains(type.registryKey().typedKey(currentKey));
	}

}
