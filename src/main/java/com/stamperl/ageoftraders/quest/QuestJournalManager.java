package com.stamperl.ageoftraders.quest;

import com.stamperl.ageoftraders.item.ModItems;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class QuestJournalManager {
	private static final String JOURNAL_FLAG = "AgeOfTradersQuestJournal";

	private QuestJournalManager() {
	}

	public static void sync(ServerPlayerEntity player, QuestOffer activeQuest) {
		ItemStack journal = findJournal(player);
		if (journal.isEmpty()) {
			journal = createJournal();
			if (!player.getInventory().insertStack(journal)) {
				player.dropItem(journal, false);
			}
			journal = findJournal(player);
			if (journal.isEmpty()) {
				return;
			}
		}
		writeJournal(journal, activeQuest);
		player.getInventory().markDirty();
	}

	private static ItemStack findJournal(ServerPlayerEntity player) {
		for (int i = 0; i < player.getInventory().size(); i++) {
			ItemStack stack = player.getInventory().getStack(i);
			if (isJournal(stack)) {
				if (stack.isOf(Items.WRITTEN_BOOK)) {
					ItemStack migrated = migrateLegacyJournal(stack);
					player.getInventory().setStack(i, migrated);
					return migrated;
				}
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}

	private static ItemStack createJournal() {
		ItemStack stack = new ItemStack(ModItems.QUEST_JOURNAL);
		stack.getOrCreateNbt().putBoolean(JOURNAL_FLAG, true);
		writeJournal(stack, null);
		return stack;
	}

	private static boolean isJournal(ItemStack stack) {
		return (stack.isOf(Items.WRITTEN_BOOK) || stack.isOf(ModItems.QUEST_JOURNAL))
			&& stack.hasNbt()
			&& stack.getNbt().getBoolean(JOURNAL_FLAG);
	}

	private static void writeJournal(ItemStack stack, QuestOffer activeQuest) {
		NbtCompound nbt = stack.getOrCreateNbt();
		nbt.putBoolean(JOURNAL_FLAG, true);
		nbt.putString("title", "Snik's Contract Ledger");
		nbt.putString("author", "Snik Waxgrundle");
		nbt.putInt("generation", 0);
		nbt.putBoolean("JournalHasActiveQuest", activeQuest != null);
		nbt.putString("JournalQuestTitle", activeQuest == null ? "" : activeQuest.definition().title());
		nbt.putString("JournalDescription", activeQuest == null ? "" : activeQuest.definition().description());
		nbt.putString("JournalRewardText", activeQuest == null ? "Reward: 0 coins" : "Reward: " + activeQuest.rewardCoins() + " coins");
		nbt.putString("JournalProgressText", activeQuest == null ? "Completed: 0 / 0" : "Completed: " + activeQuest.progress() + " / " + activeQuest.targetCount());
		nbt.putString("JournalTargetText", activeQuest == null ? "Target: None" : "Target: " + targetLabel(activeQuest));
		nbt.putString("JournalStatusText", activeQuest == null ? "No active quest" : (activeQuest.isComplete() ? "Ready to claim" : "In progress"));

		stack.setCustomName(Text.literal("Quest Ledger"));

		NbtList pages = new NbtList();
		pages.add(NbtString.of(Text.Serializer.toJson(pageOne(activeQuest))));
		if (activeQuest != null) {
			pages.add(NbtString.of(Text.Serializer.toJson(pageTwo(activeQuest))));
		}
		nbt.put("pages", pages);
	}

	private static Text pageOne(QuestOffer activeQuest) {
		if (activeQuest == null) {
			return Text.literal("Snik's Contract Ledger\n\nNo active contract.\n\nVisit Snik Waxgrundle to choose a new job.");
		}
		return Text.literal("Active Contract\n\n"
			+ activeQuest.definition().title()
			+ "\n\n"
			+ activeQuest.definition().description()
			+ "\n\nReward: "
			+ activeQuest.rewardCoins()
			+ " coins");
	}

	private static Text pageTwo(QuestOffer activeQuest) {
		return Text.literal("Progress\n\nCompleted: "
			+ activeQuest.progress()
			+ " / "
			+ activeQuest.targetCount()
			+ "\n\nTarget: "
			+ targetLabel(activeQuest)
			+ "\n\nStatus: "
			+ (activeQuest.isComplete() ? "Ready to claim" : "In progress"));
	}

	private static String targetLabel(QuestOffer activeQuest) {
		return switch (activeQuest.definition().type()) {
			case KILL_ENTITY, KILL_SIEGE -> "Defeat " + activeQuest.targetCount();
			case COLLECT_ITEM -> "Deliver " + activeQuest.targetCount();
		};
	}

	private static ItemStack migrateLegacyJournal(ItemStack legacyStack) {
		ItemStack migrated = new ItemStack(ModItems.QUEST_JOURNAL);
		if (legacyStack.hasNbt()) {
			migrated.setNbt(legacyStack.getNbt().copy());
		}
		migrated.getOrCreateNbt().putBoolean(JOURNAL_FLAG, true);
		migrated.setCustomName(Text.literal("Quest Ledger"));
		return migrated;
	}
}
