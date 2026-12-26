package net.lopymine.specificslots.inventory;

import java.util.*;
import net.lopymine.specificslots.profile.Profile;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;

public class SortPlanner {

	public static List<Move> plan(Profile profile, Inventory inventory, boolean hotbarFirst, boolean stackItems) {
		ItemStack[] stacks = new ItemStack[Profile.SIZE];
		for (int i = 0; i < Profile.SIZE; i++) {
			stacks[i] = inventory.getItem(i);
		}
		return plan(profile.getItems(), profile.getAnyItemFlags(), stacks, hotbarFirst, stackItems);
	}

	public static List<Move> plan(Item[] expected, boolean[] ignored, ItemStack[] stacks, boolean hotbarFirst, boolean stackItems) {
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
		if (stackItems) {
			planMerges(expected, ignored, simulated, hotbarFirst, moves);
		}
		return moves;
	}

	private static void planMerges(Item[] expected, boolean[] ignored, ItemStack[] stacks, boolean hotbarFirst, List<Move> moves) {
		for (int target : order(hotbarFirst)) {
			Item item = expected[target];
			if (item == null || ignored[target] || !stacks[target].is(item)) {
				continue;
			}
			int source;
			while (stacks[target].getCount() < stacks[target].getMaxStackSize() && (source = findMergeSource(expected, ignored, stacks, target)) >= 0) {
				Move move = new Move(source, target, true);
				moves.add(move);
				merge(stacks, move);
			}
		}
	}

	private static int findMergeSource(Item[] expected, boolean[] ignored, ItemStack[] stacks, int target) {
		int best = -1;
		for (int i = 0; i < stacks.length; i++) {
			if (i == target || ignored[i] || expected[i] == expected[target] || !isSameItem(stacks[i], stacks[target])) {
				continue;
			}
			if (best < 0 || stacks[i].getCount() < stacks[best].getCount()) {
				best = i;
			}
		}
		return best;
	}

	private static boolean isSameItem(ItemStack first, ItemStack second) {
		//? if >=1.20.5 {
		return ItemStack.isSameItemSameComponents(first, second);
		//?} else {
		/*return ItemStack.isSameItemSameTags(first, second);
		*///?}
	}

	private static void merge(ItemStack[] stacks, Move move) {
		ItemStack source = stacks[move.from()];
		ItemStack target = stacks[move.to()];
		int amount = Math.min(source.getCount(), target.getMaxStackSize() - target.getCount());
		stacks[move.from()] = source.getCount() == amount ? ItemStack.EMPTY : source.copyWithCount(source.getCount() - amount);
		stacks[move.to()]   = target.copyWithCount(target.getCount() + amount);
	}

	public static ItemStack[] apply(ItemStack[] stacks, List<Move> moves) {
		ItemStack[] result = stacks.clone();
		for (Move move : moves) {
			if (move.merge()) {
				merge(result, move);
				continue;
			}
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
			int score =  (expected[i] == null ? 1000 : 0) + stacks[i].getCount();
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

	public record Move(int from, int to, boolean merge) {

		public Move(int from, int to) {
			this(from,to, false);
		}
	}
}
