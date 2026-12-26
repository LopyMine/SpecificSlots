package net.lopymine.specificslots.profile;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;
import net.lopymine.specificslots.SpecificSlots;

public class LegacyProfilesImporter {

	public static void importProfiles(Path directory, Path profilesDirectory, Gson gson) {
		if (!Files.isDirectory(directory)) {
			return;
		}

		List<Path> files;
		try (Stream<Path> stream = Files.list(directory)) {
			files = stream.filter(path -> Files.isRegularFile(path) && path.getFileName().toString().endsWith(".json")).sorted().toList();
		} catch (IOException e) {
			SpecificSlots.LOGGER.error("Failed to look for old Specific Slots configs", e);
			return;
		}

		Path legacyDirectory = directory.resolve("legacy");

		for (Path file : files) {
			try {
				JsonElement element = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
				if (!element.isJsonObject()) {
					continue;
				}
				JsonObject object = element.getAsJsonObject();
				if (!object.has("inventory") || !object.has("hotBar")) {
					continue;
				}

				List<String> slots = new ArrayList<>(Collections.nCopies(Profile.SIZE, ""));
				copy(object.getAsJsonArray("hotBar"), slots, 0, Profile.HOTBAR_SIZE);
				copy(object.getAsJsonArray("inventory"), slots, Profile.HOTBAR_SIZE, Profile.SIZE - Profile.HOTBAR_SIZE);

				String fileName = file.getFileName().toString();
				Profile profile = new Profile(UUID.randomUUID().toString(), fileName.substring(0, fileName.length() - ".json".length()), slots, SlotMode.getDefaults(), null, null);
				if (!profile.getRawSlots().stream().allMatch(String::isEmpty)) {
					JsonElement json = Profile.CODEC.encodeStart(JsonOps.INSTANCE,profile).getOrThrow();
					Files.writeString(profilesDirectory.resolve(profile.getId() + ".json"), gson.toJson(json), StandardCharsets.UTF_8);
				}

				Files.createDirectories(legacyDirectory);
				Files.move(file, legacyDirectory.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
				SpecificSlots.LOGGER.info("Imported old Specific Slots config {}", fileName);
			} catch (Exception e) {
				SpecificSlots.LOGGER.warn("Failed to import old Specific Slots config {}", file, e);
			}
		}
	}

	private static void copy(JsonArray array, List<String> slots, int offset, int amount) {
		if (array == null) {
			return;
		}
		for (int i = 0; i < amount && i < array.size(); i++) {
			String id = array.get(i).getAsString();
			slots.set(offset + i, id.equals("minecraft:air") ? "" : id);
		}
	}
}
