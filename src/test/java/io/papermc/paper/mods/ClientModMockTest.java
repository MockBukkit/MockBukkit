package io.papermc.paper.mods;

import net.kyori.adventure.key.Key;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientModMockTest
{

	private static final Key MOD_KEY = Key.key("test", "mod");
	private static final Key PROPERTY_KEY = Key.key("test", "property");
	@SuppressWarnings("UnstableApiUsage")
	private static final ModProperty PROPERTY = new ModPropertyMock(PROPERTY_KEY, "value");

	@Test
	void constructor_OnlyKey_HasNoProperties()
	{
		ClientModMock mod = new ClientModMock(MOD_KEY);

		assertEquals(MOD_KEY, mod.key());
		assertTrue(mod.properties().isEmpty());
		assertNull(mod.property(PROPERTY_KEY));
	}

	@Test
	void constructor_WithProperties_ContainsProperties()
	{
		ClientModMock mod = new ClientModMock(MOD_KEY, List.of(PROPERTY));

		assertEquals(MOD_KEY, mod.key());
		assertEquals(1, mod.properties().size());
		assertSame(PROPERTY, mod.property(PROPERTY_KEY));
	}

	@Test
	void properties_ReturnedCollectionIsUnmodifiable()
	{
		ClientModMock mod = new ClientModMock(MOD_KEY, List.of(PROPERTY));
		Collection<? extends ModProperty> properties = mod.properties();

		assertThrows(UnsupportedOperationException.class, () -> properties.iterator().remove());
	}

	@Test
	void addProperty_NullProperty_ThrowsException()
	{
		ClientModMock mod = new ClientModMock(MOD_KEY);

		NullPointerException exception = assertThrows(NullPointerException.class, () -> mod.addProperty(null));
		assertEquals("property cannot be null", exception.getMessage());
	}

	@Test
	void removeProperty_ExistingProperty_RemovesProperty()
	{
		ClientModMock mod = new ClientModMock(MOD_KEY, List.of(PROPERTY));

		mod.removeProperty(PROPERTY_KEY);

		assertTrue(mod.properties().isEmpty());
		assertNull(mod.property(PROPERTY_KEY));
	}

	@Test
	void property_NullKey_ThrowsException()
	{
		ClientModMock mod = new ClientModMock(MOD_KEY);

		NullPointerException exception = assertThrows(NullPointerException.class, () -> mod.property(null));
		assertEquals("key cannot be null", exception.getMessage());
	}

}
