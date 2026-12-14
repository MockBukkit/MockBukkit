package org.mockbukkit.mockbukkit.plugin;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;

record BootstrapContextMock(PluginMeta configuration, Path dataDirectory, Path pluginSource) implements BootstrapContext
{
	@Override
	public @NotNull PluginMeta getConfiguration()
	{
		return configuration;
	}

	@Override
	public @NotNull PluginMeta getPluginMeta()
	{
		return configuration;
	}

	@Override
	public @NotNull Path getDataDirectory()
	{
		return dataDirectory;
	}

	@Override
	public @NotNull ComponentLogger getLogger()
	{
		return ComponentLogger.logger(configuration.getName());
	}

	@Override
	public @NotNull Path getPluginSource()
	{
		return pluginSource;
	}

	@Override
	public @NotNull LifecycleEventManager<BootstrapContext> getLifecycleManager()
	{
		throw new UnsupportedOperationException("Bootstrap lifecycle events are not supported by MockBukkit");
	}
}
