package com.stamperl.ageoftraders.block;

import com.stamperl.ageoftraders.bank.TraderBankState;
import com.stamperl.ageoftraders.economy.AgeOfSiegeAccess;
import com.stamperl.ageoftraders.economy.TraderAgeSnapshot;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BankBlock extends Block {
	public BankBlock(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		if (world.isClient()) {
			return ActionResult.SUCCESS;
		}
		if (player instanceof ServerPlayerEntity serverPlayer) {
			TraderBankState bank = TraderBankState.get(serverPlayer.getServer());
			TraderAgeSnapshot age = AgeOfSiegeAccess.getAgeSnapshot(serverPlayer.getServer());
			serverPlayer.sendMessage(
				Text.literal("Shared bank: " + bank.getBalance() + " coins. Current age: " + age.name() + " (" + age.level() + ").")
					.formatted(Formatting.GOLD),
				false
			);
		}
		return ActionResult.CONSUME;
	}
}
