package com.stamperl.ageoftraders.screen;

import com.stamperl.ageoftraders.economy.AgeOfSiegeAccess;
import com.stamperl.ageoftraders.economy.TraderAgeSnapshot;
import com.stamperl.ageoftraders.quest.PlayerQuestData;
import com.stamperl.ageoftraders.quest.QuestManager;
import com.stamperl.ageoftraders.quest.QuestOffer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class QuestScreenHandler extends ScreenHandler {
	private static final int OFFER_COUNT = 5;
	private static final int ACTIVE_INDEX = 5;
	private static final int CLAIM_INDEX = 6;

	private final SimpleInventory displayInventory = new SimpleInventory(7);
	private final PropertyDelegate properties = new ArrayPropertyDelegate(4);

	public QuestScreenHandler(int syncId, PlayerInventory inventory, PacketByteBuf buf) {
		this(syncId, inventory);
	}

	public QuestScreenHandler(int syncId, PlayerInventory inventory) {
		super(ModScreenHandlers.QUEST, syncId);
		addProperties(properties);

		addSlot(new DisplaySlot(displayInventory, 0, 32, 22));
		addSlot(new DisplaySlot(displayInventory, 1, 50, 22));
		addSlot(new DisplaySlot(displayInventory, 2, 68, 22));
		addSlot(new DisplaySlot(displayInventory, 3, 86, 22));
		addSlot(new DisplaySlot(displayInventory, 4, 104, 22));
		addSlot(new DisplaySlot(displayInventory, ACTIVE_INDEX, 170, 84));
		addSlot(new DisplaySlot(displayInventory, CLAIM_INDEX, 206, 84));

		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				addSlot(new Slot(inventory, column + row * 9 + 9, 38 + column * 18, 138 + row * 18));
			}
		}
		for (int column = 0; column < 9; column++) {
			addSlot(new Slot(inventory, column, 38 + column * 18, 196));
		}

		refresh(inventory.player);
	}

	@Override
	public boolean canUse(PlayerEntity player) {
		return true;
	}

	public int getQuestReward() {
		return properties.get(0);
	}

	public int getQuestProgress() {
		return properties.get(1);
	}

	public int getQuestTarget() {
		return properties.get(2);
	}

	public int getVisibleOffers() {
		return properties.get(3);
	}

	@Override
	public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity player) {
		if (player instanceof ServerPlayerEntity serverPlayer && slotIndex >= 0 && slotIndex < 7) {
			TraderAgeSnapshot age = AgeOfSiegeAccess.getAgeSnapshot(serverPlayer.getServer());
			if (slotIndex < OFFER_COUNT) {
				if (QuestManager.acceptOffer(serverPlayer, slotIndex, age)) {
					serverPlayer.sendMessage(Text.literal("Quest accepted from Snik Waxgrundle.").formatted(Formatting.GREEN), true);
				}
				refresh(serverPlayer);
				return;
			}
			if (slotIndex == CLAIM_INDEX) {
				QuestManager.claimActiveQuest(serverPlayer, age);
				refresh(serverPlayer);
				return;
			}
			return;
		}
		super.onSlotClick(slotIndex, button, actionType, player);
		refresh(player);
	}

	@Override
	public ItemStack quickMove(PlayerEntity player, int slotIndex) {
		return ItemStack.EMPTY;
	}

	private void refresh(PlayerEntity player) {
		if (!(player instanceof ServerPlayerEntity serverPlayer) || serverPlayer.getServer() == null) {
			return;
		}
		TraderAgeSnapshot age = AgeOfSiegeAccess.getAgeSnapshot(serverPlayer.getServer());
		QuestManager.ensureOffers(serverPlayer, age);
		QuestManager.refreshProgress(serverPlayer);
		PlayerQuestData data = QuestManager.getOrCreateData(serverPlayer);
		properties.set(3, QuestManager.getOfferCount(serverPlayer));

		for (int i = 0; i < OFFER_COUNT; i++) {
			displayInventory.setStack(i, ItemStack.EMPTY);
			if (i < data.offers().size()) {
				displayInventory.setStack(i, questItem(data.offers().get(i), "Accept Quest"));
			}
		}

		QuestOffer active = data.activeQuest();
		if (active == null) {
			displayInventory.setStack(ACTIVE_INDEX, named(Items.WRITABLE_BOOK, "No Active Quest"));
			displayInventory.setStack(CLAIM_INDEX, named(Items.BARRIER, "No Quest To Claim"));
			properties.set(0, 0);
			properties.set(1, 0);
			properties.set(2, 0);
			properties.set(3, QuestManager.getOfferCount(serverPlayer));
		} else {
			displayInventory.setStack(ACTIVE_INDEX, questItem(active, "Active Quest"));
			displayInventory.setStack(CLAIM_INDEX, named(active.isComplete() ? Items.EMERALD : Items.CLOCK, active.isComplete() ? "Claim Reward" : "Quest In Progress"));
			properties.set(0, active.rewardCoins());
			properties.set(1, active.progress());
			properties.set(2, active.targetCount());
		}
		sendContentUpdates();
	}

	private static ItemStack questItem(QuestOffer offer, String prefix) {
		ItemStack stack = switch (offer.definition().type()) {
			case KILL_ENTITY -> new ItemStack(Items.MAP);
			case KILL_SIEGE -> new ItemStack(Items.FIRE_CHARGE);
			case COLLECT_ITEM -> new ItemStack(Items.PAPER);
		};
		stack.setCustomName(Text.literal(prefix + ": " + offer.definition().title()));
		return stack;
	}

	private static ItemStack named(net.minecraft.item.Item item, String name) {
		ItemStack stack = new ItemStack(item);
		stack.setCustomName(Text.literal(name));
		return stack;
	}

	private static class DisplaySlot extends Slot {
		private DisplaySlot(Inventory inventory, int index, int x, int y) {
			super(inventory, index, x, y);
		}

		@Override
		public boolean canInsert(ItemStack stack) {
			return false;
		}

		@Override
		public boolean canTakeItems(PlayerEntity playerEntity) {
			return false;
		}
	}
}
