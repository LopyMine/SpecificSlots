package net.lopymine.specificslots.yacl;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.gui.YACLScreen;
import java.util.*;
import java.util.function.BooleanSupplier;
import net.lopymine.specificslots.SpecificSlots;
import net.minecraft.network.chat.contents.TranslatableContents;

public class OptionDependencies {

	private final Map<String, Option<?>> options = new HashMap<>();
	private final Map<Option<?>, BooleanSupplier> conditions = new LinkedHashMap<>();

	public OptionDependencies(YACLScreen screen) {
		for (ConfigCategory category : screen.config.categories()) {
			for (OptionGroup group : category.groups()) {
				for (Option<?> option : group.options()) {
					if (option.name().getContents() instanceof TranslatableContents contents) {
						this.options.put(contents.getKey(), option);
					}
				}
			}
		}
	}

	public OptionDependencies when(BooleanSupplier condition, String... ids) {
		for (String id : ids) {
			this.conditions.merge(this.get(id), condition, (first, second) -> () -> first.getAsBoolean() && second.getAsBoolean());
		}
		return this;
	}

	public boolean isEnabled(String id) {
		return this.is(id, true);
	}

	public boolean is(String id, Object value) {
		return value.equals(this.get(id).pendingValue());
	}

	public void track() {
		for (Option<?> option : this.options.values()) {
			if (!(option instanceof ButtonOption)) {
				option.addListener((changed, value) -> this.update());
			}
		}
		this.update();
	}

	private void update() {
		this.conditions.forEach((option, condition) -> option.setAvailable(condition.getAsBoolean()));
	}

	private Option<?> get(String id) {
		return Objects.requireNonNull(this.options.get("%s.modmenu.option.%s.name".formatted(SpecificSlots.MOD_ID, id)), id);
	}
}
