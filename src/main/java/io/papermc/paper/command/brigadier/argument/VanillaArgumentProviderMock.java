package io.papermc.paper.command.brigadier.argument;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import io.papermc.paper.command.brigadier.argument.predicate.BlockInWorldPredicate;
import io.papermc.paper.command.brigadier.argument.predicate.ItemStackPredicate;
import io.papermc.paper.command.brigadier.argument.range.DoubleRangeProvider;
import io.papermc.paper.command.brigadier.argument.range.IntegerRangeProvider;
import io.papermc.paper.command.brigadier.argument.resolvers.AngleResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.BlockPositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.ColumnBlockPositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.ColumnFinePositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.FinePositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.PlayerProfileListResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.RotationResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.EntitySelectorArgumentResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.entity.LookAnchor;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.GameMode;
import org.bukkit.HeightMap;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.mockbukkit.mockbukkit.command.brigadier.argument.EnumArgumentTypeMock;
import org.mockbukkit.mockbukkit.command.brigadier.argument.KeyArgumentTypeMock;
import org.mockbukkit.mockbukkit.command.brigadier.argument.PatternArgumentTypeMock;
import org.mockbukkit.mockbukkit.command.brigadier.argument.PlayerArgumentTypeMock;
import org.mockbukkit.mockbukkit.command.brigadier.argument.RangeArgumentTypeMock;
import org.mockbukkit.mockbukkit.exception.UnimplementedOperationException;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@NullMarked
@SuppressWarnings("UnstableApiUsage")
public class VanillaArgumentProviderMock implements VanillaArgumentProvider
{

	@Override
	public ArgumentType<Component> component()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<Key> key()
	{
		return new KeyArgumentTypeMock<>(VanillaArgumentProviderMock::parseKey);
	}

	@Override
	public ArgumentType<Integer> time(int min)
	{
		return IntegerArgumentType.integer(min);
	}

	@Override
	public ArgumentType<Style> style()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public <T> ArgumentType<T> resource(RegistryKey<T> registryKey)
	{
		return new KeyArgumentTypeMock<>(input -> parseNamespacedKey(input)
				.flatMap(key -> getRegistryValue(registryKey, key)));
	}

	@Override
	public <T> ArgumentType<TypedKey<T>> resourceKey(RegistryKey<T> registryKey)
	{
		return new KeyArgumentTypeMock<>(input -> parseKey(input).map(registryKey::typedKey));
	}

	@Override
	public ArgumentType<SignedMessageResolver> signedMessage()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<EntitySelectorArgumentResolver> entity()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<HeightMap> heightMap()
	{
		return new EnumArgumentTypeMock<>(HeightMap.class);
	}

	@Override
	public ArgumentType<TextColor> hexColor()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<BlockState> blockState()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<LookAnchor> entityAnchor()
	{
		return new EnumArgumentTypeMock<>(LookAnchor.class);
	}

	@Override
	public ArgumentType<RotationResolver> rotation()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<PlayerProfileListResolver> playerProfiles()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<Mirror> templateMirror()
	{
		return new EnumArgumentTypeMock<>(Mirror.class);
	}

	@Override
	public ArgumentType<DoubleRangeProvider> doubleRange()
	{
		return new RangeArgumentTypeMock<>(DoubleArgumentType.doubleArg(), range -> () -> range);
	}

	@Override
	public ArgumentType<IntegerRangeProvider> integerRange()
	{
		return new RangeArgumentTypeMock<>(IntegerArgumentType.integer(), range -> () -> range);
	}

	@Override
	public ArgumentType<ColumnFinePositionResolver> columnFinePosition(boolean centerIntegers)
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<StructureRotation> templateRotation()
	{
		return new EnumArgumentTypeMock<>(StructureRotation.class);
	}

	@Override
	public ArgumentType<BlockPositionResolver> blockPosition()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<FinePositionResolver> finePosition(boolean centerIntegers)
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<ItemStackPredicate> itemStackPredicate()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<Criteria> objectiveCriteria()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<GameMode> gameMode()
	{
		return new EnumArgumentTypeMock<>(Map.ofEntries(
				Map.entry("survival", GameMode.SURVIVAL),
				Map.entry("s", GameMode.SURVIVAL),
				Map.entry("creative", GameMode.CREATIVE),
				Map.entry("c", GameMode.CREATIVE),
				Map.entry("adventure", GameMode.ADVENTURE),
				Map.entry("a", GameMode.ADVENTURE),
				Map.entry("spectator", GameMode.SPECTATOR),
				Map.entry("sp", GameMode.SPECTATOR)
		));
	}

	@Override
	public ArgumentType<AxisSet> axes()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<EntitySelectorArgumentResolver> entities()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<World> world()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<PlayerSelectorArgumentResolver> player()
	{
		return new PlayerArgumentTypeMock();
	}

	@Override
	public ArgumentType<PlayerSelectorArgumentResolver> players()
	{
		return new PlayerArgumentTypeMock(false);
	}

	@Override
	public ArgumentType<UUID> uuid()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<NamedTextColor> namedColor()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<ItemStack> itemStack()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<AngleResolver> angle()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<DisplaySlot> scoreboardDisplaySlot()
	{
		return new EnumArgumentTypeMock<>(DisplaySlot.class, DisplaySlot::getId);
	}

	@Override
	public ArgumentType<ColumnBlockPositionResolver> columnBlockPosition()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<BlockInWorldPredicate> blockInWorldPredicate()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public ArgumentType<NamespacedKey> namespacedKey()
	{
		return new KeyArgumentTypeMock<>(VanillaArgumentProviderMock::parseNamespacedKey);
	}

	@Override
	public ArgumentType<String> pattern(Pattern pattern, @Nullable Component errorMessage)
	{
		return new PatternArgumentTypeMock(pattern, errorMessage);
	}

	private static Optional<Key> parseKey(String input)
	{
		try
		{
			return Optional.of(Key.key(input));
		}
		catch (InvalidKeyException exception)
		{
			return Optional.empty();
		}
	}

	private static Optional<NamespacedKey> parseNamespacedKey(String input)
	{
		return Optional.ofNullable(NamespacedKey.fromString(input));
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static <T> Optional<T> getRegistryValue(RegistryKey<T> registryKey, NamespacedKey key)
	{
		Registry registry = RegistryAccess.registryAccess().getRegistry((RegistryKey) registryKey);
		return Optional.ofNullable((T) registry.get(key));
	}

}
