package org.mockbukkit.mockbukkit.persistence;

import io.papermc.paper.persistence.PersistentDataContainerView;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkitExtension;
import org.mockbukkit.mockbukkit.MockBukkitInject;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockbukkit.mockbukkit.inventory.ItemStackMock;
import org.mockbukkit.mockbukkit.inventory.meta.ItemMetaMock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockBukkitExtension.class)
class PersistentDataTest
{

	@MockBukkitInject
	private ServerMock mock;

	@NotNull
	@SuppressWarnings("deprecation")
	private NamespacedKey getRandomKey()
	{
		return NamespacedKey.randomKey();
	}

	@Test
	void testAdapterContext()
	{
		PersistentDataAdapterContextMock context = new PersistentDataAdapterContextMock();
		assertInstanceOf(PersistentDataContainerMock.class, context.newPersistentDataContainer());
	}

	@Test
	void testImplementationMocks()
	{
		ItemStack item = new ItemStackMock(Material.DIAMOND_PICKAXE);
		assertInstanceOf(PersistentDataContainerViewMock.class, item.getPersistentDataContainer());

		ItemMeta meta = new ItemMetaMock();
		assertInstanceOf(PersistentDataContainerMock.class, meta.getPersistentDataContainer());

		PlayerMock player = mock.addPlayer();
		assertInstanceOf(PersistentDataContainerMock.class, player.getPersistentDataContainer());
	}

	@Test
	void testDefaultMethods()
	{
		PersistentDataContainer container = new PersistentDataContainerMock();
		assertTrue(container.isEmpty());
		assertInstanceOf(PersistentDataAdapterContextMock.class, container.getAdapterContext());
	}

	@Test
	void testAddInteger()
	{
		PersistentDataContainer container = new PersistentDataContainerMock();
		NamespacedKey key = getRandomKey();

		assertTrue(container.isEmpty());
		assertFalse(container.has(key, PersistentDataType.INTEGER));
		assertNull(container.get(key, PersistentDataType.INTEGER));

		container.set(key, PersistentDataType.INTEGER, 42);
		assertFalse(container.isEmpty());
		assertNull(container.get(key, PersistentDataType.STRING));

		assertFalse(container.has(key, PersistentDataType.STRING));
		assertTrue(container.has(key, PersistentDataType.INTEGER));
		assertEquals(42, container.get(key, PersistentDataType.INTEGER).intValue());
	}

	@Test
	void testAddString()
	{
		PersistentDataContainer container = new PersistentDataContainerMock();
		NamespacedKey key = getRandomKey();

		container.set(key, PersistentDataType.STRING, "Hello world");
		assertFalse(container.isEmpty());
		assertTrue(container.has(key, PersistentDataType.STRING));
		assertEquals("Hello world", container.get(key, PersistentDataType.STRING));
	}

	@Test
	void testRemoveInteger()
	{
		PersistentDataContainer container = new PersistentDataContainerMock();
		NamespacedKey key = getRandomKey();

		container.set(key, PersistentDataType.INTEGER, 42);
		assertEquals(42, container.get(key, PersistentDataType.INTEGER).intValue());

		container.remove(key);
		assertFalse(container.has(key, PersistentDataType.INTEGER));
		assertTrue(container.isEmpty());
	}

	@Test
	void testGetOrDefault()
	{
		PersistentDataContainer container = new PersistentDataContainerMock();
		NamespacedKey key = getRandomKey();

		assertEquals(10, container.getOrDefault(key, PersistentDataType.INTEGER, 10).intValue());

		container.set(key, PersistentDataType.INTEGER, 42);
		assertEquals(42, container.getOrDefault(key, PersistentDataType.INTEGER, 10).intValue());
	}

	@Test
	void testEquals()
	{
		PersistentDataContainer container = new PersistentDataContainerMock();
		PersistentDataContainer container2 = new PersistentDataContainerMock();

		assertEquals(container, container2);

		NamespacedKey key = getRandomKey();
		container.set(key, PersistentDataType.INTEGER, 42);

		assertNotEquals(container, container2);

		container2.set(key, PersistentDataType.INTEGER, 42);
		assertEquals(container, container2);
	}

	@Test
	void testConstructor()
	{
		PersistentDataContainerMock container = new PersistentDataContainerMock();
		NamespacedKey key = getRandomKey();
		container.set(key, PersistentDataType.INTEGER, 42);

		assertEquals(container, new PersistentDataContainerMock(container));
	}

	@Test
	void testGetkeys()
	{
		PersistentDataContainer container = new PersistentDataContainerMock();
		NamespacedKey key = getRandomKey();
		NamespacedKey key2 = getRandomKey();

		assertEquals(0, container.getKeys().size());
		container.set(key, PersistentDataType.STRING, "Hello world");
		container.set(key2, PersistentDataType.STRING, "MockBukkit");

		assertEquals(2, container.getKeys().size());
		assertTrue(container.getKeys().contains(key));
		assertTrue(container.getKeys().contains(key2));
	}

	@Test
	void testHasKey()
	{
		PersistentDataContainer container = new PersistentDataContainerMock();
		NamespacedKey key = getRandomKey();
		NamespacedKey key2 = getRandomKey();

		assertFalse(container.has(key));
		container.set(key, PersistentDataType.STRING, "Hello world");
		assertTrue(container.has(key));
		assertFalse(container.has(key2));
	}

	@Test
	void testListWrongElementTypeThrows()
	{
		PersistentDataContainer container = new PersistentDataContainerMock();
		NamespacedKey key = getRandomKey();
		container.set(key, PersistentDataType.LIST.strings(), List.of("value"));

		assertThrows(IllegalArgumentException.class, () -> container.get(key, PersistentDataType.LIST.integers()));
	}

	@Test
	void testListWrongElementTypeNotHas()
	{
		PersistentDataContainer container = new PersistentDataContainerMock();
		NamespacedKey key = getRandomKey();
		container.set(key, PersistentDataType.LIST.strings(), List.of("value"));

		assertFalse(container.has(key, PersistentDataType.LIST.integers()));
		assertTrue(container.has(key, PersistentDataType.LIST.strings()));
	}

	@Test
	void testListNestedInnerMismatchHasMatchesPaper()
	{
		PersistentDataContainer container = new PersistentDataContainerMock();
		NamespacedKey key = getRandomKey();
		container.set(key, PersistentDataType.LIST.listTypeFrom(PersistentDataType.LIST.integers()), List.of(List.of(1, 2)));

		assertTrue(container.has(key, PersistentDataType.LIST.listTypeFrom(PersistentDataType.LIST.strings())));
	}

	@Test
	void testListSameElementTypeRoundTrip()
	{
		PersistentDataContainer container = new PersistentDataContainerMock();
		NamespacedKey key = getRandomKey();
		container.set(key, PersistentDataType.LIST.integers(), List.of(1, 2, 3));

		assertEquals(List.of(1, 2, 3), container.get(key, PersistentDataType.LIST.integers()));
	}

	@Test
	void getPersistentDataContainer_hasListWrongElementType()
	{
		ItemStackMock item = new ItemStackMock(Material.DIAMOND_PICKAXE);
		NamespacedKey key = NamespacedKey.fromString("list");
		assertTrue(item.editPersistentDataContainer(pdc -> pdc.set(key, PersistentDataType.LIST.strings(), List.of("value"))));

		PersistentDataContainerView view = item.getPersistentDataContainer();

		assertTrue(view.has(key, PersistentDataType.LIST.strings()));
		assertFalse(view.has(key, PersistentDataType.LIST.integers()));
	}

	@Test
	void getPersistentDataContainer_hasNestedListMatchesPaper()
	{
		var nestedInts = PersistentDataType.LIST.listTypeFrom(PersistentDataType.LIST.integers());
		var nestedStrings = PersistentDataType.LIST.listTypeFrom(PersistentDataType.LIST.strings());

		ItemStackMock item = new ItemStackMock(Material.DIAMOND_PICKAXE);
		NamespacedKey key = NamespacedKey.fromString("nested-list");
		assertTrue(item.editPersistentDataContainer(pdc -> pdc.set(key, nestedInts, List.of(List.of(1, 2)))));

		PersistentDataContainerView view = item.getPersistentDataContainer();

		// Paper's has() checks only the immediate element type; get() validates nested contents.
		assertTrue(view.has(key, nestedStrings));
		assertThrows(IllegalArgumentException.class, () -> view.get(key, nestedStrings));
	}

	@Test
	void getPersistentDataContainer_hasListWithoutItemMeta()
	{
		ItemStack item = new ItemStack(Material.AIR);
		NamespacedKey key = NamespacedKey.fromString("list");

		assertFalse(item.getPersistentDataContainer().has(key, PersistentDataType.LIST.integers()));
	}

}
