package com.playymcmc007.uselessthings.client.model;

import com.playymcmc007.uselessthings.UselessThings;
import com.playymcmc007.uselessthings.entity.DeepSeekEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * DeepSeek 女仆鲸鱼成年模型（whale_maid_full）。
 *
 * <p>由 tools/adult_import.py 从 Blockbench 工程 whale_maid_full.bbmodel 自动生成，
 * 勿手改本文件。幼年体使用 DeepSeekModel（chibi）。
 */
public class DeepSeekAdultModel extends HierarchicalModel<DeepSeekEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(UselessThings.MODID, "deepseek_adult"), "main");


    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition partdefinition = mesh.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition leg_left = root.addOrReplaceChild("leg_left", CubeListBuilder.create()
                    .texOffs(59, 74).addBox(-0.8F, 4.35F, -2.825F, 2.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                    .texOffs(72, 74).addBox(-1.3F, 5.0F, -2.825F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                    .texOffs(23, 81).addBox(-1.3F, 3.65F, -2.375F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                    .texOffs(65, 108).addBox(-0.8F, 4.725F, 0.225F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(100, 57).addBox(-0.3F, -0.575F, -1.05F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(51, 87).addBox(-0.8F, -0.925F, -1.05F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-1.95F, 18.4F, -0.2F));

        PartDefinition leg_right = root.addOrReplaceChild("leg_right", CubeListBuilder.create()
                    .texOffs(87, 74).addBox(-1.2F, 4.35F, -2.825F, 2.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                    .texOffs(100, 74).addBox(-1.7F, 5.0F, -2.825F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                    .texOffs(36, 81).addBox(-1.7F, 3.65F, -2.375F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                    .texOffs(72, 108).addBox(-1.2F, 4.725F, 0.225F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(107, 57).addBox(-0.7F, -0.575F, -1.05F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(60, 87).addBox(-1.2F, -0.925F, -1.05F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(1.95F, 18.4F, -0.2F));

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offset(0.0F, 15.4F, 0.0F));

        PartDefinition torso = body.addOrReplaceChild("torso", CubeListBuilder.create()
                    .texOffs(91, 35).addBox(-3.0F, -5.1F, -2.5F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
                    .texOffs(102, 66).addBox(-2.5F, -5.625F, -2.97F, 5.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(89, 108).addBox(-2.5F, -5.3F, -3.11F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(102, 108).addBox(-2.5F, -4.55F, -3.11F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(115, 108).addBox(-2.5F, -3.8F, -3.11F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(0, 112).addBox(-2.5F, -3.05F, -3.11F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(0, 74).addBox(-3.0F, -1.1F, -2.5F, 6.0F, 1.0F, 5.0F, new CubeDeformation(0.0F))
                    .texOffs(25, 66).addBox(-3.5F, -1.6F, -3.0F, 7.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
                    .texOffs(78, 81).addBox(-1.5F, -6.075F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                    .texOffs(33, 104).addBox(-1.0F, -6.325F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(91, 81).addBox(-1.0F, -6.41F, -1.5F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                    .texOffs(13, 112).addBox(-0.5F, -6.18F, -1.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(18, 112).addBox(-0.5F, -4.8F, -3.17F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(23, 112).addBox(-0.5F, -3.7F, -3.17F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(28, 112).addBox(-0.5F, -2.7F, -3.17F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(115, 74).addBox(-3.3F, -5.7F, -1.7F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                    .texOffs(0, 81).addBox(2.3F, -5.7F, -1.7F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -6.7F, 0.0F));

        PartDefinition skirt = body.addOrReplaceChild("skirt", CubeListBuilder.create()
                    .texOffs(0, 66).addBox(-3.5F, -0.95F, -2.5F, 7.0F, 1.85F, 5.0F, new CubeDeformation(0.0F))
                    .texOffs(0, 57).addBox(-3.5F, 0.85F, -3.0F, 7.0F, 1.45F, 6.0F, new CubeDeformation(0.0F))
                    .texOffs(27, 57).addBox(-4.0F, 2.25F, -3.0F, 8.0F, 1.45F, 6.0F, new CubeDeformation(0.0F))
                    .texOffs(0, 47).addBox(-4.5F, 3.65F, -3.5F, 9.0F, 1.45F, 7.0F, new CubeDeformation(0.0F))
                    .texOffs(33, 47).addBox(-4.5F, 5.05F, -3.5F, 9.0F, 1.45F, 7.0F, new CubeDeformation(0.0F))
                    .texOffs(13, 35).addBox(-5.0F, 6.45F, -4.0F, 10.0F, 1.45F, 8.0F, new CubeDeformation(0.0F))
                    .texOffs(50, 35).addBox(-5.5F, 7.85F, -4.5F, 11.0F, 1.0F, 9.0F, new CubeDeformation(0.0F))
                    .texOffs(69, 87).addBox(-3.0F, 7.7F, -3.7F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(84, 87).addBox(-5.5F, 7.09F, -4.79F, 11.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(0, 92).addBox(-4.5F, 4.29F, -3.75F, 9.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(21, 92).addBox(1.475F, -1.05F, -3.05F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(28, 92).addBox(0.195F, -1.05F, -3.05F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(35, 92).addBox(-1.085F, -1.05F, -3.05F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(42, 92).addBox(-2.365F, -1.05F, -3.05F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(49, 92).addBox(-3.645F, -1.05F, -3.05F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(56, 92).addBox(1.475F, -1.05F, 2.05F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(63, 92).addBox(0.195F, -1.05F, 2.05F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(70, 92).addBox(-1.085F, -1.05F, 2.05F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(77, 92).addBox(-2.365F, -1.05F, 2.05F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(84, 92).addBox(-3.645F, -1.05F, 2.05F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(91, 92).addBox(1.8F, 0.35F, -3.342F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(98, 92).addBox(0.52F, 0.35F, -3.342F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(105, 92).addBox(-0.76F, 0.35F, -3.342F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(112, 92).addBox(-2.04F, 0.35F, -3.342F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(119, 92).addBox(-3.32F, 0.35F, -3.342F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(0, 96).addBox(1.8F, 0.35F, 2.342F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(7, 96).addBox(0.52F, 0.35F, 2.342F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(14, 96).addBox(-0.76F, 0.35F, 2.342F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(21, 96).addBox(-2.04F, 0.35F, 2.342F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(28, 96).addBox(-3.32F, 0.35F, 2.342F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(35, 96).addBox(2.125F, 1.75F, -3.633F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(42, 96).addBox(0.845F, 1.75F, -3.633F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(49, 96).addBox(-0.435F, 1.75F, -3.633F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(56, 96).addBox(-1.715F, 1.75F, -3.633F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(63, 96).addBox(-2.995F, 1.75F, -3.633F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(70, 96).addBox(2.125F, 1.75F, 2.633F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(77, 96).addBox(0.845F, 1.75F, 2.633F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(84, 96).addBox(-0.435F, 1.75F, 2.633F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(91, 96).addBox(-1.715F, 1.75F, 2.633F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(98, 96).addBox(-2.995F, 1.75F, 2.633F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(105, 96).addBox(2.45F, 3.15F, -3.925F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(112, 96).addBox(1.17F, 3.15F, -3.925F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(119, 96).addBox(-0.11F, 3.15F, -3.925F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(0, 100).addBox(-1.39F, 3.15F, -3.925F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(7, 100).addBox(-2.67F, 3.15F, -3.925F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(14, 100).addBox(2.45F, 3.15F, 2.925F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(21, 100).addBox(1.17F, 3.15F, 2.925F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(28, 100).addBox(-0.11F, 3.15F, 2.925F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(35, 100).addBox(-1.39F, 3.15F, 2.925F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(42, 100).addBox(-2.67F, 3.15F, 2.925F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(49, 100).addBox(-5.225F, 6.585F, -4.525F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(58, 100).addBox(3.225F, 6.585F, -4.525F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(49, 81).addBox(-2.9F, -0.9F, 2.35F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(56, 81).addBox(0.9F, -0.9F, 2.35F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(67, 100).addBox(-1.0F, -0.4F, 2.35F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(74, 100).addBox(-2.5F, -0.805F, -3.031F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(87, 100).addBox(-3.0F, 1.185F, -3.322F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(102, 100).addBox(-3.0F, 3.175F, -3.614F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(63, 81).addBox(-3.0F, 5.165F, -3.906F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(0, 104).addBox(-3.5F, 7.155F, -4.197F, 7.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(17, 104).addBox(-1.25F, 0.9F, -3.43F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(26, 104).addBox(-2.4F, 0.825F, -3.43F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(79, 108).addBox(0.31F, 1.185F, -3.46F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(84, 108).addBox(-0.285F, 0.575F, -3.43F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -5.9F, 0.0F));

        PartDefinition arm_left = body.addOrReplaceChild("arm_left", CubeListBuilder.create()
                    .texOffs(9, 81).addBox(-0.175F, -0.825F, -0.875F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(52, 66).addBox(-0.175F, 1.775F, -0.875F, 1.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(42, 104).addBox(-0.675F, 5.385F, -0.875F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(102, 81).addBox(-0.675F, 5.08F, -1.38F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                    .texOffs(51, 104).addBox(-0.175F, 6.2F, -0.375F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(23, 74).addBox(-0.675F, -1.325F, -0.875F, 2.0F, 3.5F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(66, 66).addBox(-0.675F, 1.775F, -0.875F, 2.0F, 4.61F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(41, 74).addBox(-0.675F, -1.325F, -0.875F, 2.0F, 3.5F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(84, 66).addBox(-0.675F, 1.775F, -0.875F, 2.0F, 4.61F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-4.4F, -10.9F, -0.5F));

        PartDefinition arm_right = body.addOrReplaceChild("arm_right", CubeListBuilder.create()
                    .texOffs(16, 81).addBox(-0.825F, -0.825F, -0.875F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(59, 66).addBox(-0.825F, 1.775F, -0.875F, 1.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(56, 104).addBox(-1.325F, 5.385F, -0.875F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(113, 81).addBox(-1.325F, 5.08F, -1.38F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                    .texOffs(65, 104).addBox(-0.825F, 6.2F, -0.375F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(32, 74).addBox(-1.325F, -1.325F, -0.875F, 2.0F, 3.5F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(75, 66).addBox(-1.325F, 1.775F, -0.875F, 2.0F, 4.61F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(50, 74).addBox(-1.325F, -1.325F, -0.875F, 2.0F, 3.5F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(93, 66).addBox(-1.325F, 1.775F, -0.875F, 2.0F, 4.61F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(4.4F, -10.9F, -0.5F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                    .texOffs(42, 0).addBox(-4.5F, -9.8851F, -4.7316F, 9.0F, 10.0F, 9.0F, new CubeDeformation(0.0F))
                    .texOffs(0, 21).addBox(-5.0F, -11.4885F, -5.1158F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F))
                    .texOffs(79, 0).addBox(-5.0F, -10.4311F, 3.8632F, 10.0F, 15.0F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(91, 21).addBox(-4.0F, 3.3908F, 3.9211F, 8.0F, 10.0F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(0, 0).addBox(-5.4822F, -9.9828F, -4.9631F, 1.0F, 11.0F, 9.0F, new CubeDeformation(0.0F))
                    .texOffs(21, 0).addBox(4.4822F, -9.9828F, -4.9631F, 1.0F, 11.0F, 9.0F, new CubeDeformation(0.0F))
                    .texOffs(66, 47).addBox(-5.45F, 0.4655F, -4.6395F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(71, 47).addBox(4.45F, 0.4655F, -4.6395F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(70, 104).addBox(2.7607F, -9.592F, -5.1316F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(77, 104).addBox(1.2692F, -9.5058F, -5.1316F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(84, 104).addBox(-0.2415F, -9.6207F, -5.1316F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(91, 104).addBox(-1.7585F, -9.5058F, -5.1316F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(98, 104).addBox(-3.2693F, -9.6207F, -5.1316F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(105, 104).addBox(-4.7607F, -9.5632F, -5.1316F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(33, 112).addBox(-0.5F, -12.2817F, -0.3842F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(38, 112).addBox(-0.5F, -13.0287F, 0.1079F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(0, 108).addBox(-5.0F, -10.8851F, -5.3169F, 10.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(23, 108).addBox(-5.0F, -10.8851F, 4.2011F, 10.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(41, 21).addBox(-5.1929F, -10.8851F, -5.5579F, 1.0F, 2.0F, 11.0F, new CubeDeformation(0.0F))
                    .texOffs(66, 21).addBox(4.1928F, -10.8851F, -5.5579F, 1.0F, 2.0F, 11.0F, new CubeDeformation(0.0F))
                    .texOffs(43, 112).addBox(2.8893F, -9.8104F, -5.4789F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(52, 112).addBox(1.4107F, -9.8104F, -5.4789F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(59, 112).addBox(-0.0679F, -9.8104F, -5.4789F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(66, 112).addBox(-1.5464F, -9.8104F, -5.4789F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(73, 112).addBox(-3.025F, -9.8104F, -5.4789F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(80, 112).addBox(-4.5036F, -9.8104F, -5.4789F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(46, 108).addBox(-4.9357F, -10.3104F, -5.4789F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(51, 108).addBox(-5.8357F, -9.2069F, -4.2342F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(58, 108).addBox(4.8357F, -9.2069F, -4.2342F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(76, 47).addBox(-5.3857F, -9.9311F, -4.7F, 1.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
                    .texOffs(89, 47).addBox(-6.2536F, -9.0115F, -4.7F, 1.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
                    .texOffs(56, 57).addBox(-7.1214F, -7.8046F, -4.2F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                    .texOffs(67, 57).addBox(-7.8286F, -6.5977F, -4.2F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                    .texOffs(112, 21).addBox(-6.3821F, -9.7816F, -4.7F, 1.0F, 6.0F, 5.0F, new CubeDeformation(0.0F))
                    .texOffs(102, 47).addBox(4.3857F, -9.9311F, -4.7F, 1.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
                    .texOffs(115, 47).addBox(5.2535F, -9.0115F, -4.7F, 1.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
                    .texOffs(78, 57).addBox(6.1214F, -7.8046F, -4.2F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                    .texOffs(89, 57).addBox(6.8286F, -6.5977F, -4.2F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                    .texOffs(0, 35).addBox(5.3821F, -9.7816F, -4.7F, 1.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -12.4F, 0.0F));

        PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create()
                    .texOffs(0, 87).addBox(-1.0F, -1.0F, -0.2F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -0.9F, 3.4F));

        PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
                    .texOffs(9, 87).addBox(-1.0F, -1.2F, -0.25F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 1.6F, 1.6F));

        PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
                    .texOffs(18, 87).addBox(-0.5F, -1.35F, -0.25F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(25, 87).addBox(-4.25F, -2.25F, 1.1F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(38, 87).addBox(0.25F, -2.25F, 1.1F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(87, 112).addBox(-0.5F, -1.825F, 1.45F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 1.5F, 1.6F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    private final ModelPart root;
    private final ModelPart leg_left;
    private final ModelPart leg_right;
    private final ModelPart body;
    private final ModelPart torso;
    private final ModelPart skirt;
    private final ModelPart arm_left;
    private final ModelPart arm_right;
    private final ModelPart head;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;

    public DeepSeekAdultModel(ModelPart root) {
        this.root = root.getChild("root");
        this.leg_left = this.root.getChild("leg_left");
        this.leg_right = this.root.getChild("leg_right");
        this.body = this.root.getChild("body");
        this.torso = this.body.getChild("torso");
        this.skirt = this.body.getChild("skirt");
        this.arm_left = this.body.getChild("arm_left");
        this.arm_right = this.body.getChild("arm_right");
        this.head = this.body.getChild("head");
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(DeepSeekEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);

        // 头部跟随视线
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;

        // 四肢摆动（腿与同侧手臂反相）
        float swing = Mth.cos(limbSwing * 0.6662F) * 0.7F * limbSwingAmount;
        this.leg_left.xRot = swing;
        this.leg_right.xRot = -swing;
        this.arm_left.xRot = -swing * 0.8F;
        this.arm_right.xRot = swing * 0.8F;

        // 鲸尾左右摇摆
        float tailSwing = Mth.sin(limbSwing * 0.5F) * 0.35F * limbSwingAmount;
        this.tail1.yRot = tailSwing * 0.5F;
        this.tail2.yRot = tailSwing;
        this.tail3.yRot = tailSwing * 1.5F;
    }
}
