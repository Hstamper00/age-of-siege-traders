package com.stamperl.ageoftraders.block;

import com.stamperl.ageoftraders.bank.TraderBankState;
import com.stamperl.ageoftraders.progression.GuildProgressState;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WaystoneBlock extends Block {
	public WaystoneBlock(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		if (world.isClient()) {
			return ActionResult.SUCCESS;
		}
		if (player instanceof ServerPlayerEntity serverPlayer) {
			long bankBalance = TraderBankState.get(serverPlayer.getServer()).getBalance();
			GuildProgressState progress = GuildProgressState.get(serverPlayer.getServer());
			serverPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200, 0, true, false, true));
			serverPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 2400, 0, true, false, true));
			if (bankBalance >= 75 && progress.getReputation() >= 10) {
				serverPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 2400, 0, true, false, true));
			}
			if (bankBalance >= 150 && progress.getReputation() >= 25) {
				serverPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 2400, 0, true, false, true));
			}
			if (progress.isRareCaravanUnlocked(bankBalance)) {
				serverPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 2400, 0, true, false, true));
				serverPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 0, true, false, true));
			}
			serverPlayer.sendMessage(
				Text.literal(progress.isRareCaravanUnlocked(bankBalance)
					? "The waystone surges with guild power. Rally boons granted."
					: "Waystone marked. The guild's rally boons strengthen with your camp.")
					.formatted(Formatting.AQUA),
				false
			);
		}
		return ActionResult.CONSUME;
	}
}
