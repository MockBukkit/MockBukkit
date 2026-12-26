package org.mockbukkit.mockbukkit.scheduler.paper;

import com.google.common.base.Preconditions;
import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.mockbukkit.mockbukkit.scheduler.BukkitSchedulerMock;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.logging.Level;

public final class FoliaEntityScheduler implements EntityScheduler
{

    private static final String PLUGIN_CANNOT_BE_NULL = "plugin cannot be null";
    private static final String TASK_CANNOT_BE_NULL = "task cannot be null";
    private static final String RUNNABLE_CANNOT_BE_NULL = "runnable cannot be null";

    private final BukkitSchedulerMock scheduler;
    private final Entity entity;
    private final Map<PaperScheduledTask, Runnable> pending = new LinkedHashMap<>();
    private boolean retired;

    public FoliaEntityScheduler(@NotNull BukkitSchedulerMock scheduler, @NotNull Entity entity)
    {
        this.scheduler = scheduler;
        this.entity = entity;
    }

    @Override
    public boolean execute(
            @NotNull Plugin plugin,
            @NotNull Runnable run,
            @Nullable Runnable retired,
            long delayTicks)
    {

        Preconditions.checkNotNull(plugin, PLUGIN_CANNOT_BE_NULL);
        Preconditions.checkNotNull(run, RUNNABLE_CANNOT_BE_NULL);

        return runDelayed(plugin, task -> run.run(), retired, delayTicks) != null;
    }

    @Override
    public @Nullable ScheduledTask run(
            @NotNull Plugin plugin,
            @NotNull Consumer<ScheduledTask> task,
            @Nullable Runnable retired)
    {

        return runDelayed(plugin, task, retired, 1);
    }

    @Override
    public @Nullable ScheduledTask runDelayed(
            @NotNull Plugin plugin,
            @NotNull Consumer<ScheduledTask> task,
            @Nullable Runnable retired,
            long delayTicks)
    {

        return schedule(plugin, task, retired, delayTicks, null);
    }

    @Override
    public @Nullable ScheduledTask runAtFixedRate(
            @NotNull Plugin plugin,
            @NotNull Consumer<ScheduledTask> task,
            @Nullable Runnable retired,
            long initialDelayTicks,
            long periodTicks)
    {
        return schedule(plugin, task, retired, initialDelayTicks, periodTicks);
    }

    /**
     * Registers a one-shot (null period) or repeating task until completion or retirement.
     */
    private synchronized @Nullable ScheduledTask schedule(Plugin plugin, Consumer<ScheduledTask> task,
            @Nullable Runnable onRetire, long delay, @Nullable Long period)
    {
        Preconditions.checkNotNull(plugin, PLUGIN_CANNOT_BE_NULL);
        Preconditions.checkNotNull(task, TASK_CANNOT_BE_NULL);
        if (retired)
        {
            return null;
        }

        PaperScheduledTask scheduledTask = new PaperScheduledTask(plugin, task);
        Runnable tick = () ->
        {
            // Paper keeps ticking connected players while they wait to respawn.
            boolean valid = entity instanceof Player player ? player.isOnline() : entity.isValid();
            Runnable callback = null;
            synchronized (this)
            {
                if (retired)
                {
                    return;
                }
                if (!valid || period == null)
                {
                    callback = pending.remove(scheduledTask);
                }
            }
            if (valid)
            {
                scheduledTask.run();
            }
            else if (callback != null)
            {
                callback.run();
            }
        };
        BukkitTask timer = period == null ? scheduler.runTaskLater(plugin, tick, delay)
                : scheduler.runTaskTimer(plugin, tick, delay, period);
        pending.put(scheduledTask, () ->
        {
            if (!timer.isCancelled())
            {
                timer.cancel();
                if (onRetire != null)
                {
                    onRetire.run();
                }
            }
        });
        return scheduledTask;
    }

    /**
     * Stops accepting work and retires all waiting tasks once, outside the scheduler lock.
     */
    public void retire()
    {
        Map<PaperScheduledTask, Runnable> waiting;
        synchronized (this)
        {
            retired = true;
            waiting = new LinkedHashMap<>(pending);
            pending.clear();
        }
        waiting.forEach((task, callback) ->
        {
            try
            {
                callback.run();
            }
            catch (RuntimeException exception)
            {
                task.getOwningPlugin().getLogger().log(Level.SEVERE, "Failed to retire entity task", exception);
            }
        });
    }
}
