package org.mockbukkit.mockbukkit.entity;

import net.kyori.adventure.util.TriState;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Cow;
import org.bukkit.entity.DragonFireball;
import org.bukkit.entity.Egg;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.LargeFireball;
import org.bukkit.entity.LingeringPotion;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.LlamaSpit;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.ShulkerBullet;
import org.bukkit.entity.SmallFireball;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.entity.ThrownExpBottle;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.entity.Trident;
import org.bukkit.entity.WindCharge;
import org.bukkit.entity.WitherSkull;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.memory.MemoryKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.MockBukkitExtension;
import org.mockbukkit.mockbukkit.MockBukkitInject;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.attribute.AttributesMock;
import org.mockbukkit.mockbukkit.entity.data.EntityState;
import org.mockbukkit.mockbukkit.world.WorldMock;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockbukkit.mockbukkit.matcher.plugin.PluginManagerFiredEventClassMatcher.hasFiredEventInstance;

@ExtendWith(MockBukkitExtension.class)
class LivingEntityMockTest
{

	@MockBukkitInject
	private ServerMock server;
	@MockBukkitInject
	private CowMock livingEntity;

	@Test
	void testIsJumpingDefault()
	{
		assertFalse(livingEntity.isJumping());
	}

	@Test
	void testSetJumping()
	{
		livingEntity.setJumping(true);
		assertTrue(livingEntity.isJumping());
	}

	@Test
	void testRemoveWhenFarAwayDefault()
	{
		assertTrue(livingEntity.getRemoveWhenFarAway());
		assertFalse(server.addPlayer().getRemoveWhenFarAway());
	}

	@Test
	void testSetRemoveWhenFarAway()
	{
		livingEntity.setRemoveWhenFarAway(false);
		assertFalse(livingEntity.getRemoveWhenFarAway());
		assertTrue(livingEntity.isPersistenceRequired());

		livingEntity.setRemoveWhenFarAway(true);
		assertTrue(livingEntity.getRemoveWhenFarAway());
		assertFalse(livingEntity.isPersistenceRequired());
	}

	@Test
	void testSetRemoveWhenFarAwayNotMob()
	{
		PlayerMock player = server.addPlayer();
		player.setRemoveWhenFarAway(true);
		assertFalse(player.getRemoveWhenFarAway());
	}

	@Test
	void testDamageWithDamageSourceCallsTheEvent()
	{
		livingEntity.setHealth(10);

		livingEntity.damage(4, DamageSource.builder(DamageType.GENERIC).build());

		assertEquals(6, livingEntity.getHealth());
		server.getPluginManager().assertEventFired(EntityDamageEvent.class, event -> event.getEntity() == livingEntity && event.getDamage() == 4);
	}

	@Test
	void testDamageWithDamageSourceTakesItsCauseFromItsType()
	{
		PlayerMock player = server.addPlayer();

		livingEntity.damage(1, DamageSource.builder(DamageType.FALL).build());
		livingEntity.damage(1, DamageSource.builder(DamageType.PLAYER_ATTACK).withCausingEntity(player).withDirectEntity(player).build());
		livingEntity.damage(1, DamageSource.builder(DamageType.ARROW).withCausingEntity(player).withDirectEntity(player).build());

		server.getPluginManager().assertEventFired(EntityDamageEvent.class, event -> event.getCause() == EntityDamageEvent.DamageCause.FALL);
		server.getPluginManager().assertEventFired(EntityDamageByEntityEvent.class,
				event -> event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK && event.getDamager() == player);
		server.getPluginManager().assertEventFired(EntityDamageByEntityEvent.class,
				event -> event.getCause() == EntityDamageEvent.DamageCause.PROJECTILE);
	}

	@Test
	void testDamageWithDamageSourceCancelled()
	{
		livingEntity.setHealth(10);
		server.getPluginManager().registerEvents(new Listener()
		{
			@EventHandler
			public void onDamage(EntityDamageEvent event)
			{
				event.setCancelled(true);
			}
		}, MockBukkit.createMockPlugin());

		livingEntity.damage(4, DamageSource.builder(DamageType.GENERIC).build());

		assertEquals(10, livingEntity.getHealth());
	}

	@Test
	void testAttackHurtsWithTheAttackDamage()
	{
		WorldMock world = server.addSimpleWorld("arena");
		ZombieMock zombie = (ZombieMock) world.spawn(new Location(world, 0, 64, 0), Zombie.class);
		CowMock cow = (CowMock) world.spawn(new Location(world, 1, 64, 0), Cow.class);
		cow.setHealth(10);
		zombie.registerAttribute(Attribute.ATTACK_DAMAGE);
		zombie.getAttribute(Attribute.ATTACK_DAMAGE).setBaseValue(3);

		zombie.attack(cow);

		assertEquals(7, cow.getHealth());
		server.getPluginManager().assertEventFired(EntityDamageByEntityEvent.class,
				event -> event.getDamager() == zombie && event.getDamageSource().getCausingEntity() == zombie);
	}

	@Test
	void testGetKillerDefault()
	{
		assertNull(livingEntity.getKiller());
	}

	@Test
	void testSetKiller()
	{
		PlayerMock player = server.addPlayer();

		livingEntity.setKiller(player);
		assertEquals(player, livingEntity.getKiller());
	}

	@Test
	void testSetKillerNullDoesNotThrow()
	{
		livingEntity.setKiller(null);
		assertNull(livingEntity.getKiller());
	}

	@Test
	void testSwingMainHand()
	{
		assertDoesNotThrow(() -> livingEntity.swingMainHand());
	}

	@Test
	void testSwingOffHand()
	{
		assertDoesNotThrow(() -> livingEntity.swingOffHand());
	}

	@Test
	void testGetFrictionStateDefault()
	{
		assertEquals(TriState.NOT_SET, livingEntity.getFrictionState());
	}

	@Test
	void testSetFrictionState()
	{
		livingEntity.setFrictionState(TriState.TRUE);
		assertEquals(TriState.TRUE, livingEntity.getFrictionState());
	}

	@Test
	void testSetFrictionStateNullDoesThrow()
	{
		assertThrows(NullPointerException.class, () -> livingEntity.setFrictionState(null));
	}

	@Test
	void testSetLeashHolder()
	{
		WorldMock world = new WorldMock();
		Entity holder = world.spawnEntity(new Location(world, 0, 0, 0), EntityType.CREEPER);
		assertTrue(livingEntity.setLeashHolder(holder));
		assertEquals(holder, livingEntity.getLeashHolder());
		assertTrue(livingEntity.isLeashed());
	}

	@Test
	void testSetLeashHolderNull()
	{
		assertTrue(livingEntity.setLeashHolder(null));
		assertFalse(livingEntity.isLeashed());
	}

	@Test
	void testSetLeashHolder_WithDeadHolder()
	{
		WorldMock world = new WorldMock();
		Entity holder = world.spawnEntity(new Location(world, 0, 0, 0), EntityType.CREEPER);

		// Kill the holder
		((LivingEntity) holder).setHealth(0);

		assertFalse(livingEntity.setLeashHolder(holder));
		assertFalse(livingEntity.isLeashed());
	}

	@Test
	void testSetLeashHolder_PlayerHolder()
	{
		PlayerMock player = server.addPlayer();

		assertTrue(livingEntity.setLeashHolder(player));
		assertTrue(livingEntity.isLeashed());
		assertEquals(player, livingEntity.getLeashHolder());
	}

	@Test
	void testSetLeashHolder_NonMobHolder_IsLeashed()
	{
		WorldMock world = new WorldMock();
		// ArmorStand is not a Mob, but any entity can hold a leash (Paper Leashable)
		Entity armorStand = world.spawnEntity(new Location(world, 0, 0, 0), EntityType.ARMOR_STAND);

		assertTrue(livingEntity.setLeashHolder(armorStand));
		assertTrue(livingEntity.isLeashed());
		assertEquals(armorStand, livingEntity.getLeashHolder());
	}

	@Test
	void testSetLeashHolder_NonMobCannotBeLeashed()
	{
		WorldMock world = new WorldMock();
		Entity armorStand = world.spawnEntity(new Location(world, 0, 0, 0), EntityType.ARMOR_STAND);
		Entity holder = world.spawnEntity(new Location(world, 0, 0, 0), EntityType.CREEPER);

		// Non-Mob entities cannot be leashed
		assertFalse(((LivingEntity) armorStand).setLeashHolder(holder));
		assertFalse(((LivingEntity) armorStand).isLeashed());
	}

	@Test
	void testSetLeashHolder_WitherCannotBeLeashed()
	{
		WorldMock world = new WorldMock();
		Entity wither = world.spawnEntity(new Location(world, 0, 0, 0), EntityType.WITHER);
		Entity holder = world.spawnEntity(new Location(world, 0, 0, 0), EntityType.CREEPER);

		assertFalse(((LivingEntity) wither).setLeashHolder(holder));
		assertFalse(((LivingEntity) wither).isLeashed());
	}

	@Test
	void testGetLeashHolderWhenNotLeashed()
	{
		livingEntity.setLeashHolder(null);
		assertThrows(IllegalStateException.class, () -> livingEntity.getLeashHolder());
	}

	@Test
	void testPotionEffectAddedForFirstTime()
	{
		PotionEffect effect = new PotionEffect(PotionEffectType.REGENERATION, 100, 1);
		livingEntity.addPotionEffect(effect, EntityPotionEffectEvent.Cause.PLUGIN);

		PotionEffect retrieved = livingEntity.getPotionEffect(PotionEffectType.REGENERATION);
		assertNotNull(retrieved);
		assertEquals(effect.getAmplifier(), retrieved.getAmplifier());
		assertEquals(effect.getDuration(), retrieved.getDuration());
	}

	@Test
	void testPotionEffectReplacedWithHigherAmplifier()
	{
		PotionEffect oldEffect = new PotionEffect(PotionEffectType.REGENERATION, 100, 1);
		PotionEffect newEffect = new PotionEffect(PotionEffectType.REGENERATION, 50, 2);

		livingEntity.addPotionEffect(oldEffect, EntityPotionEffectEvent.Cause.PLUGIN);
		livingEntity.addPotionEffect(newEffect, EntityPotionEffectEvent.Cause.PLUGIN);

		PotionEffect retrieved = livingEntity.getPotionEffect(PotionEffectType.REGENERATION);
		assertEquals(2, retrieved.getAmplifier()); // Higher amplifier wins
	}

	@Test
	void testPotionEffectNotReplacedWithLowerAmplifier()
	{
		PotionEffect oldEffect = new PotionEffect(PotionEffectType.REGENERATION, 100, 2);
		PotionEffect newEffect = new PotionEffect(PotionEffectType.REGENERATION, 200, 1);

		livingEntity.addPotionEffect(oldEffect, EntityPotionEffectEvent.Cause.PLUGIN);
		livingEntity.addPotionEffect(newEffect, EntityPotionEffectEvent.Cause.PLUGIN);

		// Initially the higher amplifier effect should be active
		PotionEffect retrieved = livingEntity.getPotionEffect(PotionEffectType.REGENERATION);
		assertEquals(2, retrieved.getAmplifier()); // Higher amplifier wins

		// Tick the server enough times to expire the original effect
		server.getScheduler().performTicks(150);

		// The weaker amplifier effect should NOT be active - it was never added to the queue
		PotionEffect afterExpiry = livingEntity.getPotionEffect(PotionEffectType.REGENERATION);
		assertNull(afterExpiry); // No effect should remain, proving weaker effect wasn't queued
	}

	@Test
	void testPotionEffectSameAmplifierInfiniteOldEffectRemains()
	{
		PotionEffect oldEffect = new PotionEffect(PotionEffectType.REGENERATION, -1, 1); // infinite
		PotionEffect newEffect = new PotionEffect(PotionEffectType.REGENERATION, 200, 1);

		livingEntity.addPotionEffect(oldEffect, EntityPotionEffectEvent.Cause.PLUGIN);
		livingEntity.addPotionEffect(newEffect, EntityPotionEffectEvent.Cause.PLUGIN);

		PotionEffect retrieved = livingEntity.getPotionEffect(PotionEffectType.REGENERATION);
		assertEquals(-1, retrieved.getDuration()); // Infinite duration remains
	}

	@Test
	void testPotionEffectSameAmplifierFiniteReplacedWithInfinite()
	{
		PotionEffect oldEffect = new PotionEffect(PotionEffectType.REGENERATION, 100, 1);
		PotionEffect newEffect = new PotionEffect(PotionEffectType.REGENERATION, -1, 1); // infinite

		livingEntity.addPotionEffect(oldEffect, EntityPotionEffectEvent.Cause.PLUGIN);
		livingEntity.addPotionEffect(newEffect, EntityPotionEffectEvent.Cause.PLUGIN);

		PotionEffect retrieved = livingEntity.getPotionEffect(PotionEffectType.REGENERATION);
		assertEquals(-1, retrieved.getDuration()); // Infinite duration wins
	}

	@Test
	void testPotionEffectSameAmplifierReplacedWithLongerDuration()
	{
		PotionEffect oldEffect = new PotionEffect(PotionEffectType.REGENERATION, 100, 1);
		PotionEffect newEffect = new PotionEffect(PotionEffectType.REGENERATION, 200, 1);

		livingEntity.addPotionEffect(oldEffect, EntityPotionEffectEvent.Cause.PLUGIN);
		livingEntity.addPotionEffect(newEffect, EntityPotionEffectEvent.Cause.PLUGIN);

		PotionEffect retrieved = livingEntity.getPotionEffect(PotionEffectType.REGENERATION);
		assertEquals(200, retrieved.getDuration()); // Longer duration wins
	}

	@Test
	void testPotionEffectSameAmplifierNotReplacedWithShorterDuration()
	{
		PotionEffect oldEffect = new PotionEffect(PotionEffectType.REGENERATION, 200, 1);
		PotionEffect newEffect = new PotionEffect(PotionEffectType.REGENERATION, 100, 1);

		livingEntity.addPotionEffect(oldEffect, EntityPotionEffectEvent.Cause.PLUGIN);
		livingEntity.addPotionEffect(newEffect, EntityPotionEffectEvent.Cause.PLUGIN);

		// Initially the stronger effect should be active
		PotionEffect retrieved = livingEntity.getPotionEffect(PotionEffectType.REGENERATION);
		assertEquals(200, retrieved.getDuration()); // Original longer duration remains

		// Tick the server enough times to expire the original effect
		server.getScheduler().performTicks(250);

		// The weaker effect should NOT be active - it was never added to the queue
		PotionEffect afterExpiry = livingEntity.getPotionEffect(PotionEffectType.REGENERATION);
		assertNull(afterExpiry); // No effect should remain, proving weaker effect wasn't queued
	}

	@Test
	void testPotionEffectSameAmplifierBothInfiniteFirstRemains()
	{
		PotionEffect oldEffect = new PotionEffect(PotionEffectType.REGENERATION, -1, 1); // infinite
		PotionEffect newEffect = new PotionEffect(PotionEffectType.REGENERATION, -1, 1); // infinite

		livingEntity.addPotionEffect(oldEffect, EntityPotionEffectEvent.Cause.PLUGIN);
		livingEntity.addPotionEffect(newEffect, EntityPotionEffectEvent.Cause.PLUGIN);

		PotionEffect retrieved = livingEntity.getPotionEffect(PotionEffectType.REGENERATION);
		assertEquals(-1, retrieved.getDuration()); // Both infinite, first one remains
	}

	@Test
	void testPotionEffectAddedThatAlreadyExisted()
	{
		PotionEffect initialEffect = new PotionEffect(PotionEffectType.REGENERATION, 3, 1);
		PotionEffect laterEffect = new PotionEffect(PotionEffectType.REGENERATION, 10, 3);
		livingEntity.addPotionEffect(initialEffect, EntityPotionEffectEvent.Cause.PLUGIN);
		EntityPotionEffectEvent event = livingEntity.addPotionEffect(laterEffect, EntityPotionEffectEvent.Cause.PLUGIN);
		assertEntityPotionEffectEvent(event, initialEffect, laterEffect, EntityPotionEffectEvent.Cause.PLUGIN, EntityPotionEffectEvent.Action.CHANGED, true);
	}

	private static void assertEntityPotionEffectEvent(EntityPotionEffectEvent event, PotionEffect oldEffect, PotionEffect newEffect, EntityPotionEffectEvent.Cause cause, EntityPotionEffectEvent.Action action, boolean override)
	{
		assertEquals(event.getOldEffect(), oldEffect);
		assertEquals(event.getNewEffect(), newEffect);
		assertEquals(event.getCause(), cause);
		assertEquals(event.getAction(), action);
	}

	@Test
	void testPotionEffects()
	{
		PotionEffect effect = new PotionEffect(PotionEffectType.NAUSEA, 3, 1);
		assertTrue(livingEntity.addPotionEffect(effect));

		assertTrue(livingEntity.hasPotionEffect(effect.getType()));
		assertTrue(livingEntity.getActivePotionEffects().contains(effect));

		assertEquals(effect, livingEntity.getPotionEffect(effect.getType()));

		livingEntity.removePotionEffect(effect.getType());
		assertFalse(livingEntity.hasPotionEffect(effect.getType()));
		assertFalse(livingEntity.getActivePotionEffects().contains(effect));

	}

	@Test
	void clearPotionEffects()
	{
		PotionEffect effect = new PotionEffect(PotionEffectType.NAUSEA, 5, 1);
		livingEntity.addPotionEffect(effect);
		assertTrue(livingEntity.clearActivePotionEffects()); // true = there were some effects cleared
		assertFalse(livingEntity.clearActivePotionEffects()); // false = it was empty
	}

	@Test
	void testInstantEffect()
	{
		PotionEffect instant = new PotionEffect(PotionEffectType.INSTANT_HEALTH, 0, 1);
		assertTrue(livingEntity.addPotionEffect(instant));
		assertEquals(1, livingEntity.getActivePotionEffects().size()); // Yes, strange but true!
		assertTrue(livingEntity.hasPotionEffect(instant.getType())); // Yep, strange... But that's how it truly is!
	}

	@Test
	void testMultiplePotionEffects()
	{
		Collection<PotionEffect> effects = List.of(new PotionEffect(PotionEffectType.BAD_OMEN, 3, 1),
				new PotionEffect(PotionEffectType.LUCK, 5, 2));

		assertTrue(livingEntity.addPotionEffects(effects));

		for (PotionEffect effect : effects)
		{
			assertTrue(livingEntity.hasPotionEffect(effect.getType()));
		}
	}

	@Test
	void isSleeping_GivenDefaultValue()
	{
		boolean actual = livingEntity.isSleeping();
		assertFalse(actual);
	}

	@Test
	void isSleeping_GivenSleepingAsTrue()
	{
		livingEntity.setSleeping(true);
		boolean actual = livingEntity.isSleeping();
		assertTrue(actual);
	}

	@Test
	void isClimbing_GivenDefaultValue()
	{
		boolean actual = livingEntity.isClimbing();
		assertFalse(actual);
	}

	@Test
	void isClimbing_GivenSleepingAsTrue()
	{
		livingEntity.setClimbing(true);
		boolean actual = livingEntity.isClimbing();
		assertTrue(actual);
	}

	@Test
	void getEntityState_GivenDefault()
	{
		assertEquals(EntityState.DEFAULT, livingEntity.getEntityState());
	}

	@Test
	void getEntityState_GivenSleeping()
	{
		livingEntity.setSleeping(true);
		assertEquals(EntityState.SLEEPING, livingEntity.getEntityState());
	}

	@Test
	void getEntityState_GivenSneaking()
	{
		livingEntity.setSneaking(true);
		assertEquals(EntityState.SNEAKING, livingEntity.getEntityState());
	}

	@Test
	void getEntityState_GivenSwimming()
	{
		livingEntity.setSwimming(true);
		assertEquals(EntityState.SWIMMING, livingEntity.getEntityState());
	}

	@Test
	void launchProjectile_GivenProjectileAsArgument()
	{
		@NotNull WorldMock world = server.addSimpleWorld("world");

		Location newLocation = livingEntity.getLocation();
		newLocation.setWorld(world);
		livingEntity.setLocation(newLocation);

		// Then
		Snowball snowBall = livingEntity.launchProjectile(Snowball.class);

		// Check entity created
		assertNotNull(snowBall);
		Location spawnLocation = snowBall.getLocation();
		assertEquals(0, spawnLocation.getX());
		assertEquals(1.199999998509884D, spawnLocation.getY());
		assertEquals(0, spawnLocation.getZ());

		// Check velocity
		@NotNull Vector actualVelocity = snowBall.getVelocity();
		assertNotNull(actualVelocity);
		assertEquals(0, actualVelocity.getX());
		assertEquals(0, actualVelocity.getY());
		assertEquals(0, actualVelocity.getZ());
	}

	@Test
	void launchProjectile_AddedToTheWorldWithItsShooter()
	{
		WorldMock world = server.addSimpleWorld("world");
		Location location = livingEntity.getLocation();
		location.setWorld(world);
		livingEntity.setLocation(location);

		Snowball snowball = livingEntity.launchProjectile(Snowball.class);

		assertTrue(world.getEntities().contains(snowball));
		assertEquals(livingEntity, snowball.getShooter());
		server.getPluginManager().assertEventFired(ProjectileLaunchEvent.class, event -> event.getEntity() == snowball);
	}

	@Test
	void launchProjectile_GivenProjectileAndVelocityAsArgument()
	{
		@NotNull WorldMock world = server.addSimpleWorld("world");

		Location newLocation = livingEntity.getLocation();
		newLocation.setWorld(world);
		livingEntity.setLocation(newLocation);

		Vector velocity = new Vector(3, 2, 1);

		// Then
		Snowball snowBall = livingEntity.launchProjectile(Snowball.class, velocity);

		// Check entity created
		assertNotNull(snowBall);
		Location spawnLocation = snowBall.getLocation();
		assertEquals(0, spawnLocation.getX());
		assertEquals(1.199999998509884D, spawnLocation.getY());
		assertEquals(0, spawnLocation.getZ());

		// Check velocity
		@NotNull Vector actualVelocity = snowBall.getVelocity();
		assertNotNull(actualVelocity);
		assertEquals(3, actualVelocity.getX());
		assertEquals(2, actualVelocity.getY());
		assertEquals(1, actualVelocity.getZ());
	}

	@ParameterizedTest
	@ValueSource(classes = {
			Arrow.class,
			DragonFireball.class,
			Egg.class,
			EnderPearl.class,
			Firework.class,
			FishHook.class,
			LargeFireball.class,
			LingeringPotion.class,
			LlamaSpit.class,
			ShulkerBullet.class,
			SmallFireball.class,
			Snowball.class,
			SpectralArrow.class,
			ThrownExpBottle.class,
			ThrownPotion.class,
			Trident.class,
			WindCharge.class,
			WitherSkull.class,
	})
	<T extends Projectile> void launchProjectile_GivenProjectileAndVelocityAndFunctionAsArgument(Class<T> tClass)
	{
		@NotNull WorldMock world = server.addSimpleWorld("world");

		Location newLocation = livingEntity.getLocation();
		newLocation.setWorld(world);
		livingEntity.setLocation(newLocation);

		Vector velocity = new Vector(3, 2, 1);
		AtomicReference<T> snowballCallback = new AtomicReference<>();

		// Then
		T projectile = livingEntity.launchProjectile(tClass, velocity, snowballCallback::set);

		// Check entity created
		assertNotNull(projectile);
		Location spawnLocation = projectile.getLocation();
		assertEquals(0, spawnLocation.getX());
		assertEquals(1.199999998509884D, spawnLocation.getY());
		assertEquals(0, spawnLocation.getZ());

		// Check velocity
		@NotNull Vector actualVelocity = projectile.getVelocity();
		assertNotNull(actualVelocity);
		assertEquals(3, actualVelocity.getX());
		assertEquals(2, actualVelocity.getY());
		assertEquals(1, actualVelocity.getZ());

		// Check function
		assertSame(projectile, snowballCallback.get());
	}

	@Test
	void isRiptiding_GivenDefaultValue()
	{
		boolean actual = livingEntity.isRiptiding();
		assertFalse(actual);
	}

	@Test
	void isRiptiding_GivenRiptidingAsTrue()
	{
		livingEntity.setRiptiding(true);
		boolean actual = livingEntity.isRiptiding();
		assertTrue(actual);
	}

	@Test
	void setMemory()
	{
		assertNull(livingEntity.getMemory(MemoryKey.HUNTED_RECENTLY));

		livingEntity.setMemory(MemoryKey.HUNTED_RECENTLY, false);
		assertFalse(livingEntity.getMemory(MemoryKey.HUNTED_RECENTLY));

		livingEntity.setMemory(MemoryKey.HUNTED_RECENTLY, true);
		assertTrue(livingEntity.getMemory(MemoryKey.HUNTED_RECENTLY));

		livingEntity.setMemory(MemoryKey.HUNTED_RECENTLY, null);
		assertNull(livingEntity.getMemory(MemoryKey.HUNTED_RECENTLY));
	}

	@Test
	void damage_ExactlyHealth_ZeroAndDeathEvent()
	{
		var player = server.addPlayer();
		livingEntity.simulateDamage(livingEntity.getHealth(), player);
		assertEquals(0, livingEntity.getHealth(), 0);
		assertTrue(livingEntity.isDead());
		assertThat(server.getPluginManager(), hasFiredEventInstance(EntityDamageEvent.class));
		assertThat(server.getPluginManager(), hasFiredEventInstance(EntityDeathEvent.class));
		assertEquals(player, livingEntity.getKiller());
	}

	@Test
	void damage_JustKilled()
	{
		livingEntity.simulateDamage(livingEntity.getHealth(), (Entity) null);
		assertEquals(0, livingEntity.getHealth(), 0);
		assertTrue(livingEntity.isDead());
		assertThat(server.getPluginManager(), hasFiredEventInstance(EntityDamageEvent.class));
		assertThat(server.getPluginManager(), hasFiredEventInstance(EntityDeathEvent.class));
	}

	@Test
	void damage_CancelDeathEvent()
	{
		server.getPluginManager().registerEvents(new Listener()
		{
			@EventHandler
			void onEntityDeathEvent(EntityDeathEvent event)
			{
				event.setReviveHealth(10);
				event.setCancelled(true);
			}
		}, MockBukkit.createMockPlugin());

		var player = server.addPlayer();
		livingEntity.simulateDamage(livingEntity.getHealth(), player);
		assertEquals(10, livingEntity.getHealth(), 0);
		assertFalse(livingEntity.isDead());
		assertNull(livingEntity.getKiller());
	}

	@Test
	void getAttribute_WhenAttributeIsNotPresent()
	{
		assertNull(this.livingEntity.getAttribute(Attribute.FLYING_SPEED));
	}

	@Test
	void getAttribute_ArmorAndToughness_PresentByDefault()
	{
		assertNotNull(this.livingEntity.getAttribute(Attribute.ARMOR));
		assertEquals(0, this.livingEntity.getAttribute(Attribute.ARMOR).getValue());
		assertNotNull(this.livingEntity.getAttribute(Attribute.ARMOR_TOUGHNESS));
		assertEquals(0, this.livingEntity.getAttribute(Attribute.ARMOR_TOUGHNESS).getValue());
	}

	@Test
	void testAttack_AsPlayer()
	{
		PlayerMock player = server.addPlayer();
		LivingEntity target = (LivingEntity) player.getWorld().spawnEntity(player.getLocation(), EntityType.CREEPER);
		target.setHealth(10);

		player.attack(target);

		assertEquals(10 - AttributesMock.getDefaultValue(Attribute.ATTACK_DAMAGE), target.getHealth());
		server.getPluginManager().assertEventFired(EntityDamageByEntityEvent.class,
				event -> event.getDamager() == player && event.getDamageSource().getDamageType() == DamageType.PLAYER_ATTACK);
	}

	@Test
	void testAttack_OtherWorld()
	{
		PlayerMock player = server.addPlayer();
		WorldMock world = new WorldMock();
		Entity target = world.spawnEntity(new Location(world, 0, 0, 0), EntityType.CREEPER);

		assertThrows(IllegalArgumentException.class, () -> player.attack(target));
	}

	@Test
	void testAttack_NotDamageable()
	{
		PlayerMock player = server.addPlayer();
		Entity item = player.getWorld().dropItem(player.getLocation(), new ItemStack(Material.STONE));

		player.attack(item);

		server.getPluginManager().assertEventNotFired(EntityDamageByEntityEvent.class);
	}

	@Test
	void testAttack_NullTarget()
	{
		PlayerMock player = server.addPlayer();

		assertThrows(NullPointerException.class, () -> player.attack(null));
	}

	@Test
	void testHasAI_DefaultForMob()
	{
		// CowMock extends AnimalsMock which extends MobMock which implements Mob
		assertTrue(livingEntity.hasAI());
	}

	@Test
	void testSetAI_ForMob()
	{
		livingEntity.setAI(false);
		assertFalse(livingEntity.hasAI());

		livingEntity.setAI(true);
		assertTrue(livingEntity.hasAI());
	}

	@Test
	void testHasAI_ForNonMob()
	{
		WorldMock world = new WorldMock();
		Entity armorStand = world.spawnEntity(new Location(world, 0, 0, 0), EntityType.ARMOR_STAND);

		assertFalse(((LivingEntity) armorStand).hasAI());
	}

	@Test
	void testSetAI_ForNonMob()
	{
		WorldMock world = new WorldMock();
		Entity armorStand = world.spawnEntity(new Location(world, 0, 0, 0), EntityType.ARMOR_STAND);
		LivingEntity livingArmorStand = (LivingEntity) armorStand;

		// setAI should have no effect on non-Mob entities
		livingArmorStand.setAI(true);
		assertFalse(livingArmorStand.hasAI());

		livingArmorStand.setAI(false);
		assertFalse(livingArmorStand.hasAI());
	}

	@Test
	void testIsHandRaisedDefault()
	{
		assertFalse(livingEntity.isHandRaised());
	}

	@Test
	void testSetHandRaisedMainHand()
	{
		livingEntity.getEquipment().setItemInMainHand(new org.bukkit.inventory.ItemStack(org.bukkit.Material.BOW));
		livingEntity.startUsingItem(EquipmentSlot.HAND);
		assertTrue(livingEntity.isHandRaised());
		assertEquals(EquipmentSlot.HAND, livingEntity.getHandRaised());
	}

	@Test
	void testSetHandRaisedOffHand()
	{
		livingEntity.getEquipment().setItemInOffHand(new org.bukkit.inventory.ItemStack(org.bukkit.Material.SHIELD));
		livingEntity.startUsingItem(EquipmentSlot.OFF_HAND);
		assertTrue(livingEntity.isHandRaised());
		assertEquals(EquipmentSlot.OFF_HAND, livingEntity.getHandRaised());
	}

	@Test
	void testSetHandRaisedFalse()
	{
		livingEntity.getEquipment().setItemInMainHand(new org.bukkit.inventory.ItemStack(org.bukkit.Material.BOW));
		livingEntity.startUsingItem(EquipmentSlot.HAND);
		assertTrue(livingEntity.isHandRaised());

		livingEntity.clearActiveItem();
		assertFalse(livingEntity.isHandRaised());
	}

	@Test
	void testGetHandRaisedWhenNotRaised()
	{
		assertThrows(IllegalStateException.class, () -> livingEntity.getHandRaised());
	}

	// Active Item Tests

	@Test
	void testHasActiveItemDefault()
	{
		assertFalse(livingEntity.hasActiveItem());
	}

	@Test
	void testStartUsingItemMainHand()
	{
		livingEntity.getEquipment().setItemInMainHand(new org.bukkit.inventory.ItemStack(org.bukkit.Material.APPLE));
		livingEntity.startUsingItem(EquipmentSlot.HAND);

		assertTrue(livingEntity.hasActiveItem());
		assertEquals(org.bukkit.Material.APPLE, livingEntity.getActiveItem().getType());
		assertEquals(EquipmentSlot.HAND, livingEntity.getActiveItemHand());
	}

	@Test
	void testStartUsingItemOffHand()
	{
		livingEntity.getEquipment().setItemInOffHand(new org.bukkit.inventory.ItemStack(org.bukkit.Material.GOLDEN_APPLE));
		livingEntity.startUsingItem(EquipmentSlot.OFF_HAND);

		assertTrue(livingEntity.hasActiveItem());
		assertEquals(org.bukkit.Material.GOLDEN_APPLE, livingEntity.getActiveItem().getType());
		assertEquals(EquipmentSlot.OFF_HAND, livingEntity.getActiveItemHand());
	}

	@Test
	void testStartUsingItemWithAirDoesNothing()
	{
		livingEntity.getEquipment().setItemInMainHand(new org.bukkit.inventory.ItemStack(org.bukkit.Material.AIR));
		livingEntity.startUsingItem(EquipmentSlot.HAND);

		assertFalse(livingEntity.hasActiveItem());
	}

	@Test
	void testStartUsingItemInvalidHand()
	{
		assertThrows(IllegalArgumentException.class, () -> livingEntity.startUsingItem(EquipmentSlot.HEAD));
	}

	@Test
	void testGetItemInUse()
	{
		assertNull(livingEntity.getItemInUse());

		livingEntity.getEquipment().setItemInMainHand(new org.bukkit.inventory.ItemStack(org.bukkit.Material.BOW));
		livingEntity.startUsingItem(EquipmentSlot.HAND);

		assertNotNull(livingEntity.getItemInUse());
		assertEquals(org.bukkit.Material.BOW, livingEntity.getItemInUse().getType());
	}

	@Test
	void testGetActiveItemReturnsAirWhenNone()
	{
		org.bukkit.inventory.ItemStack item = livingEntity.getActiveItem();
		assertNotNull(item);
		assertEquals(org.bukkit.Material.AIR, item.getType());
	}

	@Test
	void testClearActiveItem()
	{
		livingEntity.getEquipment().setItemInMainHand(new org.bukkit.inventory.ItemStack(org.bukkit.Material.APPLE));
		livingEntity.startUsingItem(EquipmentSlot.HAND);
		assertTrue(livingEntity.hasActiveItem());

		livingEntity.clearActiveItem();
		assertFalse(livingEntity.hasActiveItem());
		assertNull(livingEntity.getItemInUse());
	}

	@Test
	void testCompleteUsingActiveItem()
	{
		livingEntity.getEquipment().setItemInMainHand(new org.bukkit.inventory.ItemStack(org.bukkit.Material.APPLE));
		livingEntity.startUsingItem(EquipmentSlot.HAND);
		assertTrue(livingEntity.hasActiveItem());

		livingEntity.completeUsingActiveItem();
		assertFalse(livingEntity.hasActiveItem());
	}

	@Test
	void testGetItemInUseTicks()
	{
		assertEquals(0, livingEntity.getItemInUseTicks());

		livingEntity.getEquipment().setItemInMainHand(new org.bukkit.inventory.ItemStack(org.bukkit.Material.APPLE));
		livingEntity.startUsingItem(EquipmentSlot.HAND);
		assertEquals(0, livingEntity.getItemInUseTicks());

		livingEntity.setItemInUseTicks(10);
		assertEquals(10, livingEntity.getItemInUseTicks());
	}

	@Test
	void testSetItemInUseTicks()
	{
		livingEntity.getEquipment().setItemInMainHand(new org.bukkit.inventory.ItemStack(org.bukkit.Material.APPLE));
		livingEntity.startUsingItem(EquipmentSlot.HAND);

		livingEntity.setItemInUseTicks(5);
		assertEquals(5, livingEntity.getItemInUseTicks());
		assertEquals(5, livingEntity.getActiveItemUsedTime());
	}

	@Test
	void testSetItemInUseTicksNegativeThrows()
	{
		assertThrows(IllegalArgumentException.class, () -> livingEntity.setItemInUseTicks(-1));
	}

	@Test
	void testGetActiveItemUsedTime()
	{
		livingEntity.getEquipment().setItemInMainHand(new org.bukkit.inventory.ItemStack(org.bukkit.Material.APPLE));
		livingEntity.startUsingItem(EquipmentSlot.HAND);

		assertEquals(0, livingEntity.getActiveItemUsedTime());

		livingEntity.setItemInUseTicks(20);
		assertEquals(20, livingEntity.getActiveItemUsedTime());
	}

	@Test
	void testGetActiveItemHandWhenNoActiveItem()
	{
		assertThrows(IllegalStateException.class, () -> livingEntity.getActiveItemHand());
	}

	@Test
	void testGetActiveItemRemainingTime()
	{
		assertEquals(0, livingEntity.getActiveItemRemainingTime());

		livingEntity.getEquipment().setItemInMainHand(new org.bukkit.inventory.ItemStack(org.bukkit.Material.APPLE));
		livingEntity.startUsingItem(EquipmentSlot.HAND);

		// Default max duration is 32 ticks
		int maxDuration = 32;
		assertEquals(maxDuration, livingEntity.getActiveItemRemainingTime());

		livingEntity.setItemInUseTicks(10);
		assertEquals(maxDuration - 10, livingEntity.getActiveItemRemainingTime());
	}

	@Test
	void testGetItemUseRemainingTime()
	{
		livingEntity.getEquipment().setItemInMainHand(new org.bukkit.inventory.ItemStack(org.bukkit.Material.APPLE));
		livingEntity.startUsingItem(EquipmentSlot.HAND);

		assertEquals(livingEntity.getActiveItemRemainingTime(), livingEntity.getItemUseRemainingTime());
	}

	@Test
	void testSetActiveItemRemainingTime()
	{
		livingEntity.getEquipment().setItemInMainHand(new org.bukkit.inventory.ItemStack(org.bukkit.Material.APPLE));
		livingEntity.startUsingItem(EquipmentSlot.HAND);

		// Default max duration is 32 ticks
		int maxDuration = 32;

		livingEntity.setActiveItemRemainingTime(10);
		assertEquals(10, livingEntity.getActiveItemRemainingTime());
		assertEquals(maxDuration - 10, livingEntity.getActiveItemUsedTime());
	}

	@Test
	void testSetActiveItemRemainingTimeNegativeThrows()
	{
		assertThrows(IllegalArgumentException.class, () -> livingEntity.setActiveItemRemainingTime(-1));
	}

	@Test
	void testSetActiveItemRemainingTimeWithNoActiveItem()
	{
		// Should not throw, just do nothing
		assertDoesNotThrow(() -> livingEntity.setActiveItemRemainingTime(10));
	}

	@Test
	void testBeeStingerDefaults()
	{
		assertEquals(0, livingEntity.getBeeStingersInBody());
		assertEquals(0, livingEntity.getBeeStingerCooldown());
	}

	@Test
	void testSetBeeStingersInBody()
	{
		livingEntity.setBeeStingersInBody(3);
		assertEquals(3, livingEntity.getBeeStingersInBody());
	}

	@Test
	void testSetBeeStingersInBodyNegativeClampsToZero()
	{
		livingEntity.setBeeStingersInBody(-5);
		assertEquals(0, livingEntity.getBeeStingersInBody());
	}

	@Test
	void testSetBeeStingerCooldown()
	{
		livingEntity.setBeeStingerCooldown(40);
		assertEquals(40, livingEntity.getBeeStingerCooldown());
	}

	@Test
	void testSetBeeStingerCooldownNegativeClampsToZero()
	{
		livingEntity.setBeeStingerCooldown(-1);
		assertEquals(0, livingEntity.getBeeStingerCooldown());
	}

}
