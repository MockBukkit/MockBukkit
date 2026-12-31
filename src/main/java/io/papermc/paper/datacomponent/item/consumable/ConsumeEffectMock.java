package io.papermc.paper.datacomponent.item.consumable;

import io.papermc.paper.registry.set.RegistryKeySet;
import lombok.experimental.UtilityClass;
import org.bukkit.Sound;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jspecify.annotations.NullMarked;

import java.util.List;

@NullMarked
@UtilityClass
@SuppressWarnings({ "NonExtendableApiUsage", "UnstableApiUsage" })
public class ConsumeEffectMock implements ConsumeEffect
{

	record TeleportRandomlyMock(float diameter, boolean directionalParticles) implements TeleportRandomly
	{}

	record RemoveStatusEffectsMock(RegistryKeySet<PotionEffectType> removeEffects) implements RemoveStatusEffects
	{}

	record PlaySoundMock(Sound sound) implements PlaySound
	{}

	record ClearAllStatusEffectsMock() implements ClearAllStatusEffects
	{}

	record ApplyStatusEffectsMock(List<PotionEffect> effects, float probability) implements ApplyStatusEffects
	{}

}
