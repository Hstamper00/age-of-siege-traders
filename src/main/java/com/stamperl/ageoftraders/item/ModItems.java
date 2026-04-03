package com.stamperl.ageoftraders.item;

import com.stamperl.ageoftraders.TheAgeOfTradersMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public final class ModItems {
	public static final Item COPPER_COIN = registerCoin(CoinTier.COPPER);
	public static final Item IRON_COIN = registerCoin(CoinTier.IRON);
	public static final Item GOLD_COIN = registerCoin(CoinTier.GOLD);
	public static final Item DIAMOND_COIN = registerCoin(CoinTier.DIAMOND);
	public static final Item NETHERITE_COIN = registerCoin(CoinTier.NETHERITE);
	public static final Item QUEST_JOURNAL = Registry.register(
		Registries.ITEM,
		new Identifier(TheAgeOfTradersMod.MOD_ID, "quest_journal"),
		new QuestJournalItem(new Item.Settings().maxCount(1))
	);

	private ModItems() {
	}

	public static void register() {
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
			entries.add(COPPER_COIN);
			entries.add(IRON_COIN);
			entries.add(GOLD_COIN);
			entries.add(DIAMOND_COIN);
			entries.add(NETHERITE_COIN);
			entries.add(QUEST_JOURNAL);
		});
	}

	private static Item registerCoin(CoinTier tier) {
		return Registry.register(
			Registries.ITEM,
			new Identifier(TheAgeOfTradersMod.MOD_ID, tier.getPath()),
			new CoinItem(new Item.Settings(), tier)
		);
	}

	public static List<ItemStack> createCoinRewardStacks(int totalCoins) {
		List<ItemStack> stacks = new ArrayList<>();
		if (totalCoins <= 0) {
			return stacks;
		}
		int remaining = totalCoins;
		CoinTier[] tiers = CoinTier.values();
		for (int i = tiers.length - 1; i >= 0; i--) {
			CoinTier tier = tiers[i];
			int count = remaining / tier.getValue();
			if (count <= 0) {
				continue;
			}
			stacks.add(new ItemStack(itemForTier(tier), count));
			remaining -= count * tier.getValue();
		}
		return stacks;
	}

	public static boolean isCoin(ItemStack stack) {
		return tierForStack(stack) != null;
	}

	public static CoinTier tierForStack(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return null;
		}
		return tierForItem(stack.getItem());
	}

	public static CoinTier tierForItem(Item item) {
		if (item == COPPER_COIN) {
			return CoinTier.COPPER;
		}
		if (item == IRON_COIN) {
			return CoinTier.IRON;
		}
		if (item == GOLD_COIN) {
			return CoinTier.GOLD;
		}
		if (item == DIAMOND_COIN) {
			return CoinTier.DIAMOND;
		}
		if (item == NETHERITE_COIN) {
			return CoinTier.NETHERITE;
		}
		return null;
	}

	public static Item itemForTier(CoinTier tier) {
		return switch (tier) {
			case COPPER -> COPPER_COIN;
			case IRON -> IRON_COIN;
			case GOLD -> GOLD_COIN;
			case DIAMOND -> DIAMOND_COIN;
			case NETHERITE -> NETHERITE_COIN;
		};
	}
}
