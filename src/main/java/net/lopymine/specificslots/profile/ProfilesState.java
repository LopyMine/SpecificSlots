package net.lopymine.specificslots.profile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfilesState {

	public static final Codec<ProfilesState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.STRING.listOf().optionalFieldOf("order", List.of()).forGetter(ProfilesState::getOrder),
			Codec.STRING.optionalFieldOf("default_profile", "").forGetter(ProfilesState::getDefaultProfile),
			Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("servers", Map.of()).forGetter(ProfilesState::getServers),
			Codec.STRING.listOf().optionalFieldOf("auto_sort_servers", List.of()).forGetter(state -> List.copyOf(state.getAutoSortServers()))
	).apply(instance, ProfilesState::new));

	private List<String> order;
	private String defaultProfile;
	private Map<String, String> servers;
	private Set<String> autoSortServers;

	public ProfilesState(List<String> order, String defaultProfile, Map<String, String> servers, List<String> autoSortServers) {
		this.order           = new ArrayList<>(order);
		this.defaultProfile  = defaultProfile;
		this.servers         = new HashMap<>(servers);
		this.autoSortServers = new LinkedHashSet<>(autoSortServers);
	}

	public static ProfilesState empty() {
		return new ProfilesState(List.of(), "", Map.of(), List.of());
	}
}
