package com.stamperl.ageoftraders.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;

public abstract class ScaledTradersHandledScreen<T extends ScreenHandler> extends HandledScreen<T> {
	private TradersUiLayout.Rect frame = new TradersUiLayout.Rect(0, 0, 0, 0);

	protected ScaledTradersHandledScreen(T handler, PlayerInventory inventory, Text title, int backgroundWidth, int backgroundHeight) {
		super(handler, inventory, title);
		this.backgroundWidth = backgroundWidth;
		this.backgroundHeight = backgroundHeight;
	}

	@Override
	protected void init() {
		super.init();
		this.titleX = 0;
		this.titleY = 0;
		this.playerInventoryTitleX = 0;
		this.playerInventoryTitleY = 0;
		syncLayout();
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		syncLayout();
		this.renderBackground(context);
		super.render(context, mouseX, mouseY, delta);
		drawMouseoverTooltip(context, mouseX, mouseY);
	}

	protected final TradersUiLayout.Rect frame() {
		return frame;
	}

	private void syncLayout() {
		frame = TradersUiLayout.centeredPanel(this);
		this.x = frame.x();
		this.y = frame.y();
		layoutSlots(frame);
	}

	protected abstract void layoutSlots(TradersUiLayout.Rect frame);
}
