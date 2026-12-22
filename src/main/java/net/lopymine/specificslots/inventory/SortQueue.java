package net.lopymine.specificslots.inventory;

import java.util.List;
import net.lopymine.mossylib.utils.ScreenUtils;
import net.lopymine.specificslots.inventory.SortPlanner.Move;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.player.LocalPlayer;

public class SortQueue {

	private static final SortQueue INSTANCE = new SortQueue();

	private int remaining;

	public static SortQueue getInstance() {
		return INSTANCE;
	}

	public void start(int moves) {
		this.remaining = moves;
	}

	public void stop() {
		this.remaining = 0;
	}

	public boolean isRunning() {
		return this.remaining > 0;
	}

	public void tick(Minecraft minecraft) {
		if (!this.isRunning()) {
			return;
		}
		LocalPlayer player = minecraft.player;
		if (player == null || !player.isAlive() || player.isSpectator() || !player.containerMenu.getCarried().isEmpty() || ScreenUtils.current() instanceof CreativeModeInventoryScreen) {
			this.stop();
			return;
		}
		List<Move> moves = InventorySorter.planActive();
		if (moves.isEmpty() || !SlotSwapper.swap(player, moves.get(0).from(), moves.get(0).to())) {
			this.stop();
			return;
		}
		this.remaining--;
	}
}
