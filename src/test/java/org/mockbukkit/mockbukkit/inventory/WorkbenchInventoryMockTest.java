package org.mockbukkit.mockbukkit.inventory;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkitExtension;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockBukkitExtension.class)
class WorkbenchInventoryMockTest
{

	private WorkbenchInventoryMock workbench;

	@BeforeEach
	void setup()
	{
		workbench = new WorkbenchInventoryMock(null);
	}

	@Test
	void testGetResultDefault()
	{
		assertNull(workbench.getResult());
	}

	@Test
	void testGetResult()
	{
		ItemStack item = new ItemStackMock(Material.OAK_BOAT);
		workbench.setResult(item);
		assertEquals(item, workbench.getResult());
	}

	@Test
	void testGetItem_ResultSlot()
	{
		ItemStack item = new ItemStackMock(Material.OAK_BOAT);
		workbench.setResult(item);
		assertEquals(item, workbench.getItem(0));
	}

	@Test
	void testSetItem_ResultSlot()
	{
		ItemStack item = new ItemStackMock(Material.OAK_BOAT);
		workbench.setItem(0, item);
		assertEquals(item, workbench.getResult());
	}

	@Test
	void testGetMatrixDefault()
	{
		assertEquals(9, workbench.getMatrix().length);
	}

	@Nested
	class SetMatrix
	{

		@Test
		void testSetMatrix()
		{
			ItemStack[] matrix = new ItemStackMock[9];
			matrix[4] = new ItemStackMock(Material.OAK_BOAT);

			workbench.setMatrix(matrix);

			assertArrayEquals(matrix, workbench.getMatrix());
		}

		@Test
		void givenMatrixUnderMaxSize()
		{
			ItemStack[] matrix = new ItemStack[5];
			matrix[4] = new ItemStackMock(Material.OAK_BOAT);
			assertDoesNotThrow(() -> workbench.setMatrix(matrix));
		}

		@Test
		void givenMatrixOverMaxSize()
		{
			assertThrows(IllegalArgumentException.class, () -> workbench.setMatrix(new ItemStack[10]));
		}

		@Test
		void givenNull()
		{
			assertThrows(NullPointerException.class, () -> workbench.setMatrix(null));
		}

		@Test
		void testSetMatrix_SetsItems()
		{
			ItemStack[] matrix = new ItemStack[9];
			matrix[4] = new ItemStackMock(Material.OAK_BOAT);

			workbench.setMatrix(matrix);

			assertEquals(matrix[4], workbench.getItem(5));
		}

	}

	@Test
	void getRecipe()
	{
		ItemStack[] matrix = new ItemStack[9];
		matrix[5] = new ItemStackMock(Material.OAK_PLANKS);
		workbench.setMatrix(matrix);

		Recipe actual = workbench.getRecipe();
		assertNotNull(actual);
		assertEquals(ItemStack.of(Material.OAK_BUTTON), actual.getResult());
	}

}
