package org.mockbukkit.mockbukkit.scheduler.paper;

import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.MockBukkitExtension;
import org.mockbukkit.mockbukkit.MockBukkitInject;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.EntityMock;
import org.mockbukkit.mockbukkit.entity.ZombieMock;
import org.mockbukkit.mockbukkit.plugin.PluginMock;
import org.mockbukkit.mockbukkit.scheduler.BukkitSchedulerMock;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockBukkitExtension.class)
class FoliaEntitySchedulerTest
{

    @MockBukkitInject
    private ServerMock server;

    private BukkitSchedulerMock bukkitScheduler;

    private FoliaEntityScheduler scheduler;
    private PluginMock plugin;
    private EntityMock entity;

    @BeforeEach
    void setUp()
    {
        bukkitScheduler = server.getScheduler();
        entity = new ZombieMock(server, UUID.randomUUID());
        scheduler = new FoliaEntityScheduler(bukkitScheduler, entity);
        plugin = MockBukkit.createMockPlugin();
    }

    @Test
    void disconnect_RetiresAfterQuitEvent()
    {
        var player = server.addPlayer();
        AtomicInteger ran = new AtomicInteger();
        AtomicInteger retired = new AtomicInteger();
        player.getScheduler().runDelayed(plugin, task -> ran.incrementAndGet(), () ->
        {
            server.getPluginManager().assertEventFired(PlayerQuitEvent.class);
            retired.incrementAndGet();
        }, 5);
        player.disconnect();
        bukkitScheduler.performTicks(10);
        assertEquals(0, ran.get());
        assertEquals(1, retired.get());
    }

    @Test
    void disconnect_RetiresWaitingTaskBeforeReconnect()
    {
        var player = server.addPlayer();
        var previous = player.getScheduler();
        AtomicInteger ran = new AtomicInteger();
        AtomicInteger retired = new AtomicInteger();
        previous.runDelayed(plugin, task -> ran.incrementAndGet(), retired::incrementAndGet, 5);
        player.disconnect();
        player.reconnect();
        bukkitScheduler.performTicks(10);
        assertEquals(0, ran.get());
        assertEquals(1, retired.get());
        assertFalse(previous.execute(plugin, ran::incrementAndGet, null, 1));
        assertTrue(player.getScheduler().execute(plugin, ran::incrementAndGet, null, 1));
        bukkitScheduler.performOneTick();
        assertEquals(1, ran.get());
    }

    @Test
    void disconnect_RefusesNewTasks()
    {
        var player = server.addPlayer();
        player.disconnect();
        var offline = player.getScheduler();
        assertNull(offline.run(plugin, task -> fail(), () -> fail()));
        assertNull(offline.runDelayed(plugin, task -> fail(), () -> fail(), 1));
        assertNull(offline.runAtFixedRate(plugin, task -> fail(), () -> fail(), 1, 1));
        assertFalse(offline.execute(plugin, () -> fail(), () -> fail(), 1));
        bukkitScheduler.performTicks(2);
    }

    @Test
    void kick_RetiresWaitingTask()
    {
        var player = server.addPlayer();
        AtomicInteger retired = new AtomicInteger();
        player.getScheduler().execute(plugin, () -> fail(), retired::incrementAndGet, 5);
        player.kick();
        assertEquals(1, retired.get());
        bukkitScheduler.performTicks(10);
        assertEquals(1, retired.get());
    }

    @Test
    void respawn_DoesNotLeaveSchedulerRetired()
    {
        var player = server.addPlayer();
        AtomicInteger ran = new AtomicInteger();
        player.getScheduler().run(plugin, task -> {}, null);
        player.getScheduler().runDelayed(plugin, task -> ran.incrementAndGet(), null, 2);
        player.setHealth(0);
        bukkitScheduler.performOneTick();
        server.getPluginManager().registerEvent(PlayerRespawnEvent.class, new Listener() {}, EventPriority.NORMAL,
                (listener, event) -> player.getScheduler().run(plugin, task -> ran.incrementAndGet(), null), plugin);
        player.respawn();
        assertTrue(player.getScheduler().execute(plugin, ran::incrementAndGet, null, 1));
        bukkitScheduler.performOneTick();
        assertEquals(3, ran.get());
    }

    @Test
    void cancelledKick_KeepsScheduledWork()
    {
        var player = server.addPlayer();
        server.getPluginManager().registerEvent(PlayerKickEvent.class, new Listener() {}, EventPriority.NORMAL,
                (listener, event) -> ((PlayerKickEvent) event).setCancelled(true), plugin);
        AtomicInteger ran = new AtomicInteger();
        player.getScheduler().run(plugin, task -> ran.incrementAndGet(), () -> fail());
        player.kick();
        bukkitScheduler.performOneTick();
        assertEquals(1, ran.get());
    }

    @Test
    void remove_OnlyRetiresPendingWork()
    {
        AtomicInteger retired = new AtomicInteger();
        entity.getScheduler().run(plugin, task -> {}, () -> fail());
        entity.getScheduler().runAtFixedRate(plugin, task -> {}, retired::incrementAndGet, 1, 1);
        bukkitScheduler.performOneTick();
        entity.remove();
        assertEquals(1, retired.get());
        assertNull(entity.getScheduler().run(plugin, task -> fail(), null));
    }

    @Test
    void remove_RetiresRepeatingTaskOnce()
    {
        AtomicInteger retired = new AtomicInteger();
        entity.getScheduler().runAtFixedRate(plugin, task -> fail(), retired::incrementAndGet, 1, 1);
        entity.remove();
        bukkitScheduler.performTicks(10);
        assertEquals(1, retired.get());
    }

    @Test
    void respawn_KeepsRepeatingTaskRunning()
    {
        var player = server.addPlayer();
        AtomicInteger ran = new AtomicInteger();
        AtomicInteger retired = new AtomicInteger();
        player.getScheduler().runAtFixedRate(plugin, task -> ran.incrementAndGet(), retired::incrementAndGet, 1, 1);
        bukkitScheduler.performOneTick();
        player.setHealth(0);
        bukkitScheduler.performOneTick();
        assertEquals(2, ran.get());
        player.respawn();
        bukkitScheduler.performOneTick();
        assertEquals(3, ran.get());
        assertEquals(0, retired.get());
    }

    @Test
    void kick_RemovesReAddedPlayer()
    {
        var player = server.addPlayer();
        player.disconnect();
        server.addPlayer(player);
        assertTrue(player.isOnline());
        AtomicInteger retired = new AtomicInteger();
        assertTrue(player.getScheduler().execute(plugin, () -> fail(), retired::incrementAndGet, 5));
        player.kick();
        assertFalse(player.isOnline());
        assertEquals(1, retired.get());
        server.getPluginManager().assertEventFired(PlayerQuitEvent.class,
                event -> event.getReason() == PlayerQuitEvent.QuitReason.KICKED);
    }

    @Test
    void rejectedRejoin_RetiresSchedulerAndAllowsReconnect()
    {
        var player = server.addPlayer();
        player.disconnect();
        server.setWhitelist(true);
        server.addPlayer(player);
        assertFalse(player.isOnline());
        assertFalse(player.getScheduler().execute(plugin, () -> fail(), null, 1));
        server.setWhitelist(false);
        assertTrue(player.reconnect());
        assertTrue(player.isOnline());
    }

    @Test
    void execute_RunsTask()
    {
        CountDownLatch latch = new CountDownLatch(1);
        assertTrue(scheduler.execute(plugin, latch::countDown, null, 0));
        bukkitScheduler.performOneTick();
        assertEquals(0, latch.getCount());
    }

    @Test
    void run_RunsTask()
    {
        CountDownLatch latch = new CountDownLatch(1);
        scheduler.run(plugin, task -> latch.countDown(), null);
        bukkitScheduler.performOneTick();
        assertEquals(0, latch.getCount());
    }

    @Test
    void runDelayed_RunsLater()
    {
        CountDownLatch latch = new CountDownLatch(1);
        scheduler.runDelayed(plugin, task -> latch.countDown(), null, 2);
        bukkitScheduler.performOneTick();
        assertEquals(1, latch.getCount());
        bukkitScheduler.performOneTick();
        assertEquals(0, latch.getCount());
    }

    @Test
    void runAtFixedRate_RunsRepeatedly()
    {
        CountDownLatch latch = new CountDownLatch(3);
        scheduler.runAtFixedRate(plugin, task -> latch.countDown(), null, 1, 1);
        bukkitScheduler.performTicks(3);
        assertEquals(0, latch.getCount());
    }

    @Test
    void nullPlugin_Throws()
    {
        assertThrows(NullPointerException.class,
                () -> scheduler.run(null, task -> {}, null));
    }

    @Test
    void nullTask_Throws()
    {
        assertThrows(NullPointerException.class,
                () -> scheduler.run(plugin, null, null));
    }

    @Test
    void entityRemoved_RunsRetireCallbackInsteadOfTask()
    {
        CountDownLatch taskLatch = new CountDownLatch(1);
        CountDownLatch retireLatch = new CountDownLatch(1);

        scheduler.runDelayed(
                plugin,
                task -> taskLatch.countDown(),
                retireLatch::countDown,
                1
        );

        // Simulate entity retirement
        entity.remove();

        bukkitScheduler.performTicks(2);

        // Task must NOT run
        assertEquals(1, taskLatch.getCount());

        // Retire callback MUST run
        assertEquals(0, retireLatch.getCount());
    }
}
