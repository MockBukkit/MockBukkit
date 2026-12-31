package org.mockbukkit.mockbukkit.entity;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.IceBall;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkitExtension;
import org.mockbukkit.mockbukkit.MockBukkitInject;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.inventory.ItemStackMock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockBukkitExtension.class)
class IceBallMockTest
{

	@MockBukkitInject
	private ServerMock server;

	@MockBukkitInject
	private IceBallMock iceBall;

	@Test
	void hasCorrectParentClasses()
	{
		assertInstanceOf(IceBall.class, iceBall);
		assertInstanceOf(ThrowableProjectileMock.class, iceBall);
	}

	@Test
	void getType()
	{
		assertEquals(EntityType.ICE_BALL, iceBall.getType());
	}

	@Test
	void createEntity()
	{
		EntityMock entity = EntityTypesMock.createEntity(IceBall.class, server);

		assertInstanceOf(IceBallMock.class, entity);
		assertEquals(EntityType.ICE_BALL, entity.getType());
	}

	@Test
	void getItem()
	{
		assertEquals(Material.ICE, iceBall.getItem().getType());
		assertEquals(1, iceBall.getItem().getAmount());
	}

	@Test
	void setItem()
	{
		ItemStackMock item = new ItemStackMock(Material.DIAMOND, 5);
		iceBall.setItem(item);

		assertSame(item, iceBall.getItem());
		assertEquals(Material.DIAMOND, iceBall.getItem().getType());
		assertEquals(5, iceBall.getItem().getAmount());
	}

	@Test
	void setItemNull()
	{
		NullPointerException exception = assertThrows(NullPointerException.class, () -> iceBall.setItem(null));
		assertEquals("Item cannot be null", exception.getMessage());
	}

}
