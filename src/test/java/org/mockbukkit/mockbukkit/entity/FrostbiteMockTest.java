package org.mockbukkit.mockbukkit.entity;

import org.bukkit.entity.EntityType;
import org.bukkit.entity.Frostbite;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkitExtension;
import org.mockbukkit.mockbukkit.MockBukkitInject;
import org.mockbukkit.mockbukkit.ServerMock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@ExtendWith(MockBukkitExtension.class)
class FrostbiteMockTest
{

	@MockBukkitInject
	private ServerMock server;

	@MockBukkitInject
	private FrostbiteMock frostbite;

	@Test
	void hasCorrectParentClasses()
	{
		assertInstanceOf(Frostbite.class, frostbite);
		assertInstanceOf(ZombieMock.class, frostbite);
		assertInstanceOf(MockRangedEntity.class, frostbite);
	}

	@Test
	void getType()
	{
		assertEquals(EntityType.FROSTBITE, frostbite.getType());
	}

	@Test
	void createEntity()
	{
		EntityMock entity = EntityTypesMock.createEntity(Frostbite.class, server);

		assertInstanceOf(FrostbiteMock.class, entity);
		assertEquals(EntityType.FROSTBITE, entity.getType());
	}

}
