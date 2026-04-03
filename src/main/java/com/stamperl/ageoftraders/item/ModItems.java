package com.stamperl.ageoftraders.item;

import com.stamperl.ageoftraders.TheAgeOfTradersMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModItems {
	public static final Item COPPER_COIN = registerCoin(CoinTier.COPPER);
	public static final Item IRON_COIN = registerCoin(CoinTier.IRON);
	public static final Item GOLD_COIN = registerCoin(CoinTier.GOLD);
	public static final Item DIAMOND_COIN = registerCoin(CoinTier.DIAMOND);
	public static final Item NETHERITE_COIN = registerCoin(CoinTier.NETHERITE);

	private ModItems() {
	}

	public static void register() {
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
			entries.add(COPPER_COIN);
			entries.add(IRON_COIN);
			entries.add(GOLD_COIN);
			entries.add(DIAMOND_COIN);
			entries.add(NETHERITE_COIN);
		});
	}

	private static Item registerCoin(CoinTier tier) {
		return Registry.register(
			Registries.ITEM,
			new Identifier(TheAgeOfTradersMod.MOD_ID, tier.getPath()),
			new CoinItem(new Item.Settings(), tier)
		);
	}
}
