package org.mockbukkit.mockbukkit.registry.tag;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.tag.Tag;
import io.papermc.paper.registry.tag.TagKey;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.jspecify.annotations.NullMarked;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

@NullMarked
@SuppressWarnings("UnstableApiUsage")
public class TagMock<T extends Keyed> implements Tag<T>, org.bukkit.Tag<T>
{

	private final TagKey<T> tagKey;
	private final Set<T> values;
	private final RegistryKeySet<T> keySet;

	public TagMock(TagKey<T> tagKey, Collection<T> values)
	{
		this.tagKey = Preconditions.checkNotNull(tagKey, "tagKey");
		this.values = Set.copyOf(Preconditions.checkNotNull(values, "values"));
		this.keySet = RegistrySet.keySetFromValues(tagKey.registryKey(), this.values);
	}

	@Override
	public TagKey<T> tagKey()
	{
		return this.tagKey;
	}

	@Override
	public boolean isTagged(T item)
	{
		return this.values.contains(item);
	}

	@Override
	public Set<T> getValues()
	{
		return this.values;
	}

	@Override
	public NamespacedKey getKey()
	{
		return new NamespacedKey(this.tagKey.key().namespace(), this.tagKey.key().value());
	}

	@Override
	public Collection<TypedKey<T>> values()
	{
		return this.keySet.values();
	}

	@Override
	public Collection<T> resolve()
	{
		return this.values;
	}

	@Override
	public boolean contains(TypedKey<T> key)
	{
		return this.keySet.contains(key);
	}

	@Override
	public RegistryKey<T> registryKey()
	{
		return this.tagKey.registryKey();
	}

	@Override
	public int size()
	{
		return this.values.size();
	}

	@Override
	public Iterator<TypedKey<T>> iterator()
	{
		return this.keySet.iterator();
	}

}
