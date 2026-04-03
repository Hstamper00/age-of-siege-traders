package com.stamperl.ageoftraders.entity;

import com.stamperl.ageoftraders.screen.TraderScreenHandler;
import com.stamperl.ageoftraders.screen.TraderScreenMode;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class ShopScreenFactory implements ExtendedScreenHandlerFactory {
	private final Text displayName;

	public ShopScreenFactory(Text displayName) {
		this.displayName = displayName;
	}

	@Override
	public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
		buf.writeEnumConstant(TraderScreenMode.SELL);
		buf.writeBoolean(false);
	}

	@Override
	public Text getDisplayName() {
		return displayName;
	}

	@Override
	public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
		return new TraderScreenHandler(syncId, playerInventory, TraderScreenMode.SELL, null);
	}
}
