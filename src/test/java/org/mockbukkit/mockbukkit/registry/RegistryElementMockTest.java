package org.mockbukkit.mockbukkit.registry;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemType;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkitExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockBukkitExtension.class)
class RegistryElementMockTest
{

	private static final Key DIAMOND_KEY = Key.key("minecraft", "diamond");
	private static final Key EMERALD_KEY = Key.key("minecraft", "emerald");
	private static final Key DIAMOND_SWORD_KEY = Key.key("minecraft", "diamond_sword");

	@Nested
	class KeyOverloadTests
	{

		@Test
		void returnsTrueWhenKeysMatch()
		{
			assertTrue(RegistryElementMock.is(DIAMOND_KEY, () -> Key.key("minecraft", "diamond")));
		}

		@Test
		void returnsFalseWhenKeysDiffer()
		{
			assertFalse(RegistryElementMock.is(DIAMOND_KEY, () -> EMERALD_KEY));
		}

		@Test
		void returnsFalseWhenSupplierReturnsNull()
		{
			assertFalse(RegistryElementMock.is(DIAMOND_KEY, () -> null));
		}

		@Test
		void throwsWhenExpectedKeyIsNull()
		{
			NullPointerException exception = assertThrows(
					NullPointerException.class,
					() -> RegistryElementMock.is((Key) null, () -> DIAMOND_KEY)
			);
			assertEquals("Expected key must not be null", exception.getMessage());
		}

		@Test
		void throwsWhenSupplierIsNull()
		{
			NullPointerException exception = assertThrows(
					NullPointerException.class,
					() -> RegistryElementMock.is(DIAMOND_KEY, null)
			);
			assertEquals("Current key supplier must not be null", exception.getMessage());
		}
	}

	@Nested
	class TypedKeyOverloadTests
	{

		private final TypedKey<ItemType> diamondTypedKey = TypedKey.create(RegistryKey.ITEM, DIAMOND_KEY);

		@Test
		void returnsTrueWhenTypedKeyMatches()
		{
			assertTrue(RegistryElementMock.is(diamondTypedKey, () -> DIAMOND_KEY));
		}

		@Test
		void returnsFalseWhenTypedKeyDiffers()
		{
			assertFalse(RegistryElementMock.is(diamondTypedKey, () -> EMERALD_KEY));
		}

		@Test
		void returnsFalseWhenSupplierReturnsNull()
		{
			assertFalse(RegistryElementMock.is(diamondTypedKey, () -> null));
		}

		@Test
		void throwsWhenTypedKeyIsNull()
		{
			NullPointerException exception = assertThrows(
					NullPointerException.class,
					() -> RegistryElementMock.is((TypedKey<?>) null, () -> DIAMOND_KEY)
			);
			assertEquals("Expected typed key must not be null", exception.getMessage());
		}

		@Test
		void throwsWhenSupplierIsNull()
		{
			NullPointerException exception = assertThrows(
					NullPointerException.class,
					() -> RegistryElementMock.is(diamondTypedKey, null)
			);
			assertEquals("Current key supplier must not be null", exception.getMessage());
		}
	}

	@Nested
	class TagKeyOverloadTests
	{

		private final TagKey<ItemType> swordsTagKey = TagKey.create(RegistryKey.ITEM, Key.key("minecraft", "swords"));
		private final TagKey<ItemType> diamondSwordTagKey = TagKey.create(RegistryKey.ITEM, DIAMOND_SWORD_KEY);
		private final TagKey<ItemType> boatsTagKey = TagKey.create(RegistryKey.ITEM, Key.key("minecraft", "boats"));

		@Test
		void returnsTrueWhenElementBelongsToTag()
		{
			assertTrue(diamondSword().is(swordsTagKey));
		}

		@Test
		void returnsFalseWhenTagKeyMatchesElementKey()
		{
			assertFalse(diamondSword().is(diamondSwordTagKey));
		}

		@Test
		void returnsFalseWhenElementDoesNotBelongToTag()
		{
			assertFalse(diamondSword().is(boatsTagKey));
		}

		@Test
		void returnsFalseWhenSupplierReturnsNull()
		{
			assertFalse(RegistryElementMock.is(swordsTagKey, () -> null));
		}

		@Test
		void throwsWhenTagKeyIsNull()
		{
			NullPointerException exception = assertThrows(
					NullPointerException.class,
					() -> RegistryElementMock.is((TagKey<?>) null, () -> DIAMOND_SWORD_KEY)
			);
			assertEquals("Expected tag key must not be null", exception.getMessage());
		}

		@Test
		void throwsWhenSupplierIsNull()
		{
			NullPointerException exception = assertThrows(
					NullPointerException.class,
					() -> RegistryElementMock.is(swordsTagKey, null)
			);
			assertEquals("Current key supplier must not be null", exception.getMessage());
		}

		private ItemType diamondSword()
		{
			return RegistryAccess.registryAccess().getRegistry(RegistryKey.ITEM).getOrThrow(NamespacedKey.minecraft("diamond_sword"));
		}
	}

}
