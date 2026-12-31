package org.mockbukkit.mockbukkit.entity;

import com.google.common.base.Preconditions;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.IceBall;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.inventory.ItemStackMock;

import java.util.UUID;

/**
 * Mock implementation of an {@link IceBall}.
 *
 * @see ThrowableProjectileMock
 */
public class IceBallMock extends ThrowableProjectileMock implements IceBall
{

	private @NotNull ItemStack item = new ItemStackMock(Material.ICE);

	/**
	 * Constructs a new {@link IceBallMock} on the provided {@link ServerMock} with a specified {@link UUID}.
	 *
	 * @param server The server to create the entity on.
	 * @param uuid   The UUID of the entity.
	 */
	public IceBallMock(@NotNull ServerMock server, @NotNull UUID uuid)
	{
		super(server, uuid);
	}

	@Override
	public @NotNull ItemStack getItem()
	{
		return this.item;
	}

	@Override
	public void setItem(@NotNull ItemStack item)
	{
		Preconditions.checkNotNull(item, "Item cannot be null");
		this.item = item;
	}

	@Override
	public @NotNull EntityType getType()
	{
		return EntityType.ICE_BALL;
	}

}
