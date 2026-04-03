package com.stamperl.ageoftraders.quest;

import com.stamperl.ageoftraders.bank.TraderBankState;
import com.stamperl.ageoftraders.economy.TraderAgeSnapshot;
import com.stamperl.ageoftraders.item.ModItems;
import com.stamperl.ageoftraders.progression.GuildProgressState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class QuestManager {
	private static final int BASE_OFFER_COUNT = 3;
	private static final int MAX_OFFER_COUNT = 5;

	private QuestManager() {
	}

	public static PlayerQuestData getOrCreateData(ServerPlayerEntity player) {
		return QuestState.get(player.getServer()).getOrCreate(player.getUuid());
	}

	public static void ensureOffers(ServerPlayerEntity player, TraderAgeSnapshot age) {
		QuestState state = QuestState.get(player.getServer());
		PlayerQuestData data = state.getOrCreate(player.getUuid());
		int desiredOffers = desiredOfferCount(player);
		while (data.offers().size() < desiredOffers) {
			data.offers().add(generateOffer(age, data, null));
			state.markDirty();
		}
		if (data.offers().stream().noneMatch(offer -> offer.definition().type() == QuestType.COLLECT_ITEM)) {
			for (int i = 0; i < data.offers().size(); i++) {
				if (data.offers().get(i).definition().type() != QuestType.COLLECT_ITEM) {
					data.offers().set(i, generateOffer(age, data, QuestType.COLLECT_ITEM));
					state.markDirty();
					break;
				}
			}
		}
		while (data.offers().size() > desiredOffers) {
			data.offers().remove(data.offers().size() - 1);
			state.markDirty();
		}
	}

	public static boolean acceptOffer(ServerPlayerEntity player, int index, TraderAgeSnapshot age) {
		QuestState state = QuestState.get(player.getServer());
		PlayerQuestData data = state.getOrCreate(player.getUuid());
		ensureOffers(player, age);
		if (index < 0 || index >= data.offers().size()) {
			return false;
		}
		if (data.activeQuest() != null) {
			player.sendMessage(Text.literal("Finish your current quest before taking another.").formatted(Formatting.YELLOW), true);
			return false;
		}
		QuestOffer accepted = data.offers().remove(index);
		data.setActiveQuest(accepted);
		if (data.offers().size() < desiredOfferCount(player)) {
			data.offers().add(generateOffer(age, data, null));
			if (data.offers().stream().noneMatch(offer -> offer.definition().type() == QuestType.COLLECT_ITEM)) {
				data.offers().set(data.offers().size() - 1, generateOffer(age, data, QuestType.COLLECT_ITEM));
			}
		}
		state.markDirty();
		QuestJournalManager.sync(player, accepted);
		return true;
	}

	public static boolean claimActiveQuest(ServerPlayerEntity player, TraderAgeSnapshot age) {
		QuestState state = QuestState.get(player.getServer());
		PlayerQuestData data = state.getOrCreate(player.getUuid());
		QuestOffer active = data.activeQuest();
		if (active == null) {
			player.sendMessage(Text.literal("You have no active quest.").formatted(Formatting.YELLOW), true);
			return false;
		}
		updateCollectionProgress(player, active);
		if (!active.isComplete()) {
			player.sendMessage(Text.literal("That quest is not complete yet.").formatted(Formatting.RED), true);
			return false;
		}
		if (active.definition().type() == QuestType.COLLECT_ITEM && !consumeRequiredItems(player.getInventory(), active)) {
			player.sendMessage(Text.literal("You no longer carry the required goods.").formatted(Formatting.RED), true);
			return false;
		}
		for (ItemStack rewardStack : ModItems.createCoinRewardStacks(active.rewardCoins())) {
			if (!player.getInventory().insertStack(rewardStack.copy())) {
				player.dropItem(rewardStack, false);
			}
		}
		GuildProgressState.get(player.getServer()).addQuestReputation(3 + age.level());
		player.sendMessage(Text.literal("Quest completed. Received " + active.rewardCoins() + " coins.")
			.formatted(Formatting.GOLD), true);
		data.setActiveQuest(null);
		ensureOffers(player, age);
		state.markDirty();
		QuestJournalManager.sync(player, null);
		return true;
	}

	public static boolean cancelActiveQuest(ServerPlayerEntity player, TraderAgeSnapshot age) {
		QuestState state = QuestState.get(player.getServer());
		PlayerQuestData data = state.getOrCreate(player.getUuid());
		QuestOffer active = data.activeQuest();
		if (active == null) {
			player.sendMessage(Text.literal("You have no active quest to cancel.").formatted(Formatting.YELLOW), true);
			return false;
		}
		active.setProgress(0);
		data.setActiveQuest(null);
		int desiredOffers = desiredOfferCount(player);
		if (data.offers().size() >= desiredOffers && !data.offers().isEmpty()) {
			data.offers().remove(data.offers().size() - 1);
		}
		data.offers().add(0, active);
		ensureOffers(player, age);
		state.markDirty();
		QuestJournalManager.sync(player, null);
		player.sendMessage(Text.literal("Contract canceled. You may choose a new one.").formatted(Formatting.YELLOW), true);
		return true;
	}

	public static int getOfferCount(ServerPlayerEntity player) {
		return desiredOfferCount(player);
	}

	private static int desiredOfferCount(ServerPlayerEntity player) {
		long bankBalance = TraderBankState.get(player.getServer()).getBalance();
		int extraSlots = GuildProgressState.get(player.getServer()).getExtraQuestSlots(bankBalance);
		return Math.min(MAX_OFFER_COUNT, BASE_OFFER_COUNT + extraSlots);
	}

	public static void recordKill(ServerPlayerEntity player, Entity killedEntity) {
		QuestState state = QuestState.get(player.getServer());
		PlayerQuestData data = state.getOrCreate(player.getUuid());
		QuestOffer active = data.activeQuest();
		if (active == null) {
			return;
		}
		if (active.definition().type() == QuestType.KILL_ENTITY) {
			Identifier entityId = Registries.ENTITY_TYPE.getId(killedEntity.getType());
			if (entityId != null && entityId.toString().equals(active.definition().targetId())) {
				active.incrementProgress(1);
				state.markDirty();
				QuestJournalManager.sync(player, active);
			}
			return;
		}
		if (active.definition().type() == QuestType.KILL_SIEGE && matchesSiegeQuest(active.definition().targetId(), killedEntity)) {
			active.incrementProgress(1);
			state.markDirty();
			QuestJournalManager.sync(player, active);
		}
	}

	public static void refreshProgress(ServerPlayerEntity player) {
		QuestState state = QuestState.get(player.getServer());
		PlayerQuestData data = state.getOrCreate(player.getUuid());
		QuestOffer active = data.activeQuest();
		if (active == null || active.definition().type() != QuestType.COLLECT_ITEM) {
			return;
		}
		updateCollectionProgress(player, active);
		state.markDirty();
		QuestJournalManager.sync(player, active);
	}

	private static QuestOffer generateOffer(TraderAgeSnapshot age, PlayerQuestData data, QuestType requiredType) {
		List<QuestDefinition> eligible = new ArrayList<>();
		for (QuestDefinition definition : QuestRegistry.all()) {
			if (definition.minAge() <= age.level() && (requiredType == null || definition.type() == requiredType)) {
				eligible.add(definition);
			}
		}
		if (eligible.isEmpty() && requiredType != null) {
			return generateOffer(age, data, null);
		}
		eligible.sort(Comparator.comparing(QuestDefinition::id));
		int seed = data.nextRerollCounter();
		QuestDefinition definition = eligible.get(Math.floorMod(seed, eligible.size()));
		int countScale = Math.max(1, age.level());
		int targetCount = switch (definition.type()) {
			case COLLECT_ITEM -> definition.baseCount() + (countScale * 4);
			case KILL_SIEGE -> definition.baseCount() + age.level();
			case KILL_ENTITY -> definition.baseCount() + Math.max(0, age.level() - definition.minAge());
		};
		int reward = definition.rewardCoins() + age.level() * 2 + Math.max(0, age.completedSieges() / 2);
		return new QuestOffer(definition, targetCount, reward);
	}

	private static void updateCollectionProgress(ServerPlayerEntity player, QuestOffer offer) {
		Item item = Registries.ITEM.get(new Identifier(offer.definition().targetId()));
		if (item == null) {
			return;
		}
		int count = 0;
		for (int i = 0; i < player.getInventory().size(); i++) {
			ItemStack stack = player.getInventory().getStack(i);
			if (stack.isOf(item)) {
				count += stack.getCount();
			}
		}
		offer.setProgress(Math.min(count, offer.targetCount()));
	}

	private static boolean consumeRequiredItems(PlayerInventory inventory, QuestOffer offer) {
		Item item = Registries.ITEM.get(new Identifier(offer.definition().targetId()));
		if (item == null) {
			return false;
		}
		int remaining = offer.targetCount();
		for (int i = 0; i < inventory.size() && remaining > 0; i++) {
			ItemStack stack = inventory.getStack(i);
			if (!stack.isOf(item)) {
				continue;
			}
			int taken = Math.min(remaining, stack.getCount());
			stack.decrement(taken);
			remaining -= taken;
		}
		return remaining <= 0;
	}

	private static boolean matchesSiegeQuest(String targetId, Entity entity) {
		Identifier entityId = Registries.ENTITY_TYPE.getId(entity.getType());
		String id = entityId == null ? "" : entityId.toString();
		if ("ages_of_siege:siege_ram".equals(targetId)) {
			return "ages_of_siege:siege_ram".equals(id);
		}
		if ("ages_of_siege:elite".equals(targetId)) {
			return entity instanceof HostileEntity hostile && (
				"minecraft:pillager".equals(id)
					|| "minecraft:vindicator".equals(id)
					|| "minecraft:ravager".equals(id)
					|| hostile.getCommandTags().contains("ages_of_siege_ranged")
					|| hostile.getCommandTags().contains("ages_of_siege_ram_escort")
			);
		}
		if ("ages_of_siege:siege_raider".equals(targetId)) {
			return "minecraft:pillager".equals(id)
				|| "minecraft:vindicator".equals(id)
				|| "minecraft:ravager".equals(id)
				|| "ages_of_siege:siege_ram".equals(id);
		}
		return false;
	}
}
