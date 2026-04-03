package com.stamperl.ageoftraders.economy;

import net.minecraft.item.ItemStack;

import java.util.function.Supplier;

public record TraderOffer(TraderCategory category, int minAge, int treasuryTier, int price, Supplier<ItemStack> stackFactory) {
	public ItemStack createStack() {
		return stackFactory.get().copy();
	}
}
