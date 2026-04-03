package com.stamperl.ageoftraders;

import com.stamperl.ageoftraders.entity.ModEntities;
import com.stamperl.ageoftraders.entity.TraderNpcRenderer;
import com.stamperl.ageoftraders.screen.ModScreenHandlers;
import com.stamperl.ageoftraders.screen.QuestScreen;
import com.stamperl.ageoftraders.screen.TraderScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screen.ingame.HandledScreens;

public class TheAgeOfTradersClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		HandledScreens.register(ModScreenHandlers.TRADER, TraderScreen::new);
		HandledScreens.register(ModScreenHandlers.QUEST, QuestScreen::new);
		EntityRendererRegistry.register(ModEntities.TRADER_NPC, TraderNpcRenderer::new);
	}
}
