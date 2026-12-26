package org.mockbukkit.mockbukkit.inventory;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonObject;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.persistence.PersistentDataContainerView;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionType;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;
import org.mockbukkit.mockbukkit.exception.IncompatiblePaperVersionException;
import org.mockbukkit.mockbukkit.exception.ItemMetaInitException;
import org.mockbukkit.mockbukkit.exception.ItemSerializationException;
import org.mockbukkit.mockbukkit.exception.UnimplementedOperationException;
import org.mockbukkit.mockbukkit.inventory.meta.ItemMetaMock;
import org.mockbukkit.mockbukkit.persistence.PersistentDataContainerViewMock;
import org.mockbukkit.mockbukkit.util.NbtParser;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;


@DelegateDeserialization(ItemStack.class)
public class ItemStackMock extends ItemStack
{

	private static final String FIELD_AMOUNT = "amount";
	private static final String FIELD_MATERIAL = "type";

	public static final String PROPERTY_SCHEMA_VERSION = "schema_version";
	public static final Map<String, String> RENAME_JSON_PROPERTY = ImmutableMap.ofEntries(
		toMinecraft(ItemMetaMock.DAMAGE),
		toMinecraft(ItemMetaMock.MAX_DAMAGE),
		toMinecraft(ItemMetaMock.REPAIR_COST),
		toMinecraft(ItemMetaMock.ENCHANTMENTS),
		toMinecraft(ItemMetaMock.LORE),
		toMinecraft(ItemMetaMock.UNBREAKABLE),
		Map.entry(ItemMetaMock.DISPLAY_NAME, "minecraft:custom_name")
	);

	private static Map.Entry<String, String> toMinecraft(final String key)
	{
		String newName = key.toLowerCase(Locale.ROOT);
		newName = newName.replace("-", "_");
		return Map.entry(key, NamespacedKey.minecraft(newName).asString());
	}

	@NonNull
	@ApiStatus.Internal
	public static ItemStackMock fromJson(@NonNull JsonObject json)
	{
		Preconditions.checkNotNull(json, "json cannot be null");

		int amountValue = json.get(FIELD_AMOUNT).getAsInt();
		NamespacedKey materialKey = NamespacedKey.fromString(json.get(FIELD_MATERIAL).getAsString());
		Preconditions.checkArgument(materialKey != null, "Material field does not exist");

		try
		{
			Material materialValue = Material.valueOf(materialKey.getKey().toUpperCase(Locale.ROOT));
			return new ItemStackMock(materialValue, amountValue);
		} catch (IllegalArgumentException e)
		{
			throw new IncompatiblePaperVersionException(e);
		}
	}

	private final Map<DataComponentType, Object> components = new HashMap<>();

	private ItemType type = ItemTypeMock.AIR;
	private int amount = 1;
	private ItemMeta itemMeta;
	private short durability = -1;

	private static final ItemStackMock EMPTY = new ItemStackMock((Void) null);
	private static final String ITEM_META_INITIALIZATION_ERROR = "Failed to instanciate item meta class ";

	// Items whose translation key gains the ".effect.empty" suffix when no effect is present.
	private static final Set<Material> EMPTY_EFFECT_ITEMS = Set.of(Material.POTION, Material.SPLASH_POTION, Material.TIPPED_ARROW, Material.LINGERING_POTION);

	//Utility
	protected ItemStackMock()
	{
	}

	public ItemStackMock(@NotNull Material type)
	{
		this(type, 1);
	}

	public ItemStackMock(@NotNull ItemStack stack) throws IllegalArgumentException
	{
		this.type = stack.getType().asItemType();
		this.amount = stack.getAmount();
		this.durability = initDurability(this.type);
		setItemMeta(stack.getItemMeta());
	}

	public ItemStackMock(@NotNull Material type, int amount)
	{
		this.type = type.asItemType();
		this.amount = amount;
		this.durability = initDurability(this.type);
		this.itemMeta = findItemMeta(type);
	}

	private ItemStackMock(@Nullable Void v)
	{
		this.type = ItemTypeMock.AIR;
		this.durability = initDurability(type);
		this.amount = 0;
		this.itemMeta = null;
	}

	private ItemStackMock(@NotNull ItemType type)
	{
		this.type = type;
		this.durability = initDurability(type);
		this.itemMeta = findItemMeta(type.asMaterial());
	}

	/**
	 * By some reason paper differentiates between an item with durability set and one without durability set
	 */
	private short initDurability(ItemType type)
	{
		if (type == null || type.getMaxDurability() == 0)
		{
			return -1;
		}
		return 0;
	}

	@Override
	public void setType(@NotNull Material type)
	{
		if (!type.isItem() || type.isAir())
		{
			this.type = ItemType.AIR;
			this.itemMeta = null;
			this.durability = initDurability(this.type);
			return;
		}
		if (type != this.type.asMaterial())
		{
			this.type = type.asItemType();
			if (this.itemMeta == null)
			{
				this.itemMeta = findItemMeta(type);
			}
			else
			{
				this.itemMeta = Bukkit.getItemFactory().asMetaFor(this.itemMeta, type);
			}
			if (this.durability == 0)
			{
				this.durability = initDurability(this.type);
				((Damageable) this.itemMeta).resetDamage();
			}
			else
			{
				setDurability(this.durability);
			}
		}
	}

	@NotNull
	public Material getType()
	{
		return this.type.asMaterial();
	}

	@Override
	public int getAmount()
	{
		return this.amount;
	}

	@Override
	public void setAmount(int amount)
	{
		this.amount = amount;
	}

	@Override
	public boolean isEmpty()
	{
		return this == EMPTY || this.type == ItemTypeMock.AIR || this.amount <= 0;
	}

	@Override
	public boolean setItemMeta(@Nullable ItemMeta itemMeta)
	{
		if (itemMeta == null || ItemType.AIR.equals(this.type))
		{
			this.itemMeta = findItemMeta(getType());
			this.durability = initDurability(this.type);
			return true;
		}
		if (!Bukkit.getItemFactory().isApplicable(itemMeta, this))
		{
			return false;
		}

		itemMeta = Bukkit.getItemFactory().asMetaFor(itemMeta, this);
		if (itemMeta == null)
		{
			return true;
		}
		this.itemMeta = itemMeta;

		if (this.itemMeta instanceof Damageable damageable)
		{
			short defaultDurability = initDurability(this.type);
			if (!damageable.hasDamageValue())
			{
				durability = defaultDurability;
			}
			else
			{
				short value = (short) Math.min(Short.MAX_VALUE, damageable.getDamage());
				setDurability(value);
				if (durability == defaultDurability)
				{
					damageable.resetDamage();
				}
			}
		}
		return true;
	}

	@Override
	public ItemMeta getItemMeta()
	{
		return this.itemMeta != null ? this.itemMeta.clone() : null;
	}

	@Override
	public boolean hasItemMeta()
	{
		return this.itemMeta != null && !Bukkit.getItemFactory().equals(itemMeta, null);
	}

	@Override
	public @NotNull Component effectiveName()
	{
		ItemMeta meta = this.itemMeta;
		if (isEmpty() || meta == null)
		{
			// no item: air, or a block that is no item
			return Component.empty();
		}
		// As Paper: the hover name in the colour of the rarity, in italics when it is a custom name
		Component name = Component.empty().append(hoverName(this.type, meta)).color(rarity(this.type, meta).color());
		return meta.hasCustomName() ? name.decorate(TextDecoration.ITALIC) : name;
	}

	/**
	 * Gets the name shown when hovering an item: its custom name, the title of a written book, or else its item name.
	 *
	 * @param type The type of the item.
	 * @param meta The meta of the item.
	 * @return The hover name of the item.
	 */
	static @NotNull Component hoverName(@NotNull ItemType type, @NotNull ItemMeta meta)
	{
		if (meta.hasCustomName())
		{
			return Objects.requireNonNull(meta.customName());
		}
		if (meta instanceof BookMeta book && type == ItemType.WRITTEN_BOOK && book.hasTitle()
				&& !Objects.requireNonNull(book.getTitle()).isBlank())
		{
			return Component.text(book.getTitle());
		}
		return itemName(type, meta);
	}

	/**
	 * Gets the item name of an item: a player head named after its owner, a potion after its effect, or else the
	 * item name of its meta or the translation of its type.
	 *
	 * @param type The type of the item.
	 * @param meta The meta of the item.
	 * @return The item name of the item.
	 */
	static @NotNull Component itemName(@NotNull ItemType type, @NotNull ItemMeta meta)
	{
		String translationKey = type.translationKey();
		if (meta instanceof SkullMeta skull
				&& skull.getPlayerProfile() != null
				&& skull.getPlayerProfile().getName() != null
				&& type == ItemType.PLAYER_HEAD)
		{
			return Component.translatable(translationKey + ".named", Component.text(skull.getPlayerProfile().getName()));
		}
		if (meta instanceof PotionMeta potion)
		{
			return Component.translatable(translationKey + ".effect." + potionName(potion));
		}
		return meta.hasItemName() ? meta.itemName() : Component.translatable(translationKey);
	}

	/**
	 * Gets the name of the effect of a potion, as used in its translation key: its custom potion name, the name of its
	 * base type without the long or strong variant, or {@code empty} without a base type.
	 *
	 * @param potion The meta of the potion.
	 * @return The name of the effect of the potion.
	 */
	static @NotNull String potionName(@NotNull PotionMeta potion)
	{
		if (potion.hasCustomPotionName())
		{
			return Objects.requireNonNull(potion.getCustomPotionName());
		}
		PotionType type = potion.getBasePotionType();
		if (type == null)
		{
			return "empty";
		}
		// the long and strong variants share the name of their potion
		return type.getKey().getKey().replaceFirst("^(long|strong)_", "");
	}

	/**
	 * Gets the rarity of an item: the rarity of its meta or else of its type, raised when the item is enchanted.
	 *
	 * @param type The type of the item.
	 * @param meta The meta of the item.
	 * @return The rarity of the item.
	 */
	static @NotNull ItemRarity rarity(@NotNull ItemType type, @NotNull ItemMeta meta)
	{
		ItemRarity rarity = meta.hasRarity()
				? meta.getRarity()
				: Objects.requireNonNullElse(type.getItemRarity(), ItemRarity.COMMON);
		if (!meta.hasEnchants())
		{
			return rarity;
		}
		// an enchanted item is rarer, as on a server
		return switch (rarity)
		{
		case COMMON, UNCOMMON -> ItemRarity.RARE;
		case RARE -> ItemRarity.EPIC;
		default -> rarity;
		};
	}

	@Override
	public int getMaxStackSize()
	{
		if (this.itemMeta == null)
		{
			return 0;
		}

		return this.itemMeta.hasMaxStackSize() ? this.itemMeta.getMaxStackSize() : this.type.getMaxStackSize();
	}

	@Override
	public short getDurability()
	{
		if (this.type == ItemType.AIR)
		{
			return -1;
		}

		return (short) Math.max(this.durability, 0);
	}

	@Override
	public void setDurability(short durability)
	{
		short oldDurability = this.durability;
		this.durability = (short) Math.min(Math.max(durability, 0), this.type.getMaxDurability());
		if ((this.itemMeta instanceof Damageable damageable) && this.durability != oldDurability)
		{
			damageable.setDamage(this.durability);
		}
	}

	@Override
	public void addUnsafeEnchantment(@NotNull Enchantment ench, int level)
	{
		Preconditions.checkArgument(ench != null, "Enchantment cannot be null");

		if (this.itemMeta != null)
		{
			this.itemMeta.addEnchant(ench, level, true);
		}
	}

	@Override
	public int getEnchantmentLevel(Enchantment ench)
	{
		Preconditions.checkArgument(ench != null, "Enchantment cannot be null");

		final ItemMeta meta = this.itemMeta;
		Preconditions.checkNotNull(meta, "Meta must not be null");

		return meta.getEnchantLevel(ench);
	}

	@Override
	public @NotNull Map<Enchantment, Integer> getEnchantments()
	{
		return this.hasItemMeta() ? itemMeta.getEnchants() : Map.of();
	}

	@Override
	public boolean isSimilar(@Nullable ItemStack stack)
	{
		if (stack == null)
		{
			return false;
		}
		if (!(stack instanceof final ItemStackMock bukkit))
		{
			return stack.isSimilar(this);
		}
		if (this == bukkit)
		{
			return true;
		}
		return this.type == bukkit.type && hasSimilarItemMeta(stack.getItemMeta());
	}

	/**
	 * Validate that the item meta is equal for both items.
	 *
	 * @param itemMeta The item meta to be validated.
	 *
	 * @return {@code true} if equal, or {@code false} otherwise.
	 */
	private boolean hasSimilarItemMeta(@Nullable ItemMeta itemMeta)
	{
		if (this.itemMeta == null)
		{
			return itemMeta == null;
		}

		return this.itemMeta.equals(itemMeta);
	}

	private final PersistentDataContainerView pdcView = new PersistentDataContainerViewMock()
	{
		@Override
		public <P, C> @Nullable C get(@NotNull NamespacedKey key, @NotNull PersistentDataType<P, C> type)
		{
			if (itemMeta == null)
			{
				return null;
			}

			return itemMeta.getPersistentDataContainer().get(key, type);
		}

		@Override
		public <P, C> boolean has(@NotNull NamespacedKey key, @NotNull PersistentDataType<P, C> type)
		{
			if (itemMeta == null)
			{
				return false;
			}

			return itemMeta.getPersistentDataContainer().has(key, type);
		}

		@Override
		public @NotNull Set<NamespacedKey> getKeys()
		{
			if (itemMeta == null)
			{
				return Set.of();
			}

			return itemMeta.getPersistentDataContainer().getKeys();
		}

		@Override
		public int getSize()
		{
			if (itemMeta == null)
			{
				return 0;
			}

			return itemMeta.getPersistentDataContainer().getSize();
		}
	};

	@Override
	public @NotNull PersistentDataContainerView getPersistentDataContainer()
	{
		return pdcView;
	}

	@Override
	public boolean editPersistentDataContainer(@NotNull Consumer<PersistentDataContainer> consumer)
	{
		if (itemMeta == null)
		{
			return false;
		}

		consumer.accept(itemMeta.getPersistentDataContainer());
		return true;
	}

	@Override
	public @NotNull ItemStack withType(@NotNull Material type)
	{
		ItemStackMock item = new ItemStackMock(type, getAmount());
		if (this.durability != -1)
		{
			item.setDurability(this.durability);
		}
		item.setItemMeta(this.itemMeta);

		return item;
	}

	@Override
	public boolean containsEnchantment(@NotNull Enchantment ench)
	{
		if (this.itemMeta == null)
		{
			return false;
		}

		return this.itemMeta.getEnchants().containsKey(ench);
	}

	@Override
	public int removeEnchantment(@NotNull Enchantment ench)
	{
		if (this.itemMeta == null)
		{
			return 0;
		}

		int level = this.itemMeta.getEnchantLevel(ench);
		this.itemMeta.removeEnchant(ench);
		return level;
	}

	@Override
	public void removeEnchantments()
	{
		if (this.itemMeta == null)
		{
			return;
		}

		this.itemMeta.removeEnchantments();
	}

	@Override
	public int getMaxItemUseDuration(@NotNull LivingEntity entity)
	{
		//TODO
		throw new UnimplementedOperationException();
	}

	public static ItemStack empty()
	{
		return EMPTY.clone();
	}

	@SuppressWarnings("MethodDoesntCallSuperMethod")
	@Override
	public @NotNull ItemStack clone()
	{
		return new ItemStackMock(this);
	}

	@Override
	public @Nullable <T> T getData(DataComponentType.@NotNull Valued<T> type)
	{
		return (T) this.components.get(type);
	}

	@Override
	public boolean hasData(@NotNull DataComponentType type)
	{
		return this.components.containsKey(type);
	}

	@Override
	public @Unmodifiable Set<@NotNull DataComponentType> getDataTypes()
	{
		return this.components.keySet();
	}

	@Override
	public <T> void setData(DataComponentType.@NotNull Valued<T> type, @NonNull T value)
	{
		this.components.put(type, value);
	}

	@Override
	public void setData(DataComponentType.@NotNull NonValued type)
	{
		this.components.put(type, null);
	}

	@Override
	public void unsetData(@NotNull DataComponentType type)
	{
		this.components.remove(type);
	}

	@Override
	public void resetData(@NotNull DataComponentType type)
	{
		// TODO:
		throw new UnimplementedOperationException();
	}

	@Override
	public void copyDataFrom(@NotNull ItemStack source, @NotNull Predicate<@NotNull DataComponentType> filter)
	{
		Preconditions.checkArgument(source != null, "source cannot be null");
		Preconditions.checkArgument(filter != null, "filter cannot be null");

		if (isEmpty() || source.isEmpty())
		{
			return;
		}

		// TODO:
		throw new UnimplementedOperationException();
	}

	@Override
	public boolean isDataOverridden(@NotNull DataComponentType type)
	{
		return !isEmpty() && this.components.containsKey(type);
	}

	@Override
	public boolean matchesWithoutData(@NotNull ItemStack item, @NotNull Set<@NotNull DataComponentType> excludeTypes, boolean ignoreCount)
	{
		// TODO:
		throw new UnimplementedOperationException();
	}

	@Override
	public boolean equals(Object obj)
	{
		if (obj == null)
		{
			return false;
		}
		if (!(obj instanceof ItemStack stack))
		{
			return false;
		}
		if (stack instanceof ItemStackMock bukkit)
		{
			return isSimilar(bukkit) && this.getAmount() == bukkit.getAmount() && this.getDurability() == bukkit.getDurability() && Objects.equals(this.getItemMeta(), bukkit.getItemMeta());
		}
		else
		{
			// will delegate back to this method / no stack overflow as obj then will be item stack mock instance
			return stack.equals(this);
		}
	}

	@Override
	public int hashCode()
	{
		if (type == ItemType.AIR && this != EMPTY)
		{
			return EMPTY.hashCode();
		}
		else
		{
			int hash = Objects.hash(type, durability, lore(), getEnchantments());
			hash = hash * 31 + this.getAmount();
			return hash;
		}
	}

	private static @Nullable ItemMeta findItemMeta(Material material)
	{
		if (!material.isItem() || material == Material.AIR)
		{
			return null;
		}
		final Class<? extends ItemMeta> itemMetaClass = material.asItemType().getItemMetaClass();
		if (ItemMetaMock.class.isAssignableFrom(itemMetaClass))
		{
			try
			{
				for (var ctor : itemMetaClass.getDeclaredConstructors())
				{
					if (ctor.getParameterCount() == 1 && ctor.getParameters()[0].getType() == Material.class)
					{
						return (ItemMeta) ctor.newInstance(material);
					}
				}
				return itemMetaClass.getConstructor().newInstance();
			}
			catch (InstantiationException | IllegalAccessException | InvocationTargetException |
				   NoSuchMethodException e)
			{
				throw new ItemMetaInitException(ITEM_META_INITIALIZATION_ERROR + itemMetaClass, e);
			}
		}
		return new ItemMetaMock();
	}

	@NotNull
	public static ItemStack deserialize(@NotNull Map<String, Object> args)
	{
		// TODO: Paper has a conditional check here to validate if the "schema_version"
		// exists, and if not the item is assumed as legacy. We don't have that implemented.
		return deserializeStack(args);
	}

	@NotNull
	public static ItemStack deserializeStack(@NotNull Map<String, Object> args)
	{
		// Parse id using NbtParser to accept string names and avoid manual casting
		NamespacedKey key = NbtParser.parseNamespacedKey(args.get("id"));
		if (key == null)
		{
			throw new IllegalArgumentException("id must be a NamespacedKey string");
		}

		Material material = Registry.MATERIAL.get(key);

		// If it's air or unknown material, return an empty stack early before reading count
		if (material == null || material.isAir())
		{
			return ItemStackMock.empty();
		}

		// Parse count using NbtParser (accepts numbers or numeric strings)
		Integer amountParsed = NbtParser.parseInteger(args.get("count"));
		if (amountParsed == null)
		{
			throw new IllegalArgumentException("count is missing or not a number");
		}
		final int amount = amountParsed;

		// Parse a defensive copy of components using NbtParser.parseMap
		Map<String, Object> components = NbtParser.parseMap(args.get("components"), String::valueOf, o -> o);

		// Rename legacy keys in the copied components map
		if (components != null)
		{
			for (Map.Entry<String, String> entry : RENAME_JSON_PROPERTY.entrySet())
			{
				String originalName = entry.getValue();
				String newName = entry.getKey();

				// Skip the key if it does not exist
				if (!components.containsKey(originalName))
				{
					continue;
				}

				var value = components.get(originalName);
				components.put(newName, value);
				components.remove(originalName);
			}
		}

		@NotNull ItemStack itemstack = ItemStack.of(material, amount);
		if (components != null)
		{
			try
			{
				@Nullable ItemMeta meta = SerializableMeta.deserialize(components);
				Preconditions.checkArgument(meta != null, "Invalid item meta type");
				itemstack.setItemMeta(meta);
			}
			catch (Exception e)
			{
				throw new IllegalArgumentException("Error while deserializing item meta", e);
			}
		}

		return itemstack;
	}

	@Override
	public @NotNull Map<String, Object> serialize()
	{
		int dataVersion = Bukkit.getUnsafe().getDataVersion();
		if (isEmpty())
		{
			return Map.of(
					"id", "minecraft:air",
					"DataVersion", dataVersion,
					PROPERTY_SCHEMA_VERSION, 1);
		}

		Map<String, Object> result = new HashMap<>();
		result.put("id", getType().getKey().asString());
		result.put("count", getAmount());
		result.put("DataVersion", dataVersion);
		result.put(PROPERTY_SCHEMA_VERSION, 1);

		Map<String, Object> serializedMeta = getItemMeta().serialize();
		if (serializedMeta.size() > 1) // Ignore the meta-type
		{
			for (Map.Entry<String, String> entry : RENAME_JSON_PROPERTY.entrySet())
			{
				String originalName = entry.getKey();
				String newName = entry.getValue();

				// Skip the key if it does not exist
				if (!serializedMeta.containsKey(originalName))
				{
					continue;
				}

				var value = serializedMeta.get(originalName);
				serializedMeta.put(newName, value);
				serializedMeta.remove(originalName);
			}
			result.put("components", serializedMeta);
		}

		return result;
	}

	@Override
	public byte @NotNull [] serializeAsBytes()
	{
		Preconditions.checkNotNull(getType().asItemType(),
				"Items without corresponding ItemType are currently not supported");
		Preconditions.checkArgument(getType() != Material.AIR, "air cannot be serialized");
		final ByteArrayOutputStream bao = new ByteArrayOutputStream();
		try
		{
			@NotNull Map<String, Object> stack = serialize();
			final ObjectOutputStream oos = new BukkitObjectOutputStream(bao);
			oos.writeObject(stack);
			return bao.toByteArray();
		}
		catch (IOException e)
		{
			throw new ItemSerializationException(e);
		}
	}

	@Override
	public @NotNull String translationKey()
	{
		Material material = getType();
		String key;
		if (material.isItem())
		{
			key = material.getItemTranslationKey();
		}
		else if (material.isBlock())
		{
			key = material.getBlockTranslationKey();
		}
		else
		{
			return material.getKey().asString();
		}

		if (EMPTY_EFFECT_ITEMS.contains(material))
		{
			key = key + ".effect.empty";
		}
		return key;
	}

}
