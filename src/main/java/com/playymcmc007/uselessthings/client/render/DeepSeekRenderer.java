package com.playymcmc007.uselessthings.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.playymcmc007.uselessthings.UselessThings;
import com.playymcmc007.uselessthings.client.model.DeepSeekAdultModel;
import com.playymcmc007.uselessthings.client.model.DeepSeekModel;
import com.playymcmc007.uselessthings.entity.DeepSeekEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * DeepSeek 渲染器：幼年体用 chibi 模型，成年体用 whale_maid_full 模型。
 */
public class DeepSeekRenderer extends MobRenderer<DeepSeekEntity, HierarchicalModel<DeepSeekEntity>> {
    private static final ResourceLocation TEXTURE_BABY =
            new ResourceLocation(UselessThings.MODID, "textures/entity/deepseek.png");
    private static final ResourceLocation TEXTURE_ADULT =
            new ResourceLocation(UselessThings.MODID, "textures/entity/deepseek_adult.png");

    private final DeepSeekModel babyModel;
    private final DeepSeekAdultModel adultModel;

    public DeepSeekRenderer(EntityRendererProvider.Context context) {
        super(context, new DeepSeekModel(context.bakeLayer(DeepSeekModel.LAYER_LOCATION)), 0.35F);
        this.babyModel = (DeepSeekModel) this.model;
        this.adultModel = new DeepSeekAdultModel(context.bakeLayer(DeepSeekAdultModel.LAYER_LOCATION));
    }

    @Override
    public void render(DeepSeekEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        boolean baby = entity.isBaby();
        this.model = baby ? this.babyModel : this.adultModel;
        this.shadowRadius = baby ? 0.35F : 0.5F;
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(DeepSeekEntity entity) {
        return entity.isBaby() ? TEXTURE_BABY : TEXTURE_ADULT;
    }
}
