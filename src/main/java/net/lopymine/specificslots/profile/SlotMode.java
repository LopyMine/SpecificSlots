package net.lopymine.specificslots.profile;

public enum SlotMode {

	STRICT,
	ANY_ITEM,
	LOCKED;

	public static SlotMode getDefault(int index) {
		return index < Profile.SIZE ? STRICT : ANY_ITEM;
	}

	public static SlotMode[] getDefaults() {
		SlotMode[] modes = new SlotMode[Profile.TOTAL_SIZE];
		for (int i = 0; i < modes.length; i++) {
			modes[i] = getDefault(i);
		}
		return modes;
	}
}
