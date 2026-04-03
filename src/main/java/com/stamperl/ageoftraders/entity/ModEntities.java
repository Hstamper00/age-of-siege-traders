package com.stamperl.ageoftraders.entity;

import com.stamperl.ageoftraders.TheAgeOfTradersMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModEntities {
	public static final EntityType<TraderNpcEntity> TRADER_NPC = Registry.register(
		Registries.ENTITY_TYPE,
		new Identifier(TheAgeOfTradersMod.MOD_ID, "trader_npc"),
		FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, TraderNpcEntity::new)
			.dimensions(EntityDimensions.fixed(0.6F, 1.8F))
			.trackRangeBlocks(8)
			.trackedUpdateRate(3)
			.build()
	);

	private ModEntities() {
	}

	public static void register() {
		FabricDefaultAttributeRegistry.register(TRADER_NPC, TraderNpcEntity.createAttributes());
	}
}
