package org.mockbukkit.mockbukkit.dialog;

import com.google.common.base.Preconditions;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.RegistryBuilderFactory;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.InlinedRegistryBuilderProvider;
import io.papermc.paper.registry.data.InstrumentRegistryEntry;
import io.papermc.paper.registry.data.TrimMaterialRegistryEntry;
import io.papermc.paper.registry.data.TrimPatternRegistryEntry;
import io.papermc.paper.registry.data.dialog.DialogRegistryEntry;
import org.bukkit.MusicInstrument;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.mockbukkit.mockbukkit.exception.UnimplementedOperationException;

import java.util.function.Consumer;

/**
 * Mock implementation of the {@link InlinedRegistryBuilderProvider}: what {@code Dialog.create} builds, a dialog that is
 * not registered.
 */
public class InlinedRegistryBuilderProviderMock implements InlinedRegistryBuilderProvider
{

	@Override
	public @NotNull MusicInstrument createInstrument(@NotNull Consumer<RegistryBuilderFactory<MusicInstrument, ? extends InstrumentRegistryEntry.Builder>> value)
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Override
	public @NotNull Dialog createDialog(@NotNull Consumer<RegistryBuilderFactory<Dialog, ? extends DialogRegistryEntry.Builder>> value)
	{
		Preconditions.checkNotNull(value, "Value cannot be null");
		DialogBuilderFactory factory = new DialogBuilderFactory();
		value.accept(factory);
		return factory.requireBuilder().build();
	}

	/**
	 * As Paper: a factory gives a single builder, which the value must ask for.
	 */
	private static final class DialogBuilderFactory implements RegistryBuilderFactory<Dialog, DialogRegistryEntryBuilderMock>
	{

		private @Nullable DialogRegistryEntryBuilderMock builder;

		@Override
		public @NotNull DialogRegistryEntryBuilderMock empty()
		{
			Preconditions.checkState(this.builder == null, "Already created a builder");
			return this.builder = new DialogRegistryEntryBuilderMock();
		}

		@Override
		public @NotNull DialogRegistryEntryBuilderMock copyFrom(@NotNull TypedKey<Dialog> key)
		{
			Preconditions.checkState(this.builder == null, "Already created a builder");
			// The registry's dialogs are known by their keys only
			throw new UnimplementedOperationException();
		}

		private @NotNull DialogRegistryEntryBuilderMock requireBuilder()
		{
			Preconditions.checkState(this.builder != null, "Builder not created yet");
			return this.builder;
		}

	}

	@Override
	public @NotNull TrimMaterial createTrimMaterial(@NotNull Consumer<RegistryBuilderFactory<TrimMaterial, ? extends TrimMaterialRegistryEntry.Builder>> value)
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

	@Override
	public @NotNull TrimPattern createTrimPattern(@NotNull Consumer<RegistryBuilderFactory<TrimPattern, ? extends TrimPatternRegistryEntry.Builder>> value)
	{
		// TODO Auto-generated method stub
		throw new UnimplementedOperationException();
	}

}
