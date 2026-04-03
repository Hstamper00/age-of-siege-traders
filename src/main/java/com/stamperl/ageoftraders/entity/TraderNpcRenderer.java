package com.stamperl.ageoftraders.entity;

import com.stamperl.ageoftraders.TheAgeOfTradersMod;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;

public class TraderNpcRenderer extends MobEntityRenderer<TraderNpcEntity, BipedEntityModel<TraderNpcEntity>> {
	private static final Identifier BANKER_TEXTURE = new Identifier(TheAgeOfTradersMod.MOD_ID, "textures/entity/banker.png");
	private static final Identifier SHOPKEEPER_TEXTURE = new Identifier(TheAgeOfTradersMod.MOD_ID, "textures/entity/shopkeeper.png");

	public TraderNpcRenderer(EntityRendererFactory.Context context) {
		super(context, new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER)), 0.45F);
	}

	@Override
	public Identifier getTexture(TraderNpcEntity entity) {
		return entity.getRole() == TraderNpcRole.BANKER ? BANKER_TEXTURE : SHOPKEEPER_TEXTURE;
	}
}
