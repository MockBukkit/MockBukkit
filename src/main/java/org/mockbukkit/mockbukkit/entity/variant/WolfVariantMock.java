package org.mockbukkit.mockbukkit.entity.variant;

import com.google.gson.JsonObject;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Wolf;
import org.jspecify.annotations.NullMarked;
import org.mockbukkit.mockbukkit.registry.RegistryElementMock;

@NullMarked
public class WolfVariantMock implements Wolf.Variant, RegistryElementMock<Wolf.Variant>
{

	private final NamespacedKey namespacedKey;

	private WolfVariantMock(NamespacedKey namespacedKey)
	{
		this.namespacedKey = namespacedKey;
	}

	public static WolfVariantMock from(JsonObject jsonObject)
	{
		return new WolfVariantMock(NamespacedKey.fromString(jsonObject.get("key").getAsString()));
	}

	@Override
	public NamespacedKey getKey()
	{
		return namespacedKey;
	}

}
