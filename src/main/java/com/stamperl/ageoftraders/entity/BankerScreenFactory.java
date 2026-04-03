package com.stamperl.ageoftraders.entity;

import com.stamperl.ageoftraders.screen.QuestScreenHandler;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class BankerScreenFactory implements ExtendedScreenHandlerFactory {
	private final Text displayName;

	public BankerScreenFactory(Text displayName) {
		this.displayName = displayName;
	}

	@Override
	public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
	}

	@Override
	public Text getDisplayName() {
		return displayName;
	}

	@Override
	public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
		return new QuestScreenHandler(syncId, playerInventory);
	}
}
