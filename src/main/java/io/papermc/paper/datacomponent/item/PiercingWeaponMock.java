package io.papermc.paper.datacomponent.item;

import org.bukkit.Sound;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@SuppressWarnings({ "NonExtendableApiUsage", "UnstableApiUsage" })
public class PiercingWeaponMock implements PiercingWeapon
{

	private final boolean dealsKnockback;
	private final boolean dismounts;
	private final @Nullable Sound sound;
	private final @Nullable Sound hitSound;

	private PiercingWeaponMock(BuilderMock builder)
	{
		this.dealsKnockback = builder.dealsKnockback;
		this.dismounts = builder.dismounts;
		this.sound = builder.sound;
		this.hitSound = builder.hitSound;
	}

	@Override
	public boolean dealsKnockback()
	{
		return this.dealsKnockback;
	}

	@Override
	public boolean dismounts()
	{
		return this.dismounts;
	}

	@Override
	public @Nullable Sound sound()
	{
		return this.sound;
	}

	@Override
	public @Nullable Sound hitSound()
	{
		return this.hitSound;
	}

	static class BuilderMock implements Builder
	{

		private boolean dealsKnockback;
		private boolean dismounts;
		private @Nullable Sound sound;
		private @Nullable Sound hitSound;

		@Override
		public Builder dealsKnockback(boolean dealsKnockback)
		{
			this.dealsKnockback = dealsKnockback;
			return this;
		}

		@Override
		public Builder dismounts(boolean dismounts)
		{
			this.dismounts = dismounts;
			return this;
		}

		@Override
		public Builder sound(@Nullable Sound sound)
		{
			this.sound = sound;
			return this;
		}

		@Override
		public Builder hitSound(@Nullable Sound sound)
		{
			this.hitSound = sound;
			return this;
		}

		@Override
		public PiercingWeapon build()
		{
			return new PiercingWeaponMock(this);
		}

	}

}
