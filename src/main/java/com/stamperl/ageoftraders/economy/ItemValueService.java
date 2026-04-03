package com.stamperl.ageoftraders.economy;

import com.stamperl.ageoftraders.TheAgeOfTradersMod;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.PotionItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.Locale;

public final class ItemValueService {
	private ItemValueService() {
	}

	public static int getSellValue(ItemStack stack, TraderAgeSnapshot age) {
		if (stack.isEmpty()) {
			return 0;
		}

		Identifier id = Registries.ITEM.getId(stack.getItem());
		if (id != null && TheAgeOfTradersMod.MOD_ID.equals(id.getNamespace())) {
			return 0;
		}

		String path = id == null ? "" : id.getPath().toLowerCase(Locale.ROOT);
		double unitValue = materialWeight(path);
		unitValue += combatWeight(stack.getItem());
		unitValue += utilityWeight(stack, path);
		unitValue += enchantmentWeight(stack);
		unitValue *= durabilityFactor(stack);
		unitValue *= ageFactor(age.level());

		int total = (int) Math.floor(unitValue * stack.getCount() / sellDivisor(stack));
		total = Math.max(0, total);
		return Math.min(total, resaleCap(stack));
	}

	private static double combatWeight(Item item) {
		double value = 0.0D;
		if (item instanceof SwordItem) {
			value += 6.0D;
		}
		if (item instanceof ToolItem) {
			value += 3.0D;
		}
		if (item instanceof MiningToolItem miningTool) {
			value += miningTool.getMaterial().getMiningLevel() * 2.0D;
		}
		if (item instanceof ArmorItem armor) {
			value += armor.getProtection() * 3.0D;
			value += armor.getToughness() * 4.0D;
		}
		if (item instanceof BowItem) {
			value += 4.0D;
		}
		if (item instanceof CrossbowItem) {
			value += 5.0D;
		}
		if (item instanceof ShieldItem) {
			value += 4.0D;
		}
		return value;
	}

	private static double utilityWeight(ItemStack stack, String path) {
		double value = 0.0D;
		FoodComponent food = stack.getItem().getFoodComponent();
		if (food != null) {
			value += 0.35D;
			value += food.getHunger() * 0.12D;
			value += food.getSaturationModifier() * 0.45D;
		}
		if (stack.getItem() instanceof PotionItem) {
			value += 6.0D;
		}
		if (stack.getItem() instanceof BlockItem) {
			if (path.contains("brick")) {
				value += 3.0D;
			}
			if (path.contains("obsidian")) {
				value += 10.0D;
			}
			if (path.contains("bars")) {
				value += 4.0D;
			}
			if (path.contains("plank")) {
				value += 1.0D;
			}
		}
		return value;
	}

	private static double sellDivisor(ItemStack stack) {
		if (stack.getItem().getFoodComponent() != null) {
			return 4.5D;
		}
		return 3.25D;
	}

	private static int resaleCap(ItemStack stack) {
		int cheapestCap = Integer.MAX_VALUE;
		for (TraderOffer offer : TraderOfferRegistry.allOffers()) {
			ItemStack offeredStack = offer.createStack();
			if (!ItemStack.canCombine(single(stack), single(offeredStack))) {
				continue;
			}
			double unitBuyPrice = offer.price() / (double) Math.max(1, offeredStack.getCount());
			int cap = (int) Math.floor(unitBuyPrice * stack.getCount()) - 1;
			cheapestCap = Math.min(cheapestCap, Math.max(0, cap));
		}
		return cheapestCap == Integer.MAX_VALUE ? Integer.MAX_VALUE : cheapestCap;
	}

	private static ItemStack single(ItemStack stack) {
		ItemStack copy = stack.copy();
		copy.setCount(1);
		return copy;
	}

	private static double enchantmentWeight(ItemStack stack) {
		return EnchantmentHelper.get(stack).values().stream()
			.mapToDouble(level -> level * 4.0D)
			.sum();
	}

	private static double durabilityFactor(ItemStack stack) {
		if (!stack.isDamageable()) {
			return 1.0D;
		}
		double remaining = stack.getMaxDamage() - stack.getDamage();
		double ratio = remaining / (double) stack.getMaxDamage();
		return 0.2D + 0.8D * Math.max(0.0D, ratio);
	}

	private static double ageFactor(int ageLevel) {
		return switch (ageLevel) {
			case 0 -> 0.75D;
			case 1 -> 0.9D;
			case 2 -> 1.05D;
			default -> 1.2D;
		};
	}

	private static double materialWeight(String path) {
		double value = 0.0D;
		if (path.contains("netherite")) {
			value += 26.0D;
		}
		if (path.contains("diamond")) {
			value += 14.0D;
		}
		if (path.contains("gold")) {
			value += 9.0D;
		}
		if (path.contains("iron")) {
			value += 6.0D;
		}
		if (path.contains("chainmail")) {
			value += 5.0D;
		}
		if (path.contains("leather")) {
			value += 2.0D;
		}
		if (path.contains("stone")) {
			value += 1.6D;
		}
		if (path.contains("cobble")) {
			value += 1.2D;
		}
		if (path.contains("plank") || path.contains("oak") || path.contains("spruce") || path.contains("birch")) {
			value += 0.8D;
		}
		return value;
	}
}
