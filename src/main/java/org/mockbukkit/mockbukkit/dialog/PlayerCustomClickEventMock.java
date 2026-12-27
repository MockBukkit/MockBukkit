package org.mockbukkit.mockbukkit.dialog;

import com.google.common.base.Preconditions;
import io.papermc.paper.connection.PlayerCommonConnection;
import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.event.player.PlayerCustomClickEvent;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.nbt.TagStringIO;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;

/**
 * Mock implementation of a {@link PlayerCustomClickEvent}: a custom click a player's client sent, with its payload.
 */
public class PlayerCustomClickEventMock extends PlayerCustomClickEvent
{

	private final @Nullable BinaryTagHolder tag;
	private final @Nullable DialogResponseViewMock response;

	/**
	 * Constructs a new {@link PlayerCustomClickEventMock}.
	 *
	 * @param identifier The id of the click.
	 * @param connection The connection it came on.
	 * @param payload    What the client sent with it.
	 */
	public PlayerCustomClickEventMock(@NotNull Key identifier, @NotNull PlayerCommonConnection connection, @NotNull CompoundBinaryTag payload)
	{
		super(identifier, connection);
		this.response = new DialogResponseViewMock(Preconditions.checkNotNull(payload, "Payload cannot be null"));
		this.tag = this.response.payload();
	}

	/**
	 * Constructs a new {@link PlayerCustomClickEventMock} for a click that sent any tag, or none: as on Paper, it has a
	 * dialog response view only when the tag is a compound tag.
	 *
	 * @param identifier The id of the click.
	 * @param connection The connection it came on.
	 * @param tag        What the client sent with it, if anything.
	 */
	public PlayerCustomClickEventMock(@NotNull Key identifier, @NotNull PlayerCommonConnection connection, @Nullable BinaryTagHolder tag)
	{
		super(identifier, connection);
		this.tag = tag;
		this.response = tag != null && read(tag) instanceof CompoundBinaryTag compound ? new DialogResponseViewMock(compound) : null;
	}

	private static BinaryTag read(BinaryTagHolder holder)
	{
		try
		{
			return TagStringIO.tagStringIO().asTag(holder.string());
		}
		catch (IOException e)
		{
			throw new IllegalArgumentException("The payload is no tag: " + holder.string(), e);
		}
	}

	@Override
	public @Nullable BinaryTagHolder getTag()
	{
		return tag;
	}

	@Override
	public @Nullable DialogResponseView getDialogResponseView()
	{
		return response;
	}

}
