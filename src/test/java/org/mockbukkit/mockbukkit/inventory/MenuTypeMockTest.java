package org.mockbukkit.mockbukkit.inventory;

import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.view.AnvilView;
import org.bukkit.inventory.view.BeaconView;
import org.bukkit.inventory.view.FurnaceView;
import org.bukkit.inventory.view.MerchantView;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.bukkit.inventory.view.builder.MerchantInventoryViewBuilder;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkitExtension;
import org.mockbukkit.mockbukkit.MockBukkitInject;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockbukkit.mockbukkit.exception.UnimplementedOperationException;
import org.mockbukkit.mockbukkit.simulate.entity.PlayerSimulation;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockbukkit.mockbukkit.matcher.plugin.PluginManagerFiredEventClassMatcher.hasNotFiredEventInstance;
import static org.mockbukkit.mockbukkit.matcher.plugin.PluginManagerFiredEventFilterMatcher.hasFiredFilteredEvent;

@ExtendWith(MockBukkitExtension.class)
class MenuTypeMockTest
{

	@MockBukkitInject
	private ServerMock server;

	@Nested
	class GetKey
	{

		@Test
		void anvil()
		{
			MenuType menuType = Registry.MENU.get(NamespacedKey.minecraft("anvil"));
			assertNotNull(menuType);
			assertEquals(NamespacedKey.minecraft("anvil"), menuType.getKey());
		}

		@Test
		void generic9x3()
		{
			MenuType menuType = Registry.MENU.get(NamespacedKey.minecraft("generic_9x3"));
			assertNotNull(menuType);
			assertEquals(NamespacedKey.minecraft("generic_9x3"), menuType.getKey());
		}

		@Test
		void furnace()
		{
			MenuType menuType = Registry.MENU.get(NamespacedKey.minecraft("furnace"));
			assertNotNull(menuType);
			assertEquals(NamespacedKey.minecraft("furnace"), menuType.getKey());
		}

	}

	@Nested
	class Create
	{

		@Test
		void createChest()
		{
			HumanEntity player = server.addPlayer();
			InventoryView view = MenuType.GENERIC_9X3.create(player, Component.text("Test Chest"));
			assertNotNull(view);
			assertEquals(InventoryType.CHEST, view.getTopInventory().getType());
			assertEquals(27, view.getTopInventory().getSize());
			assertEquals("Test Chest", view.getTitle());
		}

		@Test
		void createSmallChest()
		{
			HumanEntity player = server.addPlayer();
			InventoryView view = MenuType.GENERIC_9X1.create(player, Component.text("Small Chest"));
			assertNotNull(view);
			assertEquals(InventoryType.CHEST, view.getTopInventory().getType());
			assertEquals(9, view.getTopInventory().getSize());
		}

		@Test
		void createLargeChest()
		{
			HumanEntity player = server.addPlayer();
			InventoryView view = MenuType.GENERIC_9X6.create(player, Component.text("Large Chest"));
			assertNotNull(view);
			assertEquals(InventoryType.CHEST, view.getTopInventory().getType());
			assertEquals(54, view.getTopInventory().getSize());
		}

		@Test
		void createAnvil()
		{
			HumanEntity player = server.addPlayer();
			InventoryView view = MenuType.ANVIL.create(player, Component.text("Test Anvil"));
			assertNotNull(view);
			assertEquals(InventoryType.ANVIL, view.getTopInventory().getType());
		}

		@Test
		void createFurnace()
		{
			HumanEntity player = server.addPlayer();
			InventoryView view = MenuType.FURNACE.create(player, Component.text("Test Furnace"));
			assertNotNull(view);
			assertEquals(InventoryType.FURNACE, view.getTopInventory().getType());
		}

		@Test
		void createWithStringTitle()
		{
			HumanEntity player = server.addPlayer();
			InventoryView view = MenuType.GENERIC_9X3.create(player, "String Title");
			assertNotNull(view);
			assertEquals("String Title", view.getTitle());
		}

		@Test
		void createHopper()
		{
			HumanEntity player = server.addPlayer();
			InventoryView view = MenuType.HOPPER.create(player, Component.text("Test Hopper"));
			assertNotNull(view);
			assertEquals(InventoryType.HOPPER, view.getTopInventory().getType());
		}

	}

	@Nested
	class TypedMethod
	{

		@Test
		void typedReturnsSelf()
		{
			MenuType.Typed<InventoryView, InventoryViewBuilder<InventoryView>> typed = MenuType.GENERIC_9X3.typed();
			assertNotNull(typed);
		}

		@Test
		void typedWithCompatibleClass()
		{
			MenuType.Typed<?, ?> typed = MenuType.ANVIL.typed(InventoryView.class);
			assertNotNull(typed);
			assertSame(MenuType.ANVIL, typed);
		}

		@Test
		void typedWithExactClass()
		{
			MenuType.Typed<?, ?> typed = MenuType.ANVIL.typed(AnvilView.class);
			assertNotNull(typed);
			assertSame(MenuType.ANVIL, typed);
		}

		@Test
		void typedWithIncompatibleClassThrows()
		{
			assertThrows(IllegalArgumentException.class, () -> MenuType.ANVIL.typed(BeaconView.class));
		}

	}

	@Nested
	class GetInventoryViewClass
	{

		@Test
		void anvil()
		{
			assertEquals(AnvilView.class, MenuType.ANVIL.getInventoryViewClass());
		}

		@Test
		void genericChest()
		{
			assertEquals(InventoryView.class, MenuType.GENERIC_9X3.getInventoryViewClass());
		}

		@Test
		void furnace()
		{
			assertEquals(FurnaceView.class, MenuType.FURNACE.getInventoryViewClass());
		}

	}

	@Nested
	class Builder
	{

		@Test
		void builderNotNull()
		{
			InventoryViewBuilder<InventoryView> builder = MenuType.GENERIC_9X3.builder();
			assertNotNull(builder);
		}

		@Test
		void buildWithTitle()
		{
			HumanEntity player = server.addPlayer();
			InventoryView view = MenuType.GENERIC_9X3.builder()
					.title(Component.text("Builder Title"))
					.build(player);
			assertNotNull(view);
			assertEquals("Builder Title", view.getTitle());
			assertEquals(InventoryType.CHEST, view.getTopInventory().getType());
		}

		@Test
		void buildWithoutTitle()
		{
			HumanEntity player = server.addPlayer();
			InventoryView view = MenuType.GENERIC_9X3.builder()
					.build(player);
			assertNotNull(view);
		}

		@Test
		void copyPreservesTitle()
		{
			InventoryViewBuilder<InventoryView> original = MenuType.GENERIC_9X3.builder()
					.title(Component.text("Original Title"));
			InventoryViewBuilder<InventoryView> copy = original.copy();
			assertNotSame(original, copy);

			HumanEntity player = server.addPlayer();
			InventoryView view = copy.build(player);
			assertEquals("Original Title", view.getTitle());
		}

		@Test
		void validatorReturnsSelf()
		{
			InventoryViewBuilder<InventoryView> builder = MenuType.GENERIC_9X3.builder();
			assertSame(builder, builder.validator(_ -> true));
		}

		@Test
		void copyPreservesValidator()
		{
			HumanEntity player = server.addPlayer();
			InventoryViewBuilder<InventoryView> copy = MenuType.GENERIC_9X3.builder()
					.validator(_ -> false)
					.copy();

			InventoryView view = copy.build(player);
			assertFalse(((InventoryViewMock) view).isValid());
		}

		@Test
		void validatorNullRemovesValidator()
		{
			HumanEntity player = server.addPlayer();
			InventoryView view = MenuType.GENERIC_9X3.builder()
					.validator(_ -> false)
					.validator(null)
					.build(player);

			assertTrue(((InventoryViewMock) view).isValid());
		}

	}

	@Nested
	class BaseBuilder
	{

		@Test
		void builderNotNull()
		{
			InventoryViewBuilder<InventoryView> builder = MenuType.GENERIC_9X1.builder();
			assertNotNull(builder);
		}

		@Test
		void buildWithTitle()
		{
			HumanEntity player = server.addPlayer();
			InventoryView view = MenuType.GENERIC_9X1.builder()
					.title(Component.text("Base Title"))
					.build(player);
			assertNotNull(view);
			assertEquals("Base Title", view.getTitle());
		}

		@Test
		void buildWithoutTitle()
		{
			HumanEntity player = server.addPlayer();
			InventoryView view = MenuType.GENERIC_9X1.builder()
					.build(player);
			assertNotNull(view);
		}

		@Test
		void copyPreservesTitle()
		{
			InventoryViewBuilder<InventoryView> original = MenuType.GENERIC_9X1.builder()
					.title(Component.text("Copy Title"));
			InventoryViewBuilder<InventoryView> copy = original.copy();
			assertNotSame(original, copy);

			HumanEntity player = server.addPlayer();
			InventoryView view = copy.build(player);
			assertEquals("Copy Title", view.getTitle());
		}

		@Test
		void buildCorrectTypeAndSize()
		{
			HumanEntity player = server.addPlayer();
			InventoryView view = MenuType.GENERIC_9X1.builder()
					.title(Component.text("Size Test"))
					.build(player);
			assertEquals(InventoryType.CHEST, view.getTopInventory().getType());
			assertEquals(9, view.getTopInventory().getSize());
		}

		@Test
		void validatorReturnsSelf()
		{
			InventoryViewBuilder<InventoryView> builder = MenuType.GENERIC_9X1.builder();
			assertSame(builder, builder.validator(_ -> true));
		}

		@Test
		void copyPreservesValidator()
		{
			HumanEntity player = server.addPlayer();
			InventoryViewBuilder<InventoryView> copy = MenuType.GENERIC_9X1.builder()
					.validator(_ -> false)
					.copy();

			InventoryView view = copy.build(player);
			assertFalse(((InventoryViewMock) view).isValid());
		}

		@Test
		void validatorNullRemovesValidator()
		{
			HumanEntity player = server.addPlayer();
			InventoryView view = MenuType.GENERIC_9X1.builder()
					.validator(_ -> false)
					.validator(null)
					.build(player);

			assertTrue(((InventoryViewMock) view).isValid());
		}

		@Test
		void copyDoesNotShareSubsequentValidatorChanges()
		{
			PlayerMock player = server.addPlayer();
			InventoryViewBuilder<InventoryView> original = MenuType.GENERIC_9X1.builder()
					.validator(entity -> entity == player);
			InventoryViewBuilder<InventoryView> copy = original.copy();

			original.validator(_ -> false);

			assertFalse(((InventoryViewMock) original.build(player)).isValid());
			assertTrue(((InventoryViewMock) copy.build(player)).isValid());
		}

	}

	@Nested
	class MerchantBuilder
	{

		@Test
		void builderNotNull()
		{
			MerchantInventoryViewBuilder<MerchantView> builder = MenuType.MERCHANT.builder();
			assertNotNull(builder);
		}

		@Test
		void titleReturnsSelf()
		{
			MerchantInventoryViewBuilder<MerchantView> builder = MenuType.MERCHANT.builder();
			assertSame(builder, builder.title(Component.text("Merchant Title")));
		}

		@Test
		void copyReturnsDifferentInstance()
		{
			MerchantInventoryViewBuilder<MerchantView> original = MenuType.MERCHANT.builder()
					.title(Component.text("Merchant Copy"));
			MerchantInventoryViewBuilder<MerchantView> copy = original.copy();
			assertNotNull(copy);
			assertNotSame(original, copy);
		}

		@Test
		void merchantThrowsUnimplemented()
		{
			MerchantInventoryViewBuilder<MerchantView> builder = MenuType.MERCHANT.builder();
			assertThrows(UnimplementedOperationException.class, () -> builder.merchant(null));
		}

		@Test
		void checkReachableThrowsUnimplemented()
		{
			MerchantInventoryViewBuilder<MerchantView> builder = MenuType.MERCHANT.builder();
			assertThrows(UnimplementedOperationException.class, () -> builder.checkReachable(true));
		}

		@Test
		void validatorReturnsSelf()
		{
			MerchantInventoryViewBuilder<MerchantView> builder = MenuType.MERCHANT.builder();
			assertSame(builder, builder.validator(_ -> true));
		}

		@Test
		@SuppressWarnings("unchecked")
		void copyPreservesValidator()
		{
			MerchantInventoryViewBuilderMock<MerchantView> original =
					(MerchantInventoryViewBuilderMock<MerchantView>) MenuType.MERCHANT.builder()
							.validator(_ -> false);

			MerchantInventoryViewBuilderMock<MerchantView> copy =
					(MerchantInventoryViewBuilderMock<MerchantView>) original.copy();

			assertSame(original.getValidator(), copy.getValidator());
		}

		@Test
		@SuppressWarnings("unchecked")
		void validatorNullRemovesValidator()
		{
			MerchantInventoryViewBuilderMock<MerchantView> builder =
					(MerchantInventoryViewBuilderMock<MerchantView>) MenuType.MERCHANT.builder()
							.validator(_ -> false)
							.validator(null);

			assertNull(builder.getValidator());
		}

	}

	@Nested
	class Validator
	{

		@Test
		void validValidatorAllowsClick()
		{
			PlayerMock player = server.addPlayer();
			InventoryView view = MenuType.GENERIC_9X1.builder()
					.validator(_ -> true)
					.build(player);
			player.openInventory(view);

			new PlayerSimulation(player).simulateInventoryClick(0);

			assertSame(view, player.getOpenInventory());
			assertThat(server.getPluginManager(), hasFiredFilteredEvent(InventoryClickEvent.class,
					event -> event.getWhoClicked() == player && event.getRawSlot() == 0));
		}

		@Test
		void invalidValidatorClosesOnClick()
		{
			PlayerMock player = server.addPlayer();
			InventoryView view = MenuType.GENERIC_9X1.builder()
					.validator(_ -> false)
					.build(player);
			player.openInventory(view);

			new PlayerSimulation(player).simulateInventoryClick(0);

			assertEquals(InventoryType.CRAFTING, player.getOpenInventory().getType());
			assertThat(server.getPluginManager(), hasFiredFilteredEvent(InventoryCloseEvent.class,
					event -> event.getPlayer() == player && event.getReason() == InventoryCloseEvent.Reason.CANT_USE));
			assertThat(server.getPluginManager(), hasNotFiredEventInstance(InventoryClickEvent.class));
		}

		@Test
		void invalidValidatorClosesOnTick()
		{
			PlayerMock player = server.addPlayer();
			InventoryView view = MenuType.GENERIC_9X1.builder()
					.validator(_ -> false)
					.build(player);
			player.openInventory(view);

			assertSame(view, player.getOpenInventory());
			player.tick();

			assertEquals(InventoryType.CRAFTING, player.getOpenInventory().getType());
			assertThat(server.getPluginManager(), hasFiredFilteredEvent(InventoryCloseEvent.class,
					event -> event.getPlayer() == player && event.getReason() == InventoryCloseEvent.Reason.CANT_USE));
		}

		@Test
		void validValidatorStaysOpenOnTick()
		{
			PlayerMock player = server.addPlayer();
			InventoryView view = MenuType.GENERIC_9X1.builder()
					.validator(_ -> true)
					.build(player);
			player.openInventory(view);

			player.tick();

			assertSame(view, player.getOpenInventory());
			assertThat(server.getPluginManager(), hasNotFiredEventInstance(InventoryCloseEvent.class));
		}

		@Test
		void validatorReceivesBuiltPlayer()
		{
			PlayerMock player = server.addPlayer();
			AtomicReference<HumanEntity> validatedPlayer = new AtomicReference<>();
			InventoryView view = MenuType.GENERIC_9X1.builder()
					.validator(entity ->
					{
						validatedPlayer.set(entity);
						return entity == player;
					})
					.build(player);

			assertTrue(((InventoryViewMock) view).isValid());
			assertSame(player, validatedPlayer.get());
		}

		@Test
		void validatorReevaluatedOnEachTick()
		{
			PlayerMock player = server.addPlayer();
			AtomicBoolean allowed = new AtomicBoolean(true);
			InventoryView view = MenuType.GENERIC_9X1.builder()
					.validator(_ -> allowed.get())
					.build(player);
			player.openInventory(view);

			player.tick();
			assertSame(view, player.getOpenInventory());

			allowed.set(false);
			player.tick();

			assertEquals(InventoryType.CRAFTING, player.getOpenInventory().getType());
			assertThat(server.getPluginManager(), hasFiredFilteredEvent(InventoryCloseEvent.class,
					event -> event.getPlayer() == player && event.getReason() == InventoryCloseEvent.Reason.CANT_USE));
		}

		@Test
		void invalidValidatorBlocksClickAfterBecomingInvalid()
		{
			PlayerMock player = server.addPlayer();
			AtomicBoolean allowed = new AtomicBoolean(true);
			InventoryView view = MenuType.GENERIC_9X1.builder()
					.validator(_ -> allowed.get())
					.build(player);
			player.openInventory(view);

			allowed.set(false);
			new PlayerSimulation(player).simulateInventoryClick(0);

			assertEquals(InventoryType.CRAFTING, player.getOpenInventory().getType());
			assertThat(server.getPluginManager(), hasFiredFilteredEvent(InventoryCloseEvent.class,
					event -> event.getPlayer() == player && event.getReason() == InventoryCloseEvent.Reason.CANT_USE));
			assertThat(server.getPluginManager(), hasNotFiredEventInstance(InventoryClickEvent.class));
		}

		@Test
		void invalidValidatorDoesNotCloseDifferentOpenView()
		{
			PlayerMock player = server.addPlayer();
			InventoryView currentView = player.getOpenInventory();
			InventoryView invalidView = MenuType.GENERIC_9X1.builder()
					.validator(_ -> false)
					.build(player);

			new PlayerSimulation(player).simulateInventoryClick(invalidView, ClickType.LEFT, 0);

			assertSame(currentView, player.getOpenInventory());
			assertThat(server.getPluginManager(), hasNotFiredEventInstance(InventoryCloseEvent.class));
			assertThat(server.getPluginManager(), hasNotFiredEventInstance(InventoryClickEvent.class));
		}

		@Test
		void setValidatorNullClearsValidation()
		{
			PlayerMock player = server.addPlayer();
			InventoryViewMock view = (InventoryViewMock) MenuType.GENERIC_9X1.builder()
					.validator(_ -> false)
					.build(player);

			assertFalse(view.isValid());
			view.setValidator(null);
			assertTrue(view.isValid());
		}

	}

}
