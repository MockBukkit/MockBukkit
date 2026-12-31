package org.mockbukkit.mockbukkit.entity.variant;

import com.google.common.base.Preconditions;
import com.google.gson.JsonObject;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Chicken;
import org.jetbrains.annotations.NotNull;
import org.mockbukkit.mockbukkit.registry.RegistryElementMock;

public class ChickenVariantMock implements Chicken.Variant, RegistryElementMock<Chicken.Variant>
{

	public static ChickenVariantMock from(JsonObject jsonObject)
	{
		NamespacedKey key = NamespacedKey.fromString(jsonObject.get("key").getAsString());
		Preconditions.checkNotNull(key, "Key cannot be null");
		return new ChickenVariantMock(key);
	}

	private final NamespacedKey key;

	public ChickenVariantMock(@NotNull NamespacedKey key)
	{
		this.key = Preconditions.checkNotNull(key, "The key cannot be null");
	}

	@Override
	public @NotNull NamespacedKey getKey()
	{
		return this.key;
	}

}
