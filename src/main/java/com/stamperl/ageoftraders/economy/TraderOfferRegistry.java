package com.stamperl.ageoftraders.economy;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.List;

public final class TraderOfferRegistry {
	private static final List<TraderOffer> OFFERS = List.of(
		new TraderOffer(TraderCategory.WEAPONS, 0, 0, 6, () -> modStack("magistuarmory:wood_shortsword", Items.WOODEN_SWORD)),
		new TraderOffer(TraderCategory.WEAPONS, 0, 0, 8, () -> modStack("magistuarmory:stone_katzbalger", Items.STONE_SWORD)),
		new TraderOffer(TraderCategory.WEAPONS, 0, 0, 9, () -> modStack("magistuarmory:wood_pike", Items.WOODEN_SWORD)),
		new TraderOffer(TraderCategory.WEAPONS, 0, 1, 12, () -> modStack("magistuarmory:messer_sword", Items.STONE_SWORD)),
		new TraderOffer(TraderCategory.WEAPONS, 0, 1, 14, () -> modStack("magistuarmory:wood_heatershield", Items.SHIELD)),
		new TraderOffer(TraderCategory.WEAPONS, 1, 1, 18, () -> modStack("magistuarmory:iron_katzbalger", Items.IRON_SWORD)),
		new TraderOffer(TraderCategory.WEAPONS, 1, 2, 22, () -> modStack("magistuarmory:iron_estoc", Items.IRON_SWORD)),
		new TraderOffer(TraderCategory.WEAPONS, 1, 2, 24, () -> modStack("magistuarmory:iron_heatershield", Items.SHIELD)),
		new TraderOffer(TraderCategory.WEAPONS, 2, 2, 28, () -> modStack("magistuarmory:iron_morningstar", Items.IRON_AXE)),
		new TraderOffer(TraderCategory.WEAPONS, 2, 3, 36, () -> modStack("magistuarmory:diamond_bastardsword", Items.DIAMOND_SWORD)),
		new TraderOffer(TraderCategory.WEAPONS, 2, 3, 40, () -> modStack("magistuarmory:diamond_heatershield", Items.SHIELD)),
		new TraderOffer(TraderCategory.WEAPONS, 3, 3, 48, () -> modStack("magistuarmory:diamond_zweihander", Items.DIAMOND_SWORD)),
		new TraderOffer(TraderCategory.WEAPONS, 3, 4, 62, () -> modStack("magistuarmory:netherite_claymore", Items.NETHERITE_SWORD)),
		new TraderOffer(TraderCategory.WEAPONS, 3, 4, 68, () -> modStack("magistuarmory:netherite_kiteshield", Items.SHIELD)),

		new TraderOffer(TraderCategory.ARMOR, 0, 0, 7, () -> modStack("magistuarmory:gambeson_chestplate", Items.LEATHER_CHESTPLATE)),
		new TraderOffer(TraderCategory.ARMOR, 0, 0, 6, () -> modStack("magistuarmory:gambeson_boots", Items.LEATHER_BOOTS)),
		new TraderOffer(TraderCategory.ARMOR, 0, 1, 9, () -> modStack("magistuarmory:kettlehat", Items.LEATHER_HELMET)),
		new TraderOffer(TraderCategory.ARMOR, 1, 1, 18, () -> modStack("magistuarmory:chainmail_chestplate", Items.CHAINMAIL_CHESTPLATE)),
		new TraderOffer(TraderCategory.ARMOR, 1, 1, 14, () -> modStack("magistuarmory:chainmail_helmet", Items.CHAINMAIL_HELMET)),
		new TraderOffer(TraderCategory.ARMOR, 1, 2, 24, () -> modStack("magistuarmory:knight_chestplate", Items.IRON_CHESTPLATE)),
		new TraderOffer(TraderCategory.ARMOR, 1, 2, 18, () -> modStack("magistuarmory:knight_leggings", Items.IRON_LEGGINGS)),
		new TraderOffer(TraderCategory.ARMOR, 2, 2, 20, () -> modStack("magistuarmory:armet", Items.IRON_HELMET)),
		new TraderOffer(TraderCategory.ARMOR, 2, 3, 34, () -> modStack("magistuarmory:crusader_chestplate", Items.DIAMOND_CHESTPLATE)),
		new TraderOffer(TraderCategory.ARMOR, 2, 3, 24, () -> modStack("magistuarmory:crusader_boots", Items.DIAMOND_BOOTS)),
		new TraderOffer(TraderCategory.ARMOR, 2, 3, 32, () -> modStack("magistuarmory:bascinet", Items.DIAMOND_HELMET)),
		new TraderOffer(TraderCategory.ARMOR, 3, 4, 48, () -> modStack("magistuarmory:maximilian_chestplate", Items.NETHERITE_CHESTPLATE)),
		new TraderOffer(TraderCategory.ARMOR, 3, 4, 40, () -> modStack("magistuarmory:maximilian_leggings", Items.NETHERITE_LEGGINGS)),
		new TraderOffer(TraderCategory.ARMOR, 3, 4, 36, () -> modStack("magistuarmory:maximilian_helmet", Items.NETHERITE_HELMET)),

		new TraderOffer(TraderCategory.SUPPLIES, 0, 0, 3, () -> stackOf(Items.BREAD, 8)),
		new TraderOffer(TraderCategory.SUPPLIES, 0, 0, 6, () -> stackOf(Items.COOKED_BEEF, 8)),
		new TraderOffer(TraderCategory.SUPPLIES, 0, 0, 4, () -> stackOf(Items.BAKED_POTATO, 8)),
		new TraderOffer(TraderCategory.SUPPLIES, 1, 1, 9, () -> stackOf(Items.GOLDEN_CARROT, 8)),
		new TraderOffer(TraderCategory.SUPPLIES, 1, 1, 7, () -> stackOf(Items.COOKED_MUTTON, 8)),
		new TraderOffer(TraderCategory.SUPPLIES, 1, 2, 12, () -> new ItemStack(Items.POTION)),
		new TraderOffer(TraderCategory.SUPPLIES, 1, 2, 10, () -> stackOf(Items.ARROW, 32)),
		new TraderOffer(TraderCategory.SUPPLIES, 2, 3, 18, () -> new ItemStack(Items.SPLASH_POTION)),
		new TraderOffer(TraderCategory.SUPPLIES, 2, 3, 16, () -> stackOf(Items.COOKED_CHICKEN, 16)),
		new TraderOffer(TraderCategory.SUPPLIES, 3, 4, 35, () -> new ItemStack(Items.GOLDEN_APPLE)),
		new TraderOffer(TraderCategory.SUPPLIES, 3, 4, 24, () -> stackOf(Items.COOKED_PORKCHOP, 16)),

		new TraderOffer(TraderCategory.ENCHANTMENTS, 0, 1, 18, () -> enchantedBook(Enchantments.UNBREAKING, 1)),
		new TraderOffer(TraderCategory.ENCHANTMENTS, 0, 1, 16, () -> enchantedBook(Enchantments.PROTECTION, 1)),
		new TraderOffer(TraderCategory.ENCHANTMENTS, 1, 2, 22, () -> enchantedBook(Enchantments.SHARPNESS, 2)),
		new TraderOffer(TraderCategory.ENCHANTMENTS, 1, 2, 24, () -> enchantedBook(Enchantments.PROTECTION, 2)),
		new TraderOffer(TraderCategory.ENCHANTMENTS, 1, 2, 20, () -> enchantedBook(Enchantments.POWER, 2)),
		new TraderOffer(TraderCategory.ENCHANTMENTS, 2, 3, 38, () -> enchantedBook(Enchantments.POWER, 3)),
		new TraderOffer(TraderCategory.ENCHANTMENTS, 2, 3, 42, () -> enchantedBook(Enchantments.EFFICIENCY, 4)),
		new TraderOffer(TraderCategory.ENCHANTMENTS, 2, 3, 36, () -> enchantedBook(Enchantments.FEATHER_FALLING, 3)),
		new TraderOffer(TraderCategory.ENCHANTMENTS, 3, 4, 65, () -> enchantedBook(Enchantments.MENDING, 1)),
		new TraderOffer(TraderCategory.ENCHANTMENTS, 3, 4, 54, () -> enchantedBook(Enchantments.SHARPNESS, 4)),

		new TraderOffer(TraderCategory.FORTIFICATIONS, 0, 0, 4, () -> stackOf(Items.COBBLESTONE, 32)),
		new TraderOffer(TraderCategory.FORTIFICATIONS, 0, 0, 5, () -> stackOf(Items.OAK_PLANKS, 32)),
		new TraderOffer(TraderCategory.FORTIFICATIONS, 0, 0, 5, () -> stackOf(Items.OAK_LOG, 24)),
		new TraderOffer(TraderCategory.FORTIFICATIONS, 1, 1, 9, () -> stackOf(Items.STONE_BRICKS, 32)),
		new TraderOffer(TraderCategory.FORTIFICATIONS, 1, 1, 7, () -> stackOf(Items.SPRUCE_PLANKS, 32)),
		new TraderOffer(TraderCategory.FORTIFICATIONS, 1, 2, 12, () -> stackOf(Items.IRON_BARS, 24)),
		new TraderOffer(TraderCategory.FORTIFICATIONS, 1, 2, 11, () -> stackOf(Items.CHAIN, 16)),
		new TraderOffer(TraderCategory.FORTIFICATIONS, 2, 3, 18, () -> stackOf(Items.DEEPSLATE_BRICKS, 32)),
		new TraderOffer(TraderCategory.FORTIFICATIONS, 2, 3, 20, () -> stackOf(Items.COBBLED_DEEPSLATE_WALL, 24)),
		new TraderOffer(TraderCategory.FORTIFICATIONS, 3, 4, 28, () -> stackOf(Items.OBSIDIAN, 12))
	);
	private static final List<TraderOffer> CARAVAN_OFFERS = List.of(
		new TraderOffer(TraderCategory.CARAVAN, 3, 4, 82, () -> modStack("magistuarmory:netherite_zweihander", Items.NETHERITE_SWORD)),
		new TraderOffer(TraderCategory.CARAVAN, 3, 4, 88, () -> modStack("magistuarmory:netherite_flamebladedsword", Items.NETHERITE_SWORD)),
		new TraderOffer(TraderCategory.CARAVAN, 3, 4, 74, () -> modStack("magistuarmory:netherite_pavese", Items.SHIELD)),
		new TraderOffer(TraderCategory.CARAVAN, 3, 4, 72, () -> modStack("magistuarmory:grand_bascinet", Items.NETHERITE_HELMET)),
		new TraderOffer(TraderCategory.CARAVAN, 3, 4, 96, () -> modStack("magistuarmory:kastenbrust_chestplate", Items.NETHERITE_CHESTPLATE)),
		new TraderOffer(TraderCategory.CARAVAN, 3, 4, 84, () -> modStack("magistuarmory:kastenbrust_leggings", Items.NETHERITE_LEGGINGS)),
		new TraderOffer(TraderCategory.CARAVAN, 3, 4, 78, () -> enchantedBook(Enchantments.PROTECTION, 4)),
		new TraderOffer(TraderCategory.CARAVAN, 3, 4, 90, () -> new ItemStack(Items.ENCHANTED_GOLDEN_APPLE))
	);

	private TraderOfferRegistry() {
	}

	public static List<TraderOffer> offersFor(TraderCategory category, TraderAgeSnapshot age, long balance) {
		int unlockedTier = TreasuryMilestones.unlockedTier(age, balance);
		return availableOffers(category, age, balance).stream()
			.filter(offer -> offer.category() == category
				&& offer.minAge() <= age.level()
				&& offer.treasuryTier() <= unlockedTier)
			.toList();
	}

	public static List<TraderOffer> previewOffersFor(TraderCategory category, TraderAgeSnapshot age, long balance) {
		if (category == null) {
			return List.of();
		}
		int unlockedTier = TreasuryMilestones.unlockedTier(age, balance);
		int previewTier = Math.min(unlockedTier + 1, age.level() + 1);
		return availableOffers(category, age, balance).stream()
			.filter(offer -> offer.category() == category
				&& offer.minAge() <= age.level()
				&& offer.treasuryTier() <= previewTier)
			.toList();
	}

	public static long nextUnlockFor(TraderCategory category, TraderAgeSnapshot age, long balance) {
		if (category == null) {
			return -1L;
		}
		int unlockedTier = TreasuryMilestones.unlockedTier(age, balance);
		return availableOffers(category, age, balance).stream()
			.filter(offer -> offer.category() == category && offer.minAge() <= age.level() && offer.treasuryTier() > unlockedTier)
			.mapToLong(offer -> TreasuryMilestones.thresholdForTier(offer.treasuryTier()))
			.min()
			.orElse(-1L);
	}

	public static List<TraderOffer> allOffers() {
		return OFFERS;
	}

	private static List<TraderOffer> availableOffers(TraderCategory category, TraderAgeSnapshot age, long balance) {
		if (category == TraderCategory.CARAVAN) {
			if (balance >= 300 && age.level() >= 3) {
				return CARAVAN_OFFERS;
			}
			return List.of();
		}
		return OFFERS;
	}

	private static ItemStack stackOf(Item item, int count) {
		return new ItemStack(item, count);
	}

	private static ItemStack modStack(String id, Item fallback) {
		Item item = Registries.ITEM.get(new Identifier(id));
		if (item == Items.AIR) {
			item = fallback;
		}
		return new ItemStack(item);
	}

	private static ItemStack enchantedBook(Enchantment enchantment, int level) {
		ItemStack stack = new ItemStack(Items.ENCHANTED_BOOK);
		EnchantedBookItem.addEnchantment(stack, new EnchantmentLevelEntry(enchantment, level));
		return stack;
	}
}
