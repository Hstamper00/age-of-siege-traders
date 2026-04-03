package com.stamperl.ageoftraders;

import com.stamperl.ageoftraders.block.ModBlocks;
import com.stamperl.ageoftraders.command.TraderCommands;
import com.stamperl.ageoftraders.entity.ModEntities;
import com.stamperl.ageoftraders.item.ModItems;
import com.stamperl.ageoftraders.quest.QuestHooks;
import com.stamperl.ageoftraders.screen.ModScreenHandlers;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TheAgeOfTradersMod implements ModInitializer {
	public static final String MOD_ID = "the_age_of_traders";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModScreenHandlers.register();
		ModEntities.register();
		ModBlocks.register();
		ModItems.register();
		QuestHooks.register();
		TraderCommands.register();
		LOGGER.info("The Age Of Traders loaded.");
	}
}
