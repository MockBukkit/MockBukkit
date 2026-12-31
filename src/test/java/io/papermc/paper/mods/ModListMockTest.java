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

class ModListMockTest
{

	private static final Key MOD_KEY = Key.key("test", "mod");
	@SuppressWarnings("UnstableApiUsage")
	private static final ClientMod MOD = new ClientModMock(MOD_KEY);

	@Test
	void constructor_Empty_HasNoMods()
	{
		ModListMock modList = new ModListMock();

		assertTrue(modList.mods().isEmpty());
		assertNull(modList.mod(MOD_KEY));
	}

	@Test
	void constructor_WithMods_ContainsMods()
	{
		ModListMock modList = new ModListMock(List.of(MOD));

		assertEquals(1, modList.mods().size());
		assertSame(MOD, modList.mod(MOD_KEY));
	}

	@Test
	void mods_ReturnedCollectionIsUnmodifiable()
	{
		ModListMock modList = new ModListMock(List.of(MOD));
		Collection<? extends ClientMod> mods = modList.mods();

		assertThrows(UnsupportedOperationException.class, () -> mods.iterator().remove());
	}

	@Test
	void addMod_NullMod_ThrowsException()
	{
		ModListMock modList = new ModListMock();

		NullPointerException exception = assertThrows(NullPointerException.class, () -> modList.addMod(null));
		assertEquals("mod cannot be null", exception.getMessage());
	}

	@Test
	void removeMod_ExistingMod_RemovesMod()
	{
		ModListMock modList = new ModListMock(List.of(MOD));

		modList.removeMod(MOD_KEY);

		assertTrue(modList.mods().isEmpty());
		assertNull(modList.mod(MOD_KEY));
	}

	@Test
	void mod_NullKey_ThrowsException()
	{
		ModListMock modList = new ModListMock();

		NullPointerException exception = assertThrows(NullPointerException.class, () -> modList.mod(null));
		assertEquals("key cannot be null", exception.getMessage());
	}

}
