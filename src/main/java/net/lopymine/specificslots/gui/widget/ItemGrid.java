package net.lopymine.specificslots.gui.widget;

import java.util.List;
import lombok.*;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.render.GuiDraw;
import net.minecraft.client.gui.*;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

public class ItemGrid {

	private static final int CELL = 18;

	private final ItemRenderer renderer;
	@Getter
	private List<Item> items = List.of();
	@Setter
	@Nullable
	private Item selected;

	private int panelX;
	private int panelY;
	private int panelWidth;
	private int panelHeight;
	private int gridX;
	private int gridY;
	private int columns = 1;
	private int rows = 1;
	private int scrollRow;
	private boolean draggingScroller;

	public ItemGrid(ItemRenderer renderer) {
		this.renderer = renderer;
	}

	public static int getPanelWidth(int columns) {
		return columns * CELL + 22;
	}

	public void setItems(List<Item> items) {
		this.items     = items;
		this.scrollRow = 0;
	}

	public void setBounds(int x, int y, int columns, int height) {
		this.panelX      = x;
		this.panelY      = y;
		this.panelWidth  = getPanelWidth(columns);
		this.panelHeight = height;
		this.columns     = columns;
		this.rows        = Math.max(1, (height - 14) / CELL);
		this.gridX       = x + 7;
		this.gridY       = y + (height - this.rows * CELL) / 2;
		this.clampScroll();
	}

	public int extract(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
		int gridWidth = this.columns * CELL;
		int gridHeight = this.rows * CELL;
		ProfilePanel.drawFrame(graphics, this.panelX, this.panelY, this.panelWidth, this.panelHeight);

		int hovered = this.getCell(mouseX, mouseY);
		int first = this.scrollRow * this.columns;
		for (int cell = 0; cell < this.rows * this.columns; cell++) {
			int index = first + cell;
			int x = this.gridX + cell % this.columns * CELL;
			int y = this.gridY + cell / this.columns * CELL;
			GuiDraw.slot(graphics, x, y);
			if (index >= this.items.size()) {
				continue;
			}
			if (index == hovered) {
				GuiDraw.slotHighlightBack(graphics, x + 1, y + 1);
			}
			this.renderer.draw(graphics, this.items.get(index), x + 1, y + 1);
			if (index == hovered) {
				GuiDraw.slotHighlightFront(graphics, x + 1, y + 1);
			}
			if (this.items.get(index) == this.selected) {
				graphics.outline(x, y, CELL, CELL, 0xFFFFFFFF);
			}
		}

		if (this.items.isEmpty()) {
			graphics.centeredText(font, SpecificSlots.text("screen.editor.nothing_found"), this.gridX + gridWidth / 2, this.gridY + gridHeight / 2 - 4, 0xFFE0E0E0);
		}

		int scrollerX = this.getScrollerX();
		int maxScroll = this.getMaxScroll();
		int thumbHeight = maxScroll <= 0 ? gridHeight : Math.max(10, gridHeight * this.rows / (this.rows + maxScroll));
		int thumbY = maxScroll <= 0 ? this.gridY : this.gridY + Math.round((gridHeight - thumbHeight) * (this.scrollRow / (float) maxScroll));
		GuiDraw.scroller(graphics, scrollerX, this.gridY, 6, gridHeight, thumbY, thumbHeight);
		return hovered;
	}

	public int getCell(double mouseX, double mouseY) {
		if (mouseX < this.gridX || mouseY < this.gridY) {
			return -1;
		}
		int column = (int) ((mouseX - this.gridX) / CELL);
		int row = (int) ((mouseY - this.gridY) / CELL);
		if (column >= this.columns || row >= this.rows) {
			return -1;
		}
		int index = (this.scrollRow + row) * this.columns + column;
		return index < this.items.size() ? index : -1;
	}

	public boolean startScrolling(double mouseX, double mouseY) {
		int scrollerX = this.getScrollerX();
		if (mouseX < scrollerX || mouseX >= scrollerX + 6 || mouseY < this.gridY || mouseY >= this.gridY + this.rows * CELL) {
			return false;
		}
		this.draggingScroller = true;
		this.scrollTo(mouseY);
		return true;
	}

	public boolean drag(double mouseY) {
		if (this.draggingScroller) {
			this.scrollTo(mouseY);
		}
		return this.draggingScroller;
	}

	public void stopScrolling() {
		this.draggingScroller = false;
	}

	public boolean isInside(double mouseX, double mouseY) {
		return mouseX >= this.panelX && mouseX < this.panelX + this.panelWidth && mouseY >= this.panelY && mouseY < this.panelY + this.panelHeight;
	}

	public boolean scroll(double mouseX, double mouseY, double amount) {
		if (!this.isInside(mouseX, mouseY) || amount == 0.0) {
			return false;
		}
		this.scrollRow -= (int) Math.signum(amount);
		this.clampScroll();
		return true;
	}

	private void scrollTo(double mouseY) {
		double progress = (mouseY - this.gridY) / (this.rows * (double) CELL);
		this.scrollRow = (int) Math.round(progress * this.getMaxScroll());
		this.clampScroll();
	}

	private int getScrollerX() {
		return this.gridX + this.columns * CELL + 2;
	}

	private int getMaxScroll() {
		int totalRows = (this.items.size() + this.columns - 1) / this.columns;
		return Math.max(0, totalRows - this.rows);
	}

	private void clampScroll() {
		this.scrollRow = Mth.clamp(this.scrollRow, 0, this.getMaxScroll());
	}

	@FunctionalInterface
	public interface ItemRenderer {

		void draw(GuiGraphicsExtractor graphics, Item item, int x, int y);

	}
}
