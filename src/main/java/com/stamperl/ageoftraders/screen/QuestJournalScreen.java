package com.stamperl.ageoftraders.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;

public class QuestJournalScreen extends Screen {
	private final ItemStack journal;
	private TradersUiLayout.Rect panel = new TradersUiLayout.Rect(0, 0, TradersUiLayout.PANEL_WIDTH, TradersUiLayout.PANEL_HEIGHT);
	private TradersUiLayout.Rect closeButton = new TradersUiLayout.Rect(0, 0, 92, 24);

	public QuestJournalScreen(ItemStack journal) {
		super(Text.literal("Quest Ledger"));
		this.journal = journal;
	}

	@Override
	protected void init() {
		super.init();
		syncLayout();
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		syncLayout();
		this.renderBackground(context);
		context.fill(0, 0, this.width, this.height, TradersUiTheme.SCRIM);

		TradersUiTheme.drawFrame(context, panel.x(), panel.y(), panel.width(), panel.height());
		TradersUiTheme.drawPanelHeader(context, panel.x() + 12, panel.y() + 12, panel.width() - 24, 42);
		context.drawText(this.textRenderer, this.title, panel.x() + 24, panel.y() + 24, TradersUiTheme.TEXT_PRIMARY, false);
		context.drawText(this.textRenderer, Text.literal("Snik Waxgrundle"), panel.x() + 24, panel.y() + 36, TradersUiTheme.TEXT_SECONDARY, false);

		int contentTop = panel.y() + 64;
		int contentHeight = panel.height() - 108;
		int leftWidth = (panel.width() - 40) / 2;
		int rightWidth = panel.width() - 40 - leftWidth - 12;
		int leftX = panel.x() + 12;
		int rightX = panel.x() + 24 + leftWidth;

		TradersUiTheme.drawCard(context, leftX, contentTop, leftWidth, contentHeight);
		TradersUiTheme.drawCard(context, rightX, contentTop, rightWidth, contentHeight);
		TradersUiTheme.drawCard(context, closeButton.x(), closeButton.y(), closeButton.width(), closeButton.height());

		NbtCompound nbt = journal.getNbt();
		boolean hasQuest = nbt != null && nbt.getBoolean("JournalHasActiveQuest");
		String questTitle = stringOr(nbt, "JournalQuestTitle", "No active contract");
		String description = stringOr(nbt, "JournalDescription", "Visit Snik Waxgrundle to choose a new job.");
		String reward = stringOr(nbt, "JournalRewardText", "Reward: 0 coins");
		String progress = stringOr(nbt, "JournalProgressText", "Completed: 0 / 0");
		String target = stringOr(nbt, "JournalTargetText", "Target: None");
		String status = stringOr(nbt, "JournalStatusText", hasQuest ? "In progress" : "No active quest");

		context.drawText(this.textRenderer, Text.literal("Mission Brief"), leftX + 12, contentTop + 10, TradersUiTheme.TEXT_WARM, false);
		context.drawText(this.textRenderer, Text.literal(questTitle), leftX + 12, contentTop + 28, TradersUiTheme.TEXT_PRIMARY, false);
		int leftY = TradersUiTheme.drawWrappedText(context, this.textRenderer, Text.literal(description), leftX + 12, contentTop + 48, leftWidth - 24, TradersUiTheme.TEXT_SECONDARY);
		leftY += 12;
		context.drawText(this.textRenderer, Text.literal(reward), leftX + 12, leftY, TradersUiTheme.TEXT_ACCENT, false);

		context.drawText(this.textRenderer, Text.literal("Field Progress"), rightX + 12, contentTop + 10, TradersUiTheme.TEXT_WARM, false);
		context.drawText(this.textRenderer, Text.literal(progress), rightX + 12, contentTop + 34, TradersUiTheme.TEXT_PRIMARY, false);
		context.drawText(this.textRenderer, Text.literal(target), rightX + 12, contentTop + 52, TradersUiTheme.TEXT_SECONDARY, false);
		TradersUiTheme.drawCard(context, rightX + 12, contentTop + 82, rightWidth - 24, 34);
		context.drawText(this.textRenderer, Text.literal("Status"), rightX + 22, contentTop + 92, TradersUiTheme.TEXT_MUTED, false);
		context.drawText(this.textRenderer, Text.literal(status), rightX + 82, contentTop + 92, hasQuest ? TradersUiTheme.TEXT_SUCCESS : TradersUiTheme.TEXT_WARNING, false);
		if (!hasQuest) {
			TradersUiTheme.drawWrappedText(context, this.textRenderer, Text.literal("The ledger updates whenever a new contract is taken from Snik."), rightX + 12, contentTop + 126, rightWidth - 24, TradersUiTheme.TEXT_MUTED);
		}

		int closeLabelWidth = this.textRenderer.getWidth("Close");
		context.drawText(this.textRenderer, Text.literal("Close"), closeButton.x() + (closeButton.width() - closeLabelWidth) / 2, closeButton.y() + 8, TradersUiTheme.TEXT_PRIMARY, false);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (button == 0 && mouseX >= closeButton.x() && mouseX < closeButton.right() && mouseY >= closeButton.y() && mouseY < closeButton.bottom()) {
			close();
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	private void syncLayout() {
		this.panel = TradersUiLayout.centeredPanel(this);
		this.closeButton = new TradersUiLayout.Rect(panel.x() + panel.width() - 116, panel.y() + panel.height() - 36, 92, 24);
	}

	private static String stringOr(NbtCompound nbt, String key, String fallback) {
		return nbt != null && nbt.contains(key) ? nbt.getString(key) : fallback;
	}
}
