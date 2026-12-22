package net.lopymine.specificslots.profile;

import java.nio.file.Path;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.Nullable;

public record ServerInfo(String key, String displayName, boolean world) {

	public static String getPlace(@Nullable ServerInfo server) {
		return server != null && server.world() ? "world" : "server";
	}

	public static ServerInfo fromKey(String key) {
		int separator = key.indexOf(':');
		return new ServerInfo(key, key.substring(separator + 1), key.startsWith("world:"));
	}

	@Nullable
	public static ServerInfo capture(Minecraft minecraft) {
		MinecraftServer singleplayer = minecraft.getSingleplayerServer();
		if (singleplayer != null) {
			Path root = singleplayer.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
			Path folder = root.getFileName();
			String id = folder == null ? singleplayer.getWorldData().getLevelName() : folder.toString();
			return new ServerInfo("world:" + id, singleplayer.getWorldData().getLevelName(), true);
		}

		ServerData server = minecraft.getCurrentServer();
		if (server == null) {
			return null;
		}

		//? if >=1.20.5 {
		if (server.isRealm()) {
		//?} else {
		/*if (minecraft.isConnectedToRealms()) {
		*///?}
			return new ServerInfo("realms:" + server.name, server.name, false);
		}

		String address = server.ip.trim().toLowerCase(Locale.ROOT);
		return new ServerInfo("server:" + address, server.name.isBlank() ? server.ip : server.name, false);
	}
}
