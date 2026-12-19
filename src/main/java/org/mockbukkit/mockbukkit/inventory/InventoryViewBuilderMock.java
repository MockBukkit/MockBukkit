package org.mockbukkit.mockbukkit.inventory;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * Mock implementation of {@link InventoryViewBuilder}.
 *
 * @param <V> The type of {@link InventoryView} this builder creates.
 */
public class InventoryViewBuilderMock<V extends InventoryView> implements InventoryViewBuilder<V>
{

	private final MenuTypeMock<V, ?> menuType;
	private @Nullable Component title;
	private @Nullable Predicate<? super HumanEntity> validator;

	InventoryViewBuilderMock(@NotNull MenuTypeMock<V, ?> menuType)
	{
		this(menuType, null, null);
	}

	private InventoryViewBuilderMock(@NotNull MenuTypeMock<V, ?> menuType, @Nullable Component title,
			@Nullable Predicate<? super HumanEntity> validator)
	{
		this.menuType = menuType;
		this.title = title;
		this.validator = validator;
	}

	@Override
	public @NotNull InventoryViewBuilder<V> copy()
	{
		return new InventoryViewBuilderMock<>(menuType, title, validator);
	}

	@Override
	public @NotNull InventoryViewBuilder<V> title(@Nullable Component title)
	{
		this.title = title;
		return this;
	}

	@Override
	public @NotNull InventoryViewBuilder<V> validator(@Nullable Predicate<? super HumanEntity> validator)
	{
		this.validator = validator;
		return this;
	}

	@Override
	public @NotNull V build(@NotNull HumanEntity player)
	{
		Component effectiveTitle = title != null ? title : menuType.getMenuTypeData().inventoryType().defaultTitle();
		return menuType.create(player, effectiveTitle, validator);
	}

}
