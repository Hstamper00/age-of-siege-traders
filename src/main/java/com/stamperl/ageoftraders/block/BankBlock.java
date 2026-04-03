package com.stamperl.ageoftraders.block;

import com.stamperl.ageoftraders.economy.AgeOfSiegeAccess;
import com.stamperl.ageoftraders.screen.BankScreenHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BankBlock extends Block {
	private static final int DEFAULT_PROTECTION_CAP = 100;

	public BankBlock(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		if (world.isClient()) {
			return ActionResult.SUCCESS;
		}
		if (player instanceof ServerPlayerEntity serverPlayer) {
			serverPlayer.openHandledScreen(new SimpleNamedScreenHandlerFactory(
				(syncId, inventory, ignored) -> new BankScreenHandler(syncId, inventory),
				Text.literal("Guild Bank")
			));
		}
		return ActionResult.CONSUME;
	}

	@Override
	public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack itemStack) {
		super.onPlaced(world, pos, state, placer, itemStack);
		if (!world.isClient() && world.getServer() != null) {
			AgeOfSiegeAccess.setTrackedBank(world.getServer(), pos, world.getRegistryKey().getValue().toString(), DEFAULT_PROTECTION_CAP);
		}
	}

	@Override
	public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
		if (!state.isOf(newState.getBlock()) && !world.isClient() && world.getServer() != null) {
			AgeOfSiegeAccess.clearTrackedBank(world.getServer(), pos, world.getRegistryKey().getValue().toString());
		}
		super.onStateReplaced(state, world, pos, newState, moved);
	}
}
