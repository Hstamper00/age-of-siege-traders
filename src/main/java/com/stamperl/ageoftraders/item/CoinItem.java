package com.stamperl.ageoftraders.item;

import com.stamperl.ageoftraders.bank.TraderBankState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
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
		if (world.isClient()) {
			return TypedActionResult.success(stack);
		}
		if (!(user instanceof ServerPlayerEntity serverPlayer)) {
			return TypedActionResult.fail(stack);
		}

		TraderBankState bank = TraderBankState.get(serverPlayer.getServer());
		bank.depositCoins(tier, 1);
		stack.decrement(1);
		user.incrementStat(Stats.USED.getOrCreateStat(this));
		user.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.6F, 1.15F);
		user.sendMessage(
			Text.literal("Deposited 1 " + tier.getDisplayName() + ". Shared bank: " + bank.getBalance() + " coins.")
				.formatted(Formatting.GOLD),
			true
		);
		return TypedActionResult.success(stack);
	}
}
