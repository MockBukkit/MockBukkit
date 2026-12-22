package io.papermc.paper.mods;

import net.kyori.adventure.key.Key;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ModPropertyMockTest
{

	private static final Key KEY = Key.key("test", "property");

	@Test
	void constructor_ValidValues_StoresValues()
	{
		ModPropertyMock property = new ModPropertyMock(KEY, "value");

		assertEquals(KEY, property.key());
		assertEquals("value", property.value());
	}

	@Test
	void constructor_NullKey_ThrowsException()
	{
		NullPointerException exception = assertThrows(NullPointerException.class, () -> new ModPropertyMock(null, "value"));
		assertEquals("key cannot be null", exception.getMessage());
	}

	@Test
	void constructor_NullValue_ThrowsException()
	{
		NullPointerException exception = assertThrows(NullPointerException.class, () -> new ModPropertyMock(KEY, null));
		assertEquals("value cannot be null", exception.getMessage());
	}

}
