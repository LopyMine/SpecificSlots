package net.lopymine.specificslots.profile;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

public class ProfileClipboard {

	private static final String PREFIX = "specific_slots:";

	public static void copy(Profile profile) {
		String json = Profile.CODEC.encodeStart(JsonOps.INSTANCE, profile).getOrThrow().toString();
		String encoded = Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
		Minecraft.getInstance().keyboardHandler.setClipboard(PREFIX + encoded);
	}

	@Nullable
	public static Profile paste() {
		String clipboard = Minecraft.getInstance().keyboardHandler.getClipboard().trim();
		if (!clipboard.startsWith(PREFIX)) {
			return null;
		}
		try {
			String json = new String(Base64.getDecoder().decode(clipboard.substring(PREFIX.length())), StandardCharsets.UTF_8);
			Profile parsed = Profile.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
			return parsed.copy(UUID.randomUUID().toString(), parsed.getName());
		} catch (Exception e) {
			return null;
		}
	}
}
