package com.stamperl.ageoftraders.block;

import com.stamperl.ageoftraders.economy.TraderCategory;
import com.stamperl.ageoftraders.screen.TraderScreenMode;
import com.stamperl.ageoftraders.screen.TraderScreenHandler;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class TraderBlock extends Block {
	private final TraderCategory category;

	public TraderBlock(Settings settings, TraderCategory category) {
		super(settings);
		this.category = category;
	}

	@Override
	public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		if (world.isClient()) {
			return ActionResult.SUCCESS;
		}
		if (player instanceof ServerPlayerEntity serverPlayer) {
			serverPlayer.openHandledScreen(new ExtendedScreenHandlerFactory() {
				@Override
				public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
					buf.writeEnumConstant(TraderScreenMode.BUY);
					buf.writeBoolean(true);
					buf.writeEnumConstant(category);
				}

				@Override
				public Text getDisplayName() {
					return category.getTitle();
				}

				@Override
				public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
					return new TraderScreenHandler(syncId, playerInventory, category, pos, ScreenHandlerContext.create(world, pos));
				}
			});
		}
		return ActionResult.CONSUME;
	}
}
