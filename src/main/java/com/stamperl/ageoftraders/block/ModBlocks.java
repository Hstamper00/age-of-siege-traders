package com.stamperl.ageoftraders.block;

import com.stamperl.ageoftraders.TheAgeOfTradersMod;
import com.stamperl.ageoftraders.economy.TraderCategory;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class ModBlocks {
	public static final Block BANK = registerBank("bank");
	public static final Block WAYSTONE = registerWaystone("waystone");
	public static final Block WEAPON_TRADER = register("weapon_trader", TraderCategory.WEAPONS);
	public static final Block ARMOR_TRADER = register("armor_trader", TraderCategory.ARMOR);
	public static final Block SUPPLIES_TRADER = register("supplies_trader", TraderCategory.SUPPLIES);
	public static final Block ENCHANTMENT_TRADER = register("enchantment_trader", TraderCategory.ENCHANTMENTS);
	public static final Block FORTIFICATION_TRADER = register("fortification_trader", TraderCategory.FORTIFICATIONS);

	private ModBlocks() {
	}

	public static void register() {
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
			entries.add(BANK);
			entries.add(WAYSTONE);
			entries.add(WEAPON_TRADER);
			entries.add(ARMOR_TRADER);
			entries.add(SUPPLIES_TRADER);
			entries.add(ENCHANTMENT_TRADER);
			entries.add(FORTIFICATION_TRADER);
		});
	}

	private static Block register(String path, TraderCategory category) {
		Block block = Registry.register(
			Registries.BLOCK,
			new Identifier(TheAgeOfTradersMod.MOD_ID, path),
			new TraderBlock(
				AbstractBlock.Settings.create()
					.mapColor(MapColor.OAK_TAN)
					.strength(2.5F)
					.sounds(BlockSoundGroup.WOOD),
				category
			)
		);
		Registry.register(Registries.ITEM, new Identifier(TheAgeOfTradersMod.MOD_ID, path), new BlockItem(block, new Item.Settings()));
		return block;
	}

	private static Block registerBank(String path) {
		Block block = Registry.register(
			Registries.BLOCK,
			new Identifier(TheAgeOfTradersMod.MOD_ID, path),
			new BankBlock(
				AbstractBlock.Settings.create()
					.mapColor(MapColor.SPRUCE_BROWN)
					.nonOpaque()
					.strength(2.5F)
					.sounds(BlockSoundGroup.WOOD)
			)
		);
		Registry.register(Registries.ITEM, new Identifier(TheAgeOfTradersMod.MOD_ID, path), new BlockItem(block, new Item.Settings()));
		return block;
	}

	private static Block registerWaystone(String path) {
		Block block = Registry.register(
			Registries.BLOCK,
			new Identifier(TheAgeOfTradersMod.MOD_ID, path),
			new WaystoneBlock(
				AbstractBlock.Settings.create()
					.mapColor(MapColor.STONE_GRAY)
					.strength(3.0F)
					.sounds(BlockSoundGroup.STONE)
			)
		);
		Registry.register(Registries.ITEM, new Identifier(TheAgeOfTradersMod.MOD_ID, path), new BlockItem(block, new Item.Settings()));
		return block;
	}
}
