package com.stamperl.ageoftraders.screen;

import com.stamperl.ageoftraders.TheAgeOfTradersMod;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public final class ModScreenHandlers {
	public static final ScreenHandlerType<BankScreenHandler> BANK = Registry.register(
		Registries.SCREEN_HANDLER,
		new Identifier(TheAgeOfTradersMod.MOD_ID, "bank"),
		new ExtendedScreenHandlerType<>(BankScreenHandler::new)
	);
	public static final ScreenHandlerType<TraderScreenHandler> TRADER = Registry.register(
		Registries.SCREEN_HANDLER,
		new Identifier(TheAgeOfTradersMod.MOD_ID, "trader"),
		new ExtendedScreenHandlerType<>(TraderScreenHandler::new)
	);
	public static final ScreenHandlerType<QuestScreenHandler> QUEST = Registry.register(
		Registries.SCREEN_HANDLER,
		new Identifier(TheAgeOfTradersMod.MOD_ID, "quest"),
		new ExtendedScreenHandlerType<>(QuestScreenHandler::new)
	);

	private ModScreenHandlers() {
	}

	public static void register() {
	}
}
