package com.playymcmc007.uselessthings.client.render;

import com.playymcmc007.uselessthings.UselessThings;
import com.playymcmc007.uselessthings.client.model.DeepSeekModel;
import com.playymcmc007.uselessthings.entity.DeepSeekEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class DeepSeekRenderer extends MobRenderer<DeepSeekEntity, DeepSeekModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(UselessThings.MODID, "textures/entity/deepseek.png");

    public DeepSeekRenderer(EntityRendererProvider.Context context) {
        super(context, new DeepSeekModel(context.bakeLayer(DeepSeekModel.LAYER_LOCATION)), 0.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(DeepSeekEntity entity) {
        return TEXTURE;
    }
}
