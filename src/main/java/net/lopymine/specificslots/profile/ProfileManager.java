package net.lopymine.specificslots.profile;

import com.google.gson.*;
import com.mojang.serialization.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import lombok.Getter;
import net.lopymine.mossylib.loader.MossyLoader;
import net.lopymine.mossylib.logger.MossyLogger;
import net.lopymine.specificslots.SpecificSlots;
import org.jetbrains.annotations.Nullable;

public class ProfileManager {

	private static final MossyLogger LOGGER = SpecificSlots.LOGGER.extend("Profiles");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final ExecutorService IO = Executors.newSingleThreadExecutor(runnable -> {
		Thread thread = new Thread(runnable, "Specific Slots IO");
		thread.setDaemon(true);
		return thread;
	});

	@Nullable
	private static ProfileManager instance;

	private final Path directory = MossyLoader.getConfigDir().resolve(SpecificSlots.MOD_ID);
	private final Path profilesDirectory = this.directory.resolve("profiles");
	private final Path stateFile = this.directory.resolve("state.json");
	private final List<Profile> profiles = new ArrayList<>();
	private final Map<String, Path> files = new HashMap<>();
	private ProfilesState state = ProfilesState.empty();
	@Getter
	@Nullable
	private ServerInfo server;
	@Nullable
	private Profile temporaryProfile;

	private ProfileManager() {
	}

	public static ProfileManager getInstance() {
		if (instance == null) {
			instance = new ProfileManager();
			instance.load();
		}
		return instance;
	}

	public List<Profile> getProfiles() {
		return Collections.unmodifiableList(this.profiles);
	}

	public int size() {
		return this.profiles.size();
	}

	public int indexOf(@Nullable Profile profile) {
		return profile == null ? -1 : this.profiles.indexOf(profile);
	}

	@Nullable
	public Profile getProfile(String id) {
		for(Profile profile : this.profiles) {
			if (profile.getId().equals(id)) {
				return profile;
			}
		}
		return null;
	}

	@Nullable
	public Profile getActiveProfile() {
		return this.temporaryProfile != null ? this.temporaryProfile : this.getPermanentProfile();
	}

	@Nullable
	private Profile getPermanentProfile() {
		Profile serverProfile = this.getServerProfile();
		return serverProfile != null ? serverProfile : this.getDefaultProfile();
	}

	public boolean isActive(Profile profile) {
		return profile == this.getActiveProfile();
	}

	public void selectTemporarily(Profile profile) {
		this.temporaryProfile = profile == this.getPermanentProfile() ? null : profile;
	}

	@Nullable
	public Profile getDefaultProfile() {
		return this.getProfile(this.state.getDefaultProfile());
	}

	public boolean isDefault(Profile profile) {
		return profile.getId().equals(this.state.getDefaultProfile());
	}

	public void setDefault(@Nullable Profile profile) {
		this.state.setDefaultProfile(profile == null ? "" : profile.getId());
		this.saveState();
	}

	public void setServer(@Nullable ServerInfo server) {
		if (server == null || !server.equals(this.server)) {
			this.temporaryProfile = null;
		}
		this.server = server;
	}

	@Nullable
	public Profile getServerProfile() {
		if (this.server == null) {
			return null;
		}
		String id = this.state.getServers().get(this.server.key());
		return id == null ? null : this.getProfile(id);
	}

	public boolean isBoundToServer(Profile profile) {
		return profile == this.getServerProfile();
	}

	public void bindToServer(@Nullable Profile profile) {
		if (this.server == null) {
			return;
		}
		if (profile == null) {
			this.state.getServers().remove(this.server.key());
		} else {
			this.state.getServers().put(this.server.key(), profile.getId());
			this.temporaryProfile = null;
		}
		this.saveState();
	}

	public boolean isAutoSortAllowed() {
		return this.server != null && this.state.getAutoSortServers().contains(this.server.key());
	}

	public void setAutoSortAllowed(boolean allowed) {
		if (this.server == null) {
			return;
		}
		if (allowed) {
			this.state.getAutoSortServers().add(this.server.key());
		} else {
			this.state.getAutoSortServers().remove(this.server.key());
		}
		this.saveState();
	}

	public List<ServerInfo> getServerBindings(Profile profile) {
		return this.state.getServers().entrySet().stream()
				.filter(entry -> entry.getValue().equals(profile.getId()))
				.map(entry -> ServerInfo.fromKey(entry.getKey()))
				.sorted(Comparator.comparing(ServerInfo::key))
				.toList();
	}

	@Nullable
	public Profile cycleActive(int direction) {
		if (this.profiles.isEmpty()) {
			return null;
		}
		Profile active = this.getActiveProfile();
		int index = active == null ? (direction > 0 ? -1 : 0) : this.profiles.indexOf(active);
		Profile next = this.profiles.get(Math.floorMod(index + direction, this.profiles.size()));
		this.selectTemporarily(next);
		return next;
	}

	public Profile create(String name, int index) {
		Profile profile = Profile.create(name);
		this.insert(profile, index);
		return profile;
	}

	public Profile duplicate(Profile source, String name) {
		Profile copy = source.copy(UUID.randomUUID().toString(), name);
		this.insert(copy, this.profiles.indexOf(source) + 1);
		return copy;
	}

	public void insert(Profile profile, int index) {
		int clamped = Math.max(0, Math.min(index, this.profiles.size()));
		this.profiles.add(clamped, profile);

		if (this.profiles.size() == 1 && this.getDefaultProfile() == null) {
			this.state.setDefaultProfile(profile.getId());
		}
		this.save(profile);
		this.saveState();
	}

	public void move(Profile profile, int index) {
		if (this.profiles.remove(profile)) {
			this.profiles.add(Math.max(0, Math.min(index, this.profiles.size())), profile);
		}
	}

	public void delete(Profile profile) {
		if (!this.profiles.remove(profile)) {
			return;
		}
		if (this.isDefault(profile)) {
			this.state.setDefaultProfile("");
		}
		if (this.temporaryProfile == profile) {
			this.temporaryProfile = null;
		}
		this.state.getServers().values().removeIf(id -> id.equals(profile.getId()));
		Path file = this.getProfileFile(profile);
		this.files.remove(profile.getId());
		IO.execute(() -> {
			try {
				Files.deleteIfExists(file);
			} catch (IOException e) {
				LOGGER.error("Failed to delete profile file {}", file, e);
			}
		});
		this.saveState();
	}

	public String nextProfileName() {
		Set<String> names = new HashSet<>();
		for (Profile profile : this.profiles) {
			names.add(profile.getName());
		}
		int number = this.profiles.size() + 1;
		String name;
		do {
			name = SpecificSlots.text("profile.default_name", number++).getString();
		} while (names.contains(name));
		return name;
	}

	public void save(Profile profile) {
		JsonElement json = Profile.CODEC.encodeStart(JsonOps.INSTANCE, profile).getOrThrow();
		this.write(this.getProfileFile(profile), GSON.toJson(json));
	}

	public void saveState() {
		this.state.setOrder(new ArrayList<>(this.profiles.stream().map(Profile::getId).toList()));
		JsonElement json = ProfilesState.CODEC.encodeStart(JsonOps.INSTANCE, this.state).getOrThrow();
		this.write(this.stateFile, GSON.toJson(json));
	}

	private void load() {
		try {
			boolean firstLaunch = !Files.exists(this.profilesDirectory);
			Files.createDirectories(this.profilesDirectory);
			if (firstLaunch) {
				LegacyProfilesImporter.importProfiles(this.directory, this.profilesDirectory, GSON);
			}
		} catch (IOException e) {
			LOGGER.error("Failed to create profiles directory", e);
		}

		ProfilesState saved = this.read(this.stateFile, ProfilesState.CODEC);
		if (saved == null) {
			this.backupState();
		}
		this.state = saved == null ? ProfilesState.empty() : saved;

		Map<String, Profile> loaded = new LinkedHashMap<>();
		try (Stream<Path> files = Files.list(this.profilesDirectory)) {
			files.filter(path -> path.getFileName().toString().endsWith(".json"))
					.sorted()
					.forEach(path -> {
						Profile profile = this.read(path, Profile.CODEC);
						if (profile == null) {
							return;
						}
						boolean duplicate = loaded.containsKey(profile.getId());
						Profile unique = duplicate ? profile.copy(UUID.randomUUID().toString(), profile.getName()) : profile;
						loaded.put(unique.getId(), unique);
						this.files.put(unique.getId(), path);
						if (duplicate) {
							this.save(unique);
						}
					});
		} catch (IOException e) {
			LOGGER.error("Failed to list profiles", e);
		}

		this.profiles.clear();
		for (String id : this.state.getOrder()) {
			Profile profile = loaded.remove(id);
			if (profile != null) {
				this.profiles.add(profile);
			}
		}
		this.profiles.addAll(loaded.values());

		if (saved == null && !this.profiles.isEmpty()) {
			this.state.setDefaultProfile(this.profiles.get(0).getId());
		}
		this.saveState();
		LOGGER.info("Loaded {} profiles", this.profiles.size());
	}

	private void backupState() {
		if (!Files.exists(this.stateFile)) {
			return;
		}
		Path backup = this.stateFile.resolveSibling(this.stateFile.getFileName() + ".backup");
		try {
			Files.copy(this.stateFile, backup, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			LOGGER.error("Failed to back up {}", this.stateFile, e);
		}
	}

	@Nullable
	private <T> T read(Path path, Codec<T> codec) {
		if (!Files.exists(path)) {
			return null;
		}
		try {
			JsonElement json = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8));
			return codec.parse(JsonOps.INSTANCE, json).getOrThrow();
		} catch (Exception e) {
			LOGGER.error("Failed to read {}", path, e);
			return null;
		}
	}

	private void write(Path path, String content) {
		IO.execute(() -> {
			try {
				Files.createDirectories(path.getParent());
				Path temp = path.resolveSibling(path.getFileName() + ".tmp");
				Files.writeString(temp, content, StandardCharsets.UTF_8);
				Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (IOException e) {
				LOGGER.error("Failed to write {}", path, e);
			}
		});
	}

	private Path getProfileFile(Profile profile) {
		return this.files.computeIfAbsent(profile.getId(), id -> this.profilesDirectory.resolve(id + ".json"));
	}
}
