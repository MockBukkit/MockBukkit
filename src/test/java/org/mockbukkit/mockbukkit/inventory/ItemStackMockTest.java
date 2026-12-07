package org.mockbukkit.mockbukkit.inventory;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.papermc.paper.datacomponent.DataComponentTypes;

import io.papermc.paper.persistence.PersistentDataContainerView;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.inventory.meta.BlockDataMeta;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.MusicInstrumentMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionType;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.MockBukkitExtension;
import org.mockbukkit.mockbukkit.exception.UnimplementedOperationException;
import org.mockbukkit.mockbukkit.inventory.meta.ArmorMetaMock;
import org.mockbukkit.mockbukkit.profile.PlayerProfileMock;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockBukkitExtension.class)
class ItemStackMockTest
{

	private static final Pattern CLASS_NAME_RE = Pattern.compile("([a-zA-Z\\d_]*$)");

	@ParameterizedTest
	@MethodSource("getSetTypeStream")
	void setTypeTest(JsonElement jsonElement)
	{
		JsonObject jsonObject = jsonElement.getAsJsonObject();
		JsonObject expected = jsonObject.getAsJsonObject("result");
		try
		{
			Material material = Registry.MATERIAL.get(NamespacedKey.fromString(jsonObject.get("key").getAsString()));
			ItemStack itemStack = new ItemStack(Material.DIAMOND_CHESTPLATE);
			itemStack.setType(material);
			String itemTypeString = itemStack.getType().key().asString();
			assertEquals(expected.get("material").getAsString(), itemTypeString);
			boolean actualHasMeta = itemStack.getItemMeta() != null;
			assertEquals(expected.has("meta"), actualHasMeta);

			if (actualHasMeta)
			{
				List<? extends Class<?>> itemMetas = expected.get("meta").getAsJsonArray().asList().stream()
						.map(JsonElement::getAsString)
						.map(className ->
						{
							try
							{
								return Class.forName(className);
							}
							catch (ClassNotFoundException e)
							{
								throw new RuntimeException(e);
							}
						})
						.filter(clazz -> !clazz.equals(BlockDataMeta.class) && !clazz.equals(MusicInstrumentMeta.class))
						.toList();
				ItemMeta itemMeta = itemStack.getItemMeta();
				List<? extends Class<?>> classOptional = itemMetas.stream().filter(clazz -> !clazz.isAssignableFrom(itemMeta.getClass())).toList();
				assertTrue(classOptional.isEmpty(), "Could not find meta for classes: " + classOptional);

				ItemMeta factoryMeta = Bukkit.getItemFactory().getItemMeta(material);
				List<? extends Class<?>> classOptionalFactory = itemMetas.stream().filter(clazz -> !clazz.isAssignableFrom(factoryMeta.getClass())).toList();
				assertTrue(classOptionalFactory.isEmpty(), "Could not find meta for classes: " + classOptionalFactory);
			}
		}
		catch (UnimplementedOperationException ignored)
		{
		}
		catch (Exception e)
		{
			if (!expected.has("throws"))
			{
				e.printStackTrace();
			}
			assertTrue(expected.has("throws"), "No exception should be thrown");
			assertEquals(expected.get("throws").getAsString(), e.getClass().getName());
		}
	}

	@Nested
	class IsSimilar
	{

		@Test
		void givenDiferentMaterial()
		{
			var a = new ItemStack(Material.SAND);
			var b = new ItemStack(Material.DIAMOND);

			assertFalse(a.isSimilar(b));
		}

		@Test
		void givenSimilarMaterial()
		{
			ItemStack a = new ItemStack(Material.SAND);
			ItemStack b = new ItemStack(Material.SAND);

			assertTrue(a.isSimilar(b));
		}

		@Test
		void givenNull()
		{
			ItemStack a = new ItemStack(Material.SAND);

			assertFalse(a.isSimilar(null));
		}

		@Test
		void givenSimilarMaterialWithDiferentMeta()
		{
			// create an item with a custom item meta (changed display name)
			ItemStack customItemStack = new ItemStack(Material.STONE);
			ItemMeta customItemMeta = customItemStack.getItemMeta();
			customItemMeta.displayName(Component.text("Hello World"));
			customItemStack.setItemMeta(customItemMeta);

			// assert that the item meta is really changed
			assertEquals(Component.text("Hello World"), customItemStack.getItemMeta().displayName());

			// create an item stack with the same item type
			ItemStack itemStack = new ItemStack(Material.STONE);

			assertFalse(customItemStack.isSimilar(itemStack));
		}

		@Test
		void givenSimilarMaterialWithSameMeta()
		{
			// create an item with a custom item meta (changed display name)
			ItemStack customItemStack = new ItemStack(Material.STONE);
			ItemMeta customItemMeta = customItemStack.getItemMeta();
			customItemMeta.displayName(Component.text("Hello World"));
			customItemStack.setItemMeta(customItemMeta);

			// create an item stack with the same item type
			ItemStack itemStack = new ItemStack(Material.STONE);
			ItemMeta itemStackMeta = customItemStack.getItemMeta();
			itemStackMeta.displayName(Component.text("Hello World"));
			itemStack.setItemMeta(itemStackMeta);

			assertTrue(customItemStack.isSimilar(itemStack));
		}

	}

	@Test
	void equals()
	{
		ItemStack itemStack = new ItemStack(Material.DIAMOND);
		ItemStack cloned = itemStack.clone();
		assertEquals(itemStack.hashCode(), cloned.hashCode());
		assertEquals(itemStack, cloned);
	}

	@Test
	void equals_changedLore()
	{
		ItemStack itemStack = new ItemStack(Material.DIAMOND);
		itemStack.setLore(List.of("Hello", "world!"));
		ItemStack cloned = itemStack.clone();
		assertEquals(itemStack.hashCode(), cloned.hashCode());
		assertEquals(itemStack, cloned);
	}

	@Test
	void equals_changedDurability()
	{
		ItemStack itemStack = new ItemStack(Material.DIAMOND);
		itemStack.setDurability((short) 10);
		ItemStack cloned = itemStack.clone();
		assertEquals(itemStack.hashCode(), cloned.hashCode());
		assertEquals(itemStack, cloned);
	}

	@Test
	void equals_ChangedMeta()
	{
		ItemStack itemStack = new ItemStack(Material.DIAMOND);
		ItemStack cloned = itemStack.clone();
		cloned.setItemMeta(new ArmorMetaMock());
		assertEquals(itemStack.hashCode(), cloned.hashCode());
		assertEquals(itemStack, cloned);
	}

	@Test
	void equals_changedEnchantments()
	{
		ItemStack itemStack = new ItemStack(Material.TRIDENT);
		itemStack.addEnchantment(Enchantment.CHANNELING, 1);
		ItemStack cloned = itemStack.clone();
		assertEquals(itemStack.hashCode(), cloned.hashCode());
		assertEquals(itemStack, cloned);
	}

	@Test
	void notEquals_changedDurability_weirdEdgeCase()
	{
		ItemStack itemStack = new ItemStack(Material.DIAMOND_PICKAXE);
		ItemStack cloned = itemStack.clone();
		cloned.setDurability((short) 10);
		assertNotEquals(itemStack, cloned);
	}

	@Test
	void equals_changedDurability_weirdEdgeCase()
	{
		ItemStack itemStack = new ItemStack(Material.DIAMOND);
		ItemStack cloned = itemStack.clone();
		cloned.setDurability((short) 10);
		itemStack.setDurability((short) 0);
		assertEquals(itemStack.getDurability(), cloned.getDurability());
		assertEquals(itemStack, cloned);
	}

	@Test
	void notEquals_changedDurability()
	{
		ItemStack itemStack = new ItemStack(Material.DIAMOND_CHESTPLATE);
		ItemStack cloned = itemStack.clone();
		cloned.setDurability((short) 10);
		assertNotEquals(itemStack.getDurability(), cloned.getDurability());
		assertNotEquals(itemStack, cloned);
	}

	@Test
	void notEquals_changedLore()
	{
		ItemStack itemStack = new ItemStack(Material.DIAMOND);
		ItemStack cloned = itemStack.clone();
		cloned.setLore(List.of("Hello", "world!"));
		assertNotEquals(itemStack, cloned);
	}

	@Test
	void notEquals_changedEnchantment()
	{
		ItemStack itemStack = new ItemStack(Material.TRIDENT);
		ItemStack cloned = itemStack.clone();
		cloned.addEnchantment(Enchantment.CHANNELING, 1);
		assertNotEquals(itemStack, cloned);
	}

	@Test
	void setLore_delegatesToMeta()
	{
		ItemStack itemStack = new ItemStack(Material.DIAMOND);
		itemStack.setLore(List.of("Hello", "world!"));
		assertEquals("Hello", itemStack.getItemMeta().getLore().get(0));
	}

	@Test
	void getLore_isCopied()
	{
		ItemStack itemStack = new ItemStack(Material.DIAMOND_CHESTPLATE);
		List<String> lore = List.of("Hello", "world!");
		itemStack.setLore(lore);
		assertNotSame(lore, itemStack.getLore());
		assertEquals(lore, itemStack.getLore());
	}

	@Test
	void setLore_copiedInternally()
	{
		ItemStack itemStack = new ItemStack(Material.DIAMOND_CHESTPLATE);
		List<String> lore = new ArrayList<>(List.of("Hello", "world!"));
		itemStack.setLore(lore);
		lore.set(0, "Goodbye");
		assertNotEquals(lore, itemStack.getLore());
	}

	@Test
	void maxStackSize_updatesOnMetadataChange()
	{
		ItemStack stack = new ItemStack(Material.STICK, 65);
		ItemMeta meta = stack.getItemMeta();
		meta.setMaxStackSize(99);
		stack.setItemMeta(meta);
		assertEquals(99, stack.getMaxStackSize());
	}

	@Test
	void maxStackSize_defaultValue()
	{
		ItemStack stack = new ItemStack(Material.STICK, 64);
		assertEquals(64, stack.getMaxStackSize());
	}

	private Class<? extends ItemMeta> getMetaInterface(Class<?> aClass)
	{
		Class<?>[] interfaces = aClass.getInterfaces();
		for (Class<?> anInterface : interfaces)
		{
			if (ItemMeta.class.isAssignableFrom(anInterface))
			{
				return (Class<? extends ItemMeta>) anInterface;
			}
		}
		throw new IllegalArgumentException("Expected a class extending the item meta interface");
	}

	static Stream<JsonElement> getSetTypeStream() throws IOException
	{
		try (InputStream inputStream = MockBukkit.class.getResourceAsStream("/itemstack/setType.json"))
		{
			return JsonParser.parseReader(new InputStreamReader(inputStream)).getAsJsonArray().asList().stream();
		}
	}

	@Test
	void getEnchantments_GivenDefaultValue()
	{
		ItemStackMock itemStack = new ItemStackMock(Material.DIAMOND_PICKAXE);
		Map<Enchantment, Integer> actual = itemStack.getEnchantments();
		assertNotNull(actual);
		assertTrue(actual.isEmpty());
	}

	@Test
	void getEnchantments_GivenCustomEnchantment()
	{
		ItemStackMock itemStack = new ItemStackMock(Material.DIAMOND_PICKAXE);
		itemStack.addEnchantment(Enchantment.EFFICIENCY, 5);

		Map<Enchantment, Integer> actual = itemStack.getEnchantments();
		assertNotNull(actual);
		assertEquals(1, actual.size());
		assertEquals(5, actual.get(Enchantment.EFFICIENCY));
	}

	@Test
	void getEnchantmentLevel_GivenDefaultValue()
	{
		ItemStackMock itemStack = new ItemStackMock(Material.DIAMOND_PICKAXE);

		int level = itemStack.getEnchantmentLevel(Enchantment.EFFICIENCY);
		assertEquals(0, level);
	}

	@Test
	void getEnchantmentLevel_GivenCustomEnchantment()
	{
		ItemStackMock itemStack = new ItemStackMock(Material.DIAMOND_PICKAXE);
		itemStack.addEnchantment(Enchantment.EFFICIENCY, 5);

		int level = itemStack.getEnchantmentLevel(Enchantment.EFFICIENCY);
		assertEquals(5, level);
	}

	@Test
	void setItemMeta_IsCopy()
	{
		ItemStackMock itemStack = new ItemStackMock(Material.DIAMOND_PICKAXE);

		ItemMeta meta1 = itemStack.getItemMeta();
		meta1.setCustomModelData(0);

		itemStack.setItemMeta(meta1);

		ItemMeta meta2 = itemStack.getItemMeta();
		assertNotSame(meta1, meta2);
		assertEquals(meta1, meta2);

		meta1.setCustomModelData(42);
		ItemMeta meta3 = itemStack.getItemMeta();
		assertNotEquals(meta1, meta3);
	}

	@Test
	void getItemMeta_IsCopy()
	{
		ItemStackMock itemStack = new ItemStackMock(Material.DIAMOND_PICKAXE);

		ItemMeta meta1 = itemStack.getItemMeta();
		ItemMeta meta2 = itemStack.getItemMeta();

		assertNotSame(meta1, meta2);
		assertEquals(meta1, meta2);

		meta1.setCustomModelData(42);
		assertNotEquals(meta1, meta2);

		ItemMeta meta3 = itemStack.getItemMeta();
		assertNotEquals(meta1, meta3);
	}

	@Test
	void getItemMeta_DamageEmpty()
	{
		ItemStackMock itemStack = new ItemStackMock(Material.DIAMOND_PICKAXE);
		ItemMeta meta = itemStack.getItemMeta();

		assertInstanceOf(Damageable.class, meta);

		Damageable damageable = (Damageable) meta;
		assertEquals(itemStack.getDurability(), damageable.getDamage());
		assertFalse(damageable.hasDamage());
		assertFalse(damageable.hasDamageValue());
	}

	@Test
	void setDurability_ZeroMetaDamageEqual()
	{
		ItemStackMock itemStack = new ItemStackMock(Material.DIAMOND_PICKAXE);
		itemStack.setDurability((short) 0);
		ItemMeta meta = itemStack.getItemMeta();

		assertInstanceOf(Damageable.class, meta);
		Damageable damageable = (Damageable) meta;

		assertEquals(itemStack.getDurability(), damageable.getDamage());
		assertFalse(damageable.hasDamage());
		assertFalse(damageable.hasDamageValue());
	}

	@Test
	void setDurability_NonZeroMetaDamageEqual()
	{
		ItemStackMock itemStack = new ItemStackMock(Material.DIAMOND_PICKAXE);
		itemStack.setDurability((short) 1);
		ItemMeta meta = itemStack.getItemMeta();

		assertInstanceOf(Damageable.class, meta);
		Damageable damageable = (Damageable) meta;

		assertEquals(itemStack.getDurability(), damageable.getDamage());
		assertTrue(damageable.hasDamage());
		assertTrue(damageable.hasDamageValue());
	}

	@Test
	void setDamage_ZeroItemDurabilityEqual()
	{
		ItemStack base = new ItemStack(Material.DIAMOND_PICKAXE);
		ItemStack itemStack = new ItemStack(Material.DIAMOND_PICKAXE);
		ItemMeta meta = itemStack.getItemMeta();

		assertInstanceOf(Damageable.class, meta);
		Damageable damageable = (Damageable) meta;
		damageable.setDamage(0);

		assertFalse(damageable.hasDamage());
		assertTrue(damageable.hasDamageValue());

		itemStack.setItemMeta(meta);
		assertEquals(0, itemStack.getDurability());
		assertEquals(base, itemStack);

		// Check new meta has no damage value
		meta = itemStack.getItemMeta();
		assertInstanceOf(Damageable.class, meta);
		damageable = (Damageable) meta;

		assertEquals(0, damageable.getDamage());
		assertFalse(damageable.hasDamage());
		assertFalse(damageable.hasDamageValue());
	}

	@Test
	void setDamage_NonZeroItemDurabilityEqual()
	{
		ItemStack base = new ItemStack(Material.DIAMOND_PICKAXE);
		ItemStack itemStack = new ItemStack(Material.DIAMOND_PICKAXE);
		ItemMeta meta = itemStack.getItemMeta();

		assertInstanceOf(Damageable.class, meta);
		Damageable damageable = (Damageable) meta;
		damageable.setDamage(1);

		assertTrue(damageable.hasDamage());
		assertTrue(damageable.hasDamageValue());

		itemStack.setItemMeta(meta);
		assertEquals(1, itemStack.getDurability());
		assertNotEquals(base, itemStack);

		// Check new meta has damage value
		meta = itemStack.getItemMeta();
		assertInstanceOf(Damageable.class, meta);
		damageable = (Damageable) meta;

		assertEquals(1, itemStack.getDurability());
		assertTrue(damageable.hasDamage());
		assertTrue(damageable.hasDamageValue());
	}

	@Test
	void getDurability_OnAir()
	{
		ItemStackMock itemStack = new ItemStackMock(Material.AIR);
		ItemStack cloned = itemStack.clone();

		assertEquals(-1, itemStack.getDurability());
		assertEquals(itemStack.hashCode(), cloned.hashCode());

		itemStack.setDurability((short) 1);
		assertEquals(-1, itemStack.getDurability());
		assertEquals(itemStack.hashCode(), cloned.hashCode());
	}

	@Test
	void setType_ChangeDurability()
	{
		ItemStack base = new ItemStack(Material.DIAMOND);
		ItemStack itm = new ItemStack(Material.DIAMOND_PICKAXE);
		assertNotEquals(base, itm);

		itm.setDurability((short) 1);
		assertNotEquals(base, itm);

		itm.setType(Material.DIAMOND);
		assertEquals(0, itm.getDurability());
		assertEquals(base, itm);
	}

	@Test
	void setType_AirChangeDurability()
	{
		ItemStack base = new ItemStack(Material.DIAMOND_PICKAXE);
		ItemStack itm = new ItemStack(Material.DIAMOND_PICKAXE);

		itm.setDurability((short) 1);
		itm.setType(Material.AIR);
		itm.setType(Material.DIAMOND_PICKAXE);

		assertEquals(0, itm.getDurability());
		assertEquals(base, itm);
	}

	@Test
	void setType_DurabilityUnsetFromSetting()
	{
		ItemStack base = new ItemStack(Material.DIAMOND);
		ItemStack itm = new ItemStack(Material.DIAMOND_PICKAXE);

		itm.setDurability((short) 0);
		itm.setType(Material.DIAMOND);

		assertEquals(0, itm.getDurability());
		assertEquals(base, itm);
	}

	@Test
	void setType_DurabilitySetFromSetting()
	{
		ItemStack base = new ItemStack(Material.DIAMOND_PICKAXE);
		ItemStack itm = new ItemStack(Material.DIAMOND);

		itm.setType(Material.DIAMOND_PICKAXE);

		assertEquals(0, itm.getDurability());
		assertEquals(base, itm);
	}

	@Test
	void setType_switchMeta()
	{
		ItemStack itm = new ItemStack(Material.DIAMOND_CHESTPLATE);

		ItemMeta meta = itm.getItemMeta();
		meta.setDisplayName("a");
		itm.setItemMeta(meta);

		itm.setType(Material.ENCHANTED_BOOK);
		ItemMeta meta2 = itm.getItemMeta();

		assertNotEquals(meta2, meta);
		meta2 = Bukkit.getItemFactory().asMetaFor(meta2, Material.DIAMOND_CHESTPLATE);
		assertEquals(meta2, meta);
	}

	@Test
	void setItemMeta_setNull()
	{
		ItemStack base = new ItemStack(Material.DIAMOND_PICKAXE);
		ItemStack itm = new ItemStack(Material.DIAMOND_PICKAXE);

		itm.setDurability((short) 1);
		itm.setItemMeta(null);

		assertEquals(0, itm.getDurability());
		assertEquals(base, itm);
	}

	@Test
	void getItemMeta_Empty()
	{
		ItemStack itemStack = new ItemStack(Material.STICK);
		itemStack.setDurability((short) 0);

		ItemMeta meta = itemStack.getItemMeta();
		assertInstanceOf(Damageable.class, meta);
		Damageable damageable = (Damageable) meta;

		assertFalse(damageable.hasDamage());
		assertTrue(damageable.hasDamageValue());
	}

	@Test
	void getPersistentDataContainer()
	{
		ItemStackMock item = new ItemStackMock(Material.DIAMOND_PICKAXE);
		PersistentDataContainerView view1 = item.getPersistentDataContainer();
		PersistentDataContainerView view2 = item.getPersistentDataContainer();

		assertSame(view1, view2);
		assertNotNull(view1);
		assertTrue(view1.isEmpty());

		NamespacedKey key = NamespacedKey.fromString("key");
		ItemMeta meta = item.getItemMeta();

		meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, "value");
		assertTrue(view1.isEmpty());

		item.setItemMeta(meta);
		assertFalse(view1.isEmpty());
		assertEquals("value", view1.get(key, PersistentDataType.STRING));
	}

	@Test
	void getPersistentDataContainer_Air()
	{
		ItemStack item = new ItemStack(Material.AIR);
		PersistentDataContainerView view1 = item.getPersistentDataContainer();
		PersistentDataContainerView view2 = item.getPersistentDataContainer();

		assertSame(view1, view2);
		assertNotNull(view1);

		assertTrue(view1.isEmpty());
	}

	@Test
	void editPersistentDataContainer()
	{
		ItemStackMock item = new ItemStackMock(Material.DIAMOND_PICKAXE);
		PersistentDataContainerView view = item.getPersistentDataContainer();

		final NamespacedKey key = NamespacedKey.fromString("key");
		assertTrue(item.editPersistentDataContainer((container) ->
		{
			container.set(key, PersistentDataType.STRING, "value");
		}));
		assertSame(view, item.getPersistentDataContainer());
		assertEquals("value", view.get(key, PersistentDataType.STRING));

		assertTrue(item.editPersistentDataContainer((container) ->
		{
			container.remove(key);
		}));
		assertSame(view, item.getPersistentDataContainer());
		assertFalse(view.has(key));
	}

	@Test
	void editPersistentDataContainer_Air()
	{
		ItemStackMock item = new ItemStackMock(Material.AIR);
		final NamespacedKey key = NamespacedKey.fromString("key");
		assertFalse(item.editPersistentDataContainer((container) ->
		{
			container.set(key, PersistentDataType.STRING, "value");
		}));
		assertTrue(item.getPersistentDataContainer().isEmpty());
	}

	@Test
	void withType()
	{
		ItemStackMock item = new ItemStackMock(Material.DIAMOND_PICKAXE);
		item.setDurability((short) 1);
		ItemMeta meta = item.getItemMeta();
		meta.setLore(Collections.singletonList("test"));

		item.setItemMeta(meta);
		ItemStack other = item.withType(Material.NETHERITE_PICKAXE);

		assertEquals(item.getItemMeta(), other.getItemMeta());
		assertEquals(Material.NETHERITE_PICKAXE, other.getType());
		assertEquals(item.getDurability(), other.getDurability());
	}

	@Test
	void withType_Air()
	{
		ItemStackMock item = new ItemStackMock(Material.DIAMOND_PICKAXE);
		item.setDurability((short) 1);
		ItemMeta meta = item.getItemMeta();
		meta.setLore(Collections.singletonList("test"));

		item.setItemMeta(meta);
		ItemStack other = item.withType(Material.AIR);

		assertNull(other.getItemMeta());
		assertEquals(Material.AIR, other.getType());
	}

	@Test
	void containsEnchantment()
	{
		ItemStackMock item = new ItemStackMock(Material.DIAMOND_PICKAXE);

		assertFalse(item.containsEnchantment(Enchantment.EFFICIENCY));
		item.addUnsafeEnchantment(Enchantment.EFFICIENCY, 5);
		assertTrue(item.containsEnchantment(Enchantment.EFFICIENCY));

		assertEquals(5, item.removeEnchantment(Enchantment.EFFICIENCY));
	}

	@Test
	void containsEnchantment_Air()
	{
		ItemStackMock item = new ItemStackMock(Material.AIR);

		assertFalse(item.containsEnchantment(Enchantment.EFFICIENCY));
		item.addUnsafeEnchantment(Enchantment.EFFICIENCY, 5);
		assertFalse(item.containsEnchantment(Enchantment.EFFICIENCY));

		assertEquals(0, item.removeEnchantment(Enchantment.EFFICIENCY));
	}

	@Test
	void removeEnchantment_Empty()
	{
		ItemStack item = new ItemStack(Material.DIAMOND_PICKAXE);

		assertEquals(0, item.removeEnchantment(Enchantment.EFFICIENCY));
	}

	@Test
	void removeEnchantments()
	{
		ItemStackMock item = new ItemStackMock(Material.DIAMOND_PICKAXE);

		item.addUnsafeEnchantment(Enchantment.EFFICIENCY, 5);
		item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);

		assertEquals(2, item.getEnchantments().size());
		item.removeEnchantments();
		assertTrue(item.getEnchantments().isEmpty());
	}

	@Test
	void getDisplayName()
	{
		ItemStackMock item = new ItemStackMock(Material.DIAMOND_PICKAXE);
		Component displayName1 = item.displayName();
		assertNotNull(displayName1);
		assertEquals("[Diamond Pickaxe]", PlainTextComponentSerializer.plainText().serialize(displayName1));
		ItemMeta meta = item.getItemMeta();
		meta.customName(Component.text("Hello world!"));
		item.setItemMeta(meta);
		Component displayName2 = item.displayName();
		assertNotNull(displayName2);
		assertNotEquals(displayName1, displayName2);
		assertEquals("[Hello world!]", PlainTextComponentSerializer.plainText().serialize(displayName2));
	}

	@Test
	void getDisplayName_noStackOverflow()
	{
		ItemStack item = new ItemStack(Material.DIAMOND_PICKAXE);
		assertDoesNotThrow(item::displayName);
	}

	@Test
	void testSerializationAndDeserialization()
	{
		ItemStackMock item = new ItemStackMock(Material.DIAMOND_PICKAXE, 5);
		Map<String, Object> serialized = item.serialize();
		ItemStackMock deserialized = (ItemStackMock) ItemStackMock.deserialize(serialized);
		assertEquals(item, deserialized);
	}

	@Nested
	class SetData
	{
		private final ItemStack itemStack = new ItemStack(Material.DIAMOND_PICKAXE);

		@Test
		void givenValued()
		{
			assertFalse(itemStack.hasData(DataComponentTypes.CUSTOM_NAME));
			assertNull(itemStack.getData(DataComponentTypes.CUSTOM_NAME));

			Component name = Component.text("test");
			itemStack.setData(DataComponentTypes.CUSTOM_NAME, name);

			assertTrue(itemStack.hasData(DataComponentTypes.CUSTOM_NAME));
			assertEquals(name, itemStack.getData(DataComponentTypes.CUSTOM_NAME));
		}

		@Test
		void givenUnvalue()
		{
			assertFalse(itemStack.hasData(DataComponentTypes.UNBREAKABLE));

			itemStack.setData(DataComponentTypes.UNBREAKABLE);

			assertTrue(itemStack.hasData(DataComponentTypes.UNBREAKABLE));
		}

		@Test
		void givenValueRemoved()
		{
			Component name = Component.text("test");
			itemStack.setData(DataComponentTypes.CUSTOM_NAME, name);

			assertTrue(itemStack.hasData(DataComponentTypes.CUSTOM_NAME));

			itemStack.unsetData(DataComponentTypes.CUSTOM_NAME);
			assertFalse(itemStack.hasData(DataComponentTypes.CUSTOM_NAME));
		}

	}

	@Nested
	class GetDataTypes
	{
		private final ItemStack itemStack = new ItemStack(Material.DIAMOND_PICKAXE);

		@Test
		void givenDefaultList()
		{
			var actual = itemStack.getDataTypes();

			assertEquals(Collections.emptySet(), actual);
		}

		@Test
		void givenSimpleList()
		{
			itemStack.setData(DataComponentTypes.CUSTOM_NAME, Component.text("test"));
			itemStack.setData(DataComponentTypes.DAMAGE, 200);

			var actual = itemStack.getDataTypes();

			assertEquals(Set.of(DataComponentTypes.CUSTOM_NAME, DataComponentTypes.DAMAGE), actual);
		}
	}

	@Nested
	class EffectiveName
	{

		@Test
		void plainItem_TranslatedInTheColourOfItsRarity()
		{
			ItemStack item = new ItemStack(Material.DIAMOND_SWORD);

			assertEquals(Component.empty().append(Component.translatable("item.minecraft.diamond_sword"))
					.color(ItemRarity.COMMON.color()), item.effectiveName());
		}

		@Test
		void customName_InItalics()
		{
			ItemStack item = new ItemStack(Material.DIAMOND_SWORD);
			item.editMeta(meta -> meta.customName(Component.text("Excalibur")));

			assertEquals(Component.empty().append(Component.text("Excalibur")).color(ItemRarity.COMMON.color())
					.decorate(TextDecoration.ITALIC), item.effectiveName());
		}

		@Test
		void itemName_NotInItalics()
		{
			ItemStack item = new ItemStack(Material.DIAMOND_SWORD);
			item.editMeta(meta -> meta.itemName(Component.text("Sword")));

			assertEquals(Component.empty().append(Component.text("Sword")).color(ItemRarity.COMMON.color()), item.effectiveName());
		}

		@Test
		void rarity_OfTheMeta()
		{
			ItemStack item = new ItemStack(Material.DIAMOND_SWORD);
			item.editMeta(meta -> meta.setRarity(ItemRarity.EPIC));

			assertEquals(ItemRarity.EPIC.color(), item.effectiveName().color());
		}

		@Test
		void rarity_OfTheType()
		{
			ItemStack item = new ItemStack(Material.NETHER_STAR);

			assertEquals(Objects.requireNonNull(Material.NETHER_STAR.asItemType()).getItemRarity().color(), item.effectiveName().color());
		}

		@ParameterizedTest
		@CsvSource({ "COMMON, RARE", "UNCOMMON, RARE", "RARE, EPIC", "EPIC, EPIC" })
		void rarity_RaisedByEnchantments(ItemRarity rarity, ItemRarity enchanted)
		{
			ItemStack item = new ItemStack(Material.DIAMOND_SWORD);
			item.editMeta(meta ->
			{
				meta.setRarity(rarity);
				meta.addEnchant(Enchantment.SHARPNESS, 1, true);
			});

			assertEquals(enchanted.color(), item.effectiveName().color());
		}

		@Test
		void writtenBook_ItsTitle()
		{
			ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
			book.editMeta(BookMeta.class, meta -> meta.setTitle("Memoirs"));
			ItemStack untitled = new ItemStack(Material.WRITTEN_BOOK);
			untitled.editMeta(BookMeta.class, meta -> meta.setTitle(" "));

			assertEquals(Component.text("Memoirs"), book.effectiveName().children().getFirst());
			assertEquals(Component.translatable("item.minecraft.written_book"), untitled.effectiveName().children().getFirst());
			assertEquals(Component.translatable("item.minecraft.written_book"),
					new ItemStack(Material.WRITTEN_BOOK).effectiveName().children().getFirst());
			ItemStack writable = new ItemStack(Material.WRITABLE_BOOK);
			writable.editMeta(BookMeta.class, meta -> meta.setTitle("Memoirs"));
			assertEquals(Component.translatable("item.minecraft.writable_book"), writable.effectiveName().children().getFirst());
		}

		@Test
		void playerHead_NamedAfterItsOwner()
		{
			ItemStack head = new ItemStack(Material.PLAYER_HEAD);
			head.editMeta(SkullMeta.class, meta -> meta.setPlayerProfile(new PlayerProfileMock("Notch", UUID.randomUUID())));

			assertEquals(Component.translatable("block.minecraft.player_head.named", Component.text("Notch")),
					head.effectiveName().children().getFirst());
			assertEquals(Component.translatable("block.minecraft.player_head"),
					new ItemStack(Material.PLAYER_HEAD).effectiveName().children().getFirst());
			ItemStack unnamed = new ItemStack(Material.PLAYER_HEAD);
			unnamed.editMeta(SkullMeta.class, meta -> meta.setPlayerProfile(new PlayerProfileMock(null, UUID.randomUUID())));
			assertEquals(Component.translatable("block.minecraft.player_head"), unnamed.effectiveName().children().getFirst());
			ItemStack skull = new ItemStack(Material.SKELETON_SKULL);
			skull.editMeta(SkullMeta.class, meta -> meta.setPlayerProfile(new PlayerProfileMock("Notch", UUID.randomUUID())));
			assertEquals(Component.translatable("block.minecraft.skeleton_skull"), skull.effectiveName().children().getFirst());
		}

		@Test
		void potion_NamedAfterItsType()
		{
			ItemStack swiftness = new ItemStack(Material.SPLASH_POTION);
			swiftness.editMeta(PotionMeta.class, meta -> meta.setBasePotionType(PotionType.LONG_SWIFTNESS));
			ItemStack custom = new ItemStack(Material.TIPPED_ARROW);
			custom.editMeta(PotionMeta.class, meta -> meta.setCustomPotionName("mystery"));

			assertEquals(Component.translatable("item.minecraft.splash_potion.effect.swiftness"), swiftness.effectiveName().children().getFirst());
			assertEquals(Component.translatable("item.minecraft.tipped_arrow.effect.mystery"), custom.effectiveName().children().getFirst());
			assertEquals(Component.translatable("item.minecraft.potion.effect.empty"),
					new ItemStack(Material.POTION).effectiveName().children().getFirst());
		}

		@Test
		void empty_NoName()
		{
			assertEquals(Component.empty(), ItemStack.empty().effectiveName());
			assertEquals(Component.empty(), new ItemStack(Material.AIR).effectiveName());
			assertEquals(Component.empty(), new ItemStackMock(Material.WATER).effectiveName());
		}

	}

	@Nested
	class HoverNameTests
	{

		@Test
		void returnsCustomNameWhenPresent()
		{
			ItemMeta meta = new ItemStack(Material.DIAMOND_SWORD).getItemMeta();
			meta.customName(Component.text("Excalibur"));

			assertEquals(Component.text("Excalibur"), ItemStackMock.hoverName(ItemType.DIAMOND_SWORD, meta));
		}

		@Test
		void returnsBookTitleForWrittenBookWithNonBlankTitle()
		{
			BookMeta meta = (BookMeta) new ItemStack(Material.WRITTEN_BOOK).getItemMeta();
			meta.setTitle("Ancient Lore");

			assertEquals(Component.text("Ancient Lore"), ItemStackMock.hoverName(ItemType.WRITTEN_BOOK, meta));
		}

		@Test
		void fallsBackToItemNameWhenBookTitleIsBlank()
		{
			BookMeta meta = (BookMeta) new ItemStack(Material.WRITTEN_BOOK).getItemMeta();
			meta.setTitle("   ");

			assertEquals(Component.translatable(ItemType.WRITTEN_BOOK.translationKey()), ItemStackMock.hoverName(ItemType.WRITTEN_BOOK, meta));
		}

		@Test
		void delegatesToItemNameWhenNotCustomOrWrittenBook()
		{
			ItemMeta meta = new ItemStack(Material.STONE).getItemMeta();

			assertEquals(Component.translatable(ItemType.STONE.translationKey()), ItemStackMock.hoverName(ItemType.STONE, meta));
		}

	}

	@Nested
	class ItemNameTests
	{

		@Test
		void returnsNamedPlayerHeadComponentWhenProfileHasName()
		{
			SkullMeta meta = (SkullMeta) new ItemStack(Material.PLAYER_HEAD).getItemMeta();
			meta.setPlayerProfile(new PlayerProfileMock("Steve", UUID.randomUUID()));

			assertEquals(Component.translatable(ItemType.PLAYER_HEAD.translationKey() + ".named", Component.text("Steve")),
					ItemStackMock.itemName(ItemType.PLAYER_HEAD, meta));
		}

		@Test
		void returnsEffectTranslationKeyForPotionMeta()
		{
			PotionMeta meta = (PotionMeta) new ItemStack(Material.POTION).getItemMeta();
			meta.setBasePotionType(PotionType.STRONG_HEALING);

			assertEquals(Component.translatable(ItemType.POTION.translationKey() + ".effect.healing"), ItemStackMock.itemName(ItemType.POTION, meta));
		}

		@Test
		void returnsMetaItemNameWhenPresent()
		{
			ItemMeta meta = new ItemStack(Material.EMERALD).getItemMeta();
			meta.itemName(Component.text("Special Gem"));

			assertEquals(Component.text("Special Gem"), ItemStackMock.itemName(ItemType.EMERALD, meta));
		}

		@Test
		void returnsBaseTranslationKeyByDefault()
		{
			ItemMeta meta = new ItemStack(Material.IRON_INGOT).getItemMeta();

			assertEquals(Component.translatable(ItemType.IRON_INGOT.translationKey()), ItemStackMock.itemName(ItemType.IRON_INGOT, meta));
		}

	}

	@Nested
	class PotionNameTests
	{

		@Test
		void returnsCustomPotionNameWhenPresent()
		{
			PotionMeta meta = (PotionMeta) new ItemStack(Material.POTION).getItemMeta();
			meta.setCustomPotionName("elixir_of_swiftness");

			assertEquals("elixir_of_swiftness", ItemStackMock.potionName(meta));
		}

		@Test
		void returnsEmptyWhenBasePotionTypeIsNull()
		{
			PotionMeta meta = (PotionMeta) new ItemStack(Material.POTION).getItemMeta();
			meta.setBasePotionType(null);

			assertEquals("empty", ItemStackMock.potionName(meta));
		}

		@Test
		void stripsLongOrStrongPrefixFromPotionKey()
		{
			PotionMeta strong = (PotionMeta) new ItemStack(Material.POTION).getItemMeta();
			strong.setBasePotionType(PotionType.STRONG_LEAPING);
			PotionMeta lasting = (PotionMeta) new ItemStack(Material.POTION).getItemMeta();
			lasting.setBasePotionType(PotionType.LONG_LEAPING);

			assertEquals("leaping", ItemStackMock.potionName(strong));
			assertEquals("leaping", ItemStackMock.potionName(lasting));
		}

	}

	@Nested
	class RarityTests
	{

		@Test
		void usesMetaRarityWhenPresentAndUnenchanted()
		{
			ItemMeta meta = new ItemStack(Material.STICK).getItemMeta();
			meta.setRarity(ItemRarity.UNCOMMON);

			assertEquals(ItemRarity.UNCOMMON, ItemStackMock.rarity(ItemType.STICK, meta));
		}

		@Test
		void usesTypeRarityWhenMetaHasNone()
		{
			ItemMeta meta = new ItemStack(Material.NETHER_STAR).getItemMeta();

			assertEquals(ItemType.NETHER_STAR.getItemRarity(), ItemStackMock.rarity(ItemType.NETHER_STAR, meta));
		}

		@Test
		void upgradesCommonAndUncommonToRareWhenEnchanted()
		{
			ItemMeta common = new ItemStack(Material.DIAMOND_PICKAXE).getItemMeta();
			common.setRarity(ItemRarity.COMMON);
			common.addEnchant(Enchantment.EFFICIENCY, 1, true);
			ItemMeta uncommon = new ItemStack(Material.DIAMOND_PICKAXE).getItemMeta();
			uncommon.setRarity(ItemRarity.UNCOMMON);
			uncommon.addEnchant(Enchantment.EFFICIENCY, 1, true);

			assertEquals(ItemRarity.RARE, ItemStackMock.rarity(ItemType.DIAMOND_PICKAXE, common));
			assertEquals(ItemRarity.RARE, ItemStackMock.rarity(ItemType.DIAMOND_PICKAXE, uncommon));
		}

		@Test
		void upgradesRareToEpicWhenEnchanted()
		{
			ItemMeta meta = new ItemStack(Material.DRAGON_HEAD).getItemMeta();
			meta.setRarity(ItemRarity.RARE);
			meta.addEnchant(Enchantment.UNBREAKING, 1, true);

			assertEquals(ItemRarity.EPIC, ItemStackMock.rarity(ItemType.DRAGON_HEAD, meta));
		}

		@Test
		void keepsEpicUnchangedWhenEnchanted()
		{
			ItemMeta meta = new ItemStack(Material.ELYTRA).getItemMeta();
			meta.setRarity(ItemRarity.EPIC);
			meta.addEnchant(Enchantment.UNBREAKING, 3, true);

			assertEquals(ItemRarity.EPIC, ItemStackMock.rarity(ItemType.ELYTRA, meta));
		}

	}

}
