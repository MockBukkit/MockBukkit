package io.papermc.paper.command.brigadier.argument;

import com.google.common.collect.Range;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.entity.LookAnchor;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.GameMode;
import org.bukkit.HeightMap;
import org.bukkit.NamespacedKey;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.inventory.ItemType;
import org.bukkit.scoreboard.DisplaySlot;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkitExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockBukkitExtension.class)
class VanillaArgumentProviderMockTest
{

	@Nested
	class Time
	{

		@Test
		void parsesValueAtMinimum() throws CommandSyntaxException
		{
			StringReader reader = new StringReader("10");

			assertEquals(10, ArgumentTypes.time(10).parse(reader));
			assertEquals(2, reader.getCursor());
		}

		@Test
		void rejectsValueBelowMinimum()
		{
			StringReader reader = new StringReader("9");

			assertThrows(CommandSyntaxException.class, () -> ArgumentTypes.time(10).parse(reader));
		}
	}

	@Nested
	class IntegerRange
	{

		@Test
		void parsesExactValue() throws CommandSyntaxException
		{
			Range<Integer> actual = ArgumentTypes.integerRange().parse(new StringReader("5")).range();

			assertEquals(Range.closed(5, 5), actual);
		}

		@Test
		void parsesOpenAndBoundedRanges() throws CommandSyntaxException
		{
			assertEquals(Range.closed(1, 5), ArgumentTypes.integerRange().parse(new StringReader("1..5")).range());
			assertEquals(Range.atMost(5), ArgumentTypes.integerRange().parse(new StringReader("..5")).range());
			assertEquals(Range.atLeast(1), ArgumentTypes.integerRange().parse(new StringReader("1..")).range());
		}

		@Test
		void rejectsEmptyAndSwappedRanges()
		{
			assertThrows(CommandSyntaxException.class, () -> ArgumentTypes.integerRange().parse(new StringReader("..")));
			assertThrows(CommandSyntaxException.class, () -> ArgumentTypes.integerRange().parse(new StringReader("5..1")));
		}
	}

	@Nested
	class DoubleRange
	{

		@Test
		void parsesExactAndBoundedRanges() throws CommandSyntaxException
		{
			assertEquals(Range.closed(2.5, 2.5), ArgumentTypes.doubleRange().parse(new StringReader("2.5")).range());
			assertEquals(Range.closed(0.5, 1.5), ArgumentTypes.doubleRange().parse(new StringReader(".5..1.5")).range());
			assertEquals(Range.closed(1.5, 5.5), ArgumentTypes.doubleRange().parse(new StringReader("1.5..5.5")).range());
		}

		@Test
		void parsesOpenEndedRanges() throws CommandSyntaxException
		{
			assertEquals(Range.atMost(5.5), ArgumentTypes.doubleRange().parse(new StringReader("..5.5")).range());
			assertEquals(Range.atLeast(1.5), ArgumentTypes.doubleRange().parse(new StringReader("1.5..")).range());
		}
	}

	@Nested
	class HeightMapType
	{

		@Test
		void parsesEnumValue() throws CommandSyntaxException
		{
			assertEquals(HeightMap.WORLD_SURFACE, ArgumentTypes.heightMap().parse(new StringReader("world_surface")));
		}

		@Test
		void rejectsUnknownValue()
		{
			assertThrows(CommandSyntaxException.class, () -> ArgumentTypes.heightMap().parse(new StringReader("unknown")));
		}
	}

	@Nested
	class EntityAnchor
	{

		@Test
		void parsesEnumValue() throws CommandSyntaxException
		{
			assertEquals(LookAnchor.EYES, ArgumentTypes.entityAnchor().parse(new StringReader("eyes")));
		}
	}

	@Nested
	class TemplateMirror
	{

		@Test
		void parsesEnumValue() throws CommandSyntaxException
		{
			assertEquals(Mirror.FRONT_BACK, ArgumentTypes.templateMirror().parse(new StringReader("front_back")));
		}
	}

	@Nested
	class TemplateRotation
	{

		@Test
		void parsesEnumValue() throws CommandSyntaxException
		{
			assertEquals(StructureRotation.CLOCKWISE_90, ArgumentTypes.templateRotation().parse(new StringReader("clockwise_90")));
		}
	}

	@Nested
	class GameModeType
	{

		@Test
		void parsesEnumNameAndAlias() throws CommandSyntaxException
		{
			assertEquals(GameMode.SPECTATOR, ArgumentTypes.gameMode().parse(new StringReader("spectator")));
			assertEquals(GameMode.SURVIVAL, ArgumentTypes.gameMode().parse(new StringReader("s")));
		}
	}

	@Nested
	class ScoreboardDisplaySlot
	{

		@Test
		void parsesDisplaySlotId() throws CommandSyntaxException
		{
			assertEquals(DisplaySlot.SIDEBAR_TEAM_DARK_RED,
					ArgumentTypes.scoreboardDisplaySlot().parse(new StringReader("sidebar.team.dark_red")));
		}
	}

	@Nested
	class KeyArgument
	{

		@Test
		void parsesNamespacedAndDefaultNamespaceKeys() throws CommandSyntaxException
		{
			assertEquals(Key.key("minecraft:stone"), ArgumentTypes.key().parse(new StringReader("stone")));
			assertEquals(Key.key("custom:item"), ArgumentTypes.key().parse(new StringReader("custom:item")));
		}

		@Test
		void rejectsInvalidKey()
		{
			assertThrows(CommandSyntaxException.class, () -> ArgumentTypes.key().parse(new StringReader("Bad:Name")));
		}
	}

	@Nested
	class NamespacedKeyArgument
	{

		@Test
		void parsesNamespacedAndDefaultNamespaceKeys() throws CommandSyntaxException
		{
			assertEquals(NamespacedKey.minecraft("stone"),
					ArgumentTypes.namespacedKey().parse(new StringReader("stone")));
			assertEquals(new NamespacedKey("custom", "item"),
					ArgumentTypes.namespacedKey().parse(new StringReader("custom:item")));
		}

		@Test
		void rejectsInvalidKey()
		{
			assertThrows(CommandSyntaxException.class,
					() -> ArgumentTypes.namespacedKey().parse(new StringReader("Bad:Name")));
		}
	}

	@Nested
	class ResourceKeyArgument
	{

		@Test
		void createsRegistryTypedKey() throws CommandSyntaxException
		{
			TypedKey<ItemType> actual = ArgumentTypes.resourceKey(RegistryKey.ITEM)
					.parse(new StringReader("custom:item"));

			assertEquals(RegistryKey.ITEM, actual.registryKey());
			assertEquals(Key.key("custom:item"), actual.key());
		}
	}

	@Nested
	class ResourceArgument
	{

		@Test
		void resolvesRegistryValue() throws CommandSyntaxException
		{
			ItemType expected = RegistryAccess.registryAccess().getRegistry(RegistryKey.ITEM)
					.getOrThrow(Key.key("minecraft:diamond_sword"));

			assertEquals(expected, ArgumentTypes.resource(RegistryKey.ITEM)
					.parse(new StringReader("diamond_sword")));
		}

		@Test
		void rejectsUnknownRegistryValue()
		{
			assertThrows(CommandSyntaxException.class, () -> ArgumentTypes.resource(RegistryKey.ITEM)
					.parse(new StringReader("minecraft:not_a_real_item")));
		}
	}

}
