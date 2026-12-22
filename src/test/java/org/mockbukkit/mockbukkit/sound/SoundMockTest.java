package org.mockbukkit.mockbukkit.sound;

import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SoundMockTest
{

	@Test
	void from_WithoutFixedRange()
	{
		JsonObject json = createSoundJson();
		SoundMock sound = SoundMock.from(json);

		assertEquals(NamespacedKey.minecraft("test_sound"), sound.getKey());
		assertEquals(Key.key("minecraft", "test_location"), sound.location());
		assertNull(sound.getFixedRange());
	}

	@Test
	void from_WithFixedRange()
	{
		JsonObject json = createSoundJson();
		json.addProperty("fixedRange", 16.0F);
		SoundMock sound = SoundMock.from(json);

		assertEquals(NamespacedKey.minecraft("test_sound"), sound.getKey());
		assertEquals(Key.key("minecraft", "test_location"), sound.location());
		assertEquals(16.0F, sound.getFixedRange());
	}

	@Test
	void from_WithNullFixedRange()
	{
		JsonObject json = createSoundJson();
		json.add("fixedRange", JsonNull.INSTANCE);
		SoundMock sound = SoundMock.from(json);

		assertNull(sound.getFixedRange());
	}

	@Test
	void constructor_WithoutFixedRange()
	{
		SoundMock sound = new SoundMock("TEST", 0, NamespacedKey.minecraft("test_sound"),
				Key.key("minecraft", "test_location"));

		assertNull(sound.getFixedRange());
	}

	@Test
	void constructor_WithFixedRange()
	{
		SoundMock sound = new SoundMock("TEST", 0, NamespacedKey.minecraft("test_sound"),
				Key.key("minecraft", "test_location"), 24.0F);

		assertEquals(NamespacedKey.minecraft("test_sound"), sound.getKey());
		assertEquals(Key.key("minecraft", "test_location"), sound.location());
		assertEquals(24.0F, sound.getFixedRange());
	}

	private static JsonObject createSoundJson()
	{
		JsonObject json = new JsonObject();
		json.addProperty("key", "minecraft:test_sound");
		json.addProperty("location", "minecraft:test_location");
		json.addProperty("name", "TEST");
		json.addProperty("ordinal", 0);
		return json;
	}

}
