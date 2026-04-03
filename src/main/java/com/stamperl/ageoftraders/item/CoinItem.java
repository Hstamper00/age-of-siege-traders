package com.stamperl.ageoftraders.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class CoinItem extends Item {
	private final CoinTier tier;

	public CoinItem(Settings settings, CoinTier tier) {
		super(settings);
		this.tier = tier;
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient() && user instanceof ServerPlayerEntity serverPlayer) {
			serverPlayer.sendMessage(Text.literal("Deposit coins through the guild bank."), true);
		}
		return TypedActionResult.pass(stack);
	}
}
