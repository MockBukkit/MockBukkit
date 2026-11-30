package org.mockbukkit.mockbukkit.entity;

import com.destroystokyo.paper.entity.Pathfinder;
import net.kyori.adventure.util.TriState;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.loot.LootTable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.exception.UnimplementedOperationException;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Mock implementation of a {@link Mob}.
 *
 * @see LivingEntityMock
 */
public abstract class MobMock extends LivingEntityMock implements Mob
{

	private boolean aware = true;
	private boolean leftHanded;
	private LivingEntity target;
	private final PathfinderMock pathfinder = new PathfinderMock(this);
	private boolean persistenceRequired;

	/**
	 * Constructs a new {@link MobMock} on the provided {@link ServerMock} with a specified {@link UUID}.
	 *
	 * @param server The server to create the entity on.
	 * @param uuid   The UUID of the entity.
	 */
	protected MobMock(@NotNull ServerMock server, @NotNull UUID uuid)
	{
		super(server, uuid);
	}

	/**
	 * Gets whether this mob is required to persist against normal despawning.
	 *
	 * @return {@code true} if this mob is required to persist against normal despawning
	 */
	public boolean isPersistenceRequired()
	{
		return this.persistenceRequired;
	}

	/**
	 * Sets whether this mob is required to persist against normal despawning.
	 *
	 * @param persistenceRequired Whether normal despawning should be prevented.
	 */
	public void setPersistenceRequired(boolean persistenceRequired)
	{
		this.persistenceRequired = persistenceRequired;
	}

	@Override
	public @NotNull Pathfinder getPathfinder()
	{
		return pathfinder;
	}

	@Override
	public boolean isInDaylight()
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Override
	public void lookAt(@NotNull Location location)
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Override
	public void lookAt(@NotNull Location location, float headRotationSpeed, float maxHeadPitch)
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Override
	public void lookAt(@NotNull Entity entity)
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Override
	public void lookAt(@NotNull Entity entity, float headRotationSpeed, float maxHeadPitch)
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Override
	public void lookAt(double x, double y, double z)
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Override
	public void lookAt(double x, double y, double z, float headRotationSpeed, float maxHeadPitch)
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Override
	public int getHeadRotationSpeed()
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Override
	public int getMaxHeadPitch()
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Override
	public void setTarget(@Nullable LivingEntity target)
	{
		this.target = target;
	}

	@Nullable
	@Override
	public LivingEntity getTarget()
	{
		return this.target;
	}

	@Override
	public void setAware(boolean aware)
	{
		this.aware = aware;
	}

	@Override
	public boolean isAware()
	{
		return this.aware;
	}

	@Override
	public @Nullable Sound getAmbientSound()
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Override
	public boolean isLeftHanded()
	{
		return this.leftHanded;
	}

	@Override
	public void setLeftHanded(boolean leftHanded)
	{
		this.leftHanded = leftHanded;
	}

	@Override
	public void setLootTable(@Nullable LootTable table)
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Nullable
	@Override
	public LootTable getLootTable()
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Override
	public void setSeed(long seed)
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Override
	public long getSeed()
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	/**
	 * Called immediately after the entity is spawned.
	 */
	public void finalizeSpawn()
	{
		/* TODO: Unimplemented (#354)
		this.registerAttribute(Attribute.GENERIC_FOLLOW_RANGE);
		this.getAttribute(Attribute.GENERIC_FOLLOW_RANGE).addModifier(new AttributeModifier("Random spawn bonus", ThreadLocalRandom.current().nextGaussian() * 0.05D, AttributeModifier.Operation.MULTIPLY_SCALAR_1));
		 */
		this.setLeftHanded(ThreadLocalRandom.current().nextFloat() < 0.05F);
	}

	@Override
	public int getPossibleExperienceReward()
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Override
	public boolean isAggressive()
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Override
	public void setAggressive(boolean aggressive)
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}


	@Override
	public boolean shouldDespawnInPeaceful()
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public void setDespawnInPeacefulOverride(TriState triState)
	{
		throw new UnimplementedOperationException();
	}

	@Override
	public TriState getDespawnInPeacefulOverride()
	{
		throw new UnimplementedOperationException();
	}

}
