package io.papermc.paper.datacomponent.item;

import io.papermc.paper.registry.set.RegistryKeySet;
import net.kyori.adventure.key.Key;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.EquipmentSlot;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

@NullMarked
@SuppressWarnings({ "NonExtendableApiUsage", "UnstableApiUsage" })
public record EquipableMock(EquipmentSlot slot, Sound equipSound, @Nullable Key assetId,
							@Nullable Key cameraOverlay, @Nullable RegistryKeySet<EntityType> allowedEntities,
							boolean dispensable, boolean swappable, boolean damageOnHurt,
							boolean equipOnInteract, boolean canBeSheared, Sound shearSound
) implements Equippable
{

	@Override
	public Builder toBuilder()
	{
		return new BuilderMock(slot)
				.equipSound(equipSound)
				.assetId(assetId)
				.cameraOverlay(this.cameraOverlay)
				.allowedEntities(this.allowedEntities)
				.dispensable(dispensable)
				.swappable(swappable)
				.damageOnHurt(damageOnHurt)
				.equipOnInteract(equipOnInteract)
				.shearSound(shearSound)
				.canBeSheared(canBeSheared);
	}

	static class BuilderMock implements Builder
	{

		private final EquipmentSlot slot;
		private @Nullable Sound equipSound = null;
		private @Nullable Key assetId;
		private @Nullable Key cameraOverlay;
		private @Nullable RegistryKeySet<EntityType> allowedEntities;
		private boolean dispensable = true;
		private boolean swappable = true;
		private boolean damageOnHurt = true;
		private boolean equipOnInteract;
		private boolean canBeSheared = false;
		private @Nullable Sound shearSound = null;

		BuilderMock(EquipmentSlot slot)
		{
			this.slot = slot;
		}

		@Override
		public Builder equipSound(@Nullable Sound sound)
		{
			this.equipSound = sound;
			return this;
		}

		@Override
		public Builder assetId(@Nullable Key assetId)
		{
			this.assetId = assetId;
			return this;
		}

		@Override
		public Builder cameraOverlay(@Nullable Key cameraOverlay)
		{
			this.cameraOverlay = cameraOverlay;
			return this;
		}

		@Override
		public Builder allowedEntities(@Nullable RegistryKeySet<EntityType> allowedEntities)
		{
			this.allowedEntities = allowedEntities;
			return this;
		}

		@Override
		public Builder dispensable(boolean dispensable)
		{
			this.dispensable = dispensable;
			return this;
		}

		@Override
		public Builder swappable(boolean swappable)
		{
			this.swappable = swappable;
			return this;
		}

		@Override
		public Builder damageOnHurt(boolean damageOnHurt)
		{
			this.damageOnHurt = damageOnHurt;
			return this;
		}

		@Override
		public Builder equipOnInteract(boolean equipOnInteract)
		{
			this.equipOnInteract = equipOnInteract;
			return this;
		}

		@Override
		public Builder canBeSheared(boolean canBeSheared)
		{
			this.canBeSheared = canBeSheared;
			return this;
		}

		@Override
		public Builder shearSound(@Nullable Sound shearSound)
		{
			this.shearSound = shearSound;
			return this;
		}

		@Override
		public Equippable build()
		{
			var finalEquipSound = Optional.ofNullable(this.equipSound).orElse(Sound.ITEM_ARMOR_EQUIP_GENERIC);
			var finalShearSound = Optional.ofNullable(this.shearSound).orElse(Sound.ITEM_SHEARS_SNIP);
			return new EquipableMock(slot, finalEquipSound, assetId, cameraOverlay, allowedEntities, dispensable, swappable,
					damageOnHurt, equipOnInteract, canBeSheared, finalShearSound);
		}

	}

}
