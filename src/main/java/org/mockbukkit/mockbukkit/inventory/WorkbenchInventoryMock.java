package org.mockbukkit.mockbukkit.inventory;

import com.google.common.base.Preconditions;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

/**
 * Mock implementation of a {@link CraftingInventory}.
 * <p>
 * As on a server, slot 0 holds the result and slots 1 to 9 hold the crafting matrix.
 *
 * @see InventoryMock
 */
public class WorkbenchInventoryMock extends InventoryMock implements CraftingInventory
{

	private static final int RESULT_SLOT = 0;
	private static final int FIRST_MATRIX_SLOT = 1;

	/**
	 * Constructs a new {@link WorkbenchInventoryMock} for the given holder.
	 *
	 * @param holder The holder of the inventory.
	 */
	public WorkbenchInventoryMock(@Nullable InventoryHolder holder)
	{
		super(holder, InventoryType.WORKBENCH);
	}

	@Override
	public @Nullable ItemStack getResult()
	{
		return this.getItem(RESULT_SLOT);
	}

	@Override
	public @Nullable ItemStack @NotNull [] getMatrix()
	{
		return Arrays.copyOfRange(this.getContents(), FIRST_MATRIX_SLOT, this.getSize());
	}

	@Override
	public void setResult(@Nullable ItemStack newResult)
	{
		this.setItem(RESULT_SLOT, newResult);
	}

	@Override
	public void setMatrix(@Nullable ItemStack @NotNull [] contents)
	{
		Preconditions.checkNotNull(contents);
		int matrixSize = this.getSize() - FIRST_MATRIX_SLOT;
		Preconditions.checkArgument(contents.length <= matrixSize, "Invalid inventory size. Expected " + matrixSize + " or less, got " + contents.length);
		for (int i = 0; i < matrixSize; i++)
		{
			ItemStack content = i < contents.length ? contents[i] : null;
			this.setItem(FIRST_MATRIX_SLOT + i, content == null ? ItemStack.empty() : content);
		}
	}

	@Override
	public @Nullable Recipe getRecipe()
	{
		Location location = this.getLocation();
		Preconditions.checkState(location != null, "The location can't be null!");
		Preconditions.checkState(location.getWorld() != null, "The world can't be null!");

		ItemStack[] craftingItems = new ItemStack[]{
				this.getItem(1),
				this.getItem(2),
				this.getItem(3),
				this.getItem(4),
				this.getItem(5),
				this.getItem(6),
				this.getItem(7),
				this.getItem(8),
				this.getItem(9),
		};
		return Bukkit.getCraftingRecipe(craftingItems, location.getWorld());
	}

}
