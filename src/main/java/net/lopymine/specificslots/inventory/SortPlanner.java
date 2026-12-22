package net.lopymine.specificslots.inventory;

import java.util.*;
import net.lopymine.specificslots.profile.Profile;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;

public class SortPlanner {

	public static List<Move> plan(Profile profile, Inventory inventory, boolean hotbarFirst) {
		ItemStack[] stacks = new ItemStack[Profile.SIZE];
		for (int i = 0; i < Profile.SIZE; i++) {
			stacks[i] = inventory.getItem(i);
		}
		return plan(profile.getItems(), profile.getAnyItemFlags(), stacks, hotbarFirst);
	}

	public static List<Move> plan(Item[] expected, boolean[] ignored, ItemStack[] stacks, boolean hotbarFirst) {
		ItemStack[] simulated = stacks.clone();
		List<Move> moves = new ArrayList<>();
		for (int target : order(hotbarFirst)) {
			Item item = expected[target];
			if (item == null || ignored[target] || simulated[target].is(item)) {
				continue;
			}
			int source = findSource(expected, ignored, simulated, item, target);
			if (source < 0) {
				continue;
			}
			moves.add(new Move(source, target));
			ItemStack swap = simulated[source];
			simulated[source] = simulated[target];
			simulated[target] = swap;
		}
		return moves;
	}

	public static ItemStack[] apply(ItemStack[] stacks, List<Move> moves) {
		ItemStack[] result = stacks.clone();
		for (Move move : moves) {
			ItemStack swap = result[move.from()];
			result[move.from()] = result[move.to()];
			result[move.to()] = swap;
		}
		return result;
	}

	private static int findSource(Item[] expected, boolean[] ignored, ItemStack[] stacks, Item item, int target) {
		int best = -1;
		int bestScore = Integer.MIN_VALUE;
		for (int i = 0; i < stacks.length; i++) {
			if (i == target || ignored[i] || !stacks[i].is(item) || expected[i] == item) {
				continue;
			}
			int score = (expected[i] == null ? 1000 : 0) + stacks[i].getCount();
			if (score > bestScore) {
				bestScore = score;
				best      = i;
			}
		}
		return best;
	}

	public static int[] order(boolean hotbarFirst) {
		int[] order = new int[Profile.SIZE];
		for (int i = 0; i < Profile.SIZE; i++) {
			order[i] = hotbarFirst ? i : (i + Profile.HOTBAR_SIZE) % Profile.SIZE;
		}
		return order;
	}

	public record Move(int from, int to) {

	}
}
