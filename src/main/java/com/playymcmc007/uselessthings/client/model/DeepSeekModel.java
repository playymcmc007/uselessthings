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
 * DeepSeek 女仆鲸鱼（whale_maid_chibi）实体模型。
 *
 * <p>由 tools/bbmodel_import.py 从 Blockbench 工程「小鲸鱼女仆.bbmodel」自动生成，
 * 勿手改本文件。分组层级、每个组内的多个立方体、UV 与 Blockbench 5.2 的官方导出
 * （whale_maid.java）等价。
 */
public class DeepSeekModel extends HierarchicalModel<DeepSeekEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(UselessThings.MODID, "deepseek"), "main");


    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition partdefinition = mesh.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition leg_left = root.addOrReplaceChild("leg_left", CubeListBuilder.create()
                    .texOffs(124, 58).addBox(-1.3F, 3.7F, -3.4F, 2.6F, 1.5F, 4.2F, new CubeDeformation(0.0F))
                    .texOffs(156, 58).addBox(-1.35F, 4.86F, -3.46F, 2.7F, 0.4F, 4.32F, new CubeDeformation(0.0F))
                    .texOffs(187, 76).addBox(-1.4F, 3.45F, -2.3F, 2.8F, 0.6F, 2.2F, new CubeDeformation(0.0F))
                    .texOffs(222, 58).addBox(-0.9F, -0.4F, -1.0F, 1.8F, 4.2F, 1.8F, new CubeDeformation(0.0F)),
                PartPose.offset(-1.9F, -5.2F, -0.2F));

        PartDefinition leg_right = root.addOrReplaceChild("leg_right", CubeListBuilder.create()
                    .texOffs(140, 58).addBox(-1.3F, 3.7F, -3.4F, 2.6F, 1.5F, 4.2F, new CubeDeformation(0.0F))
                    .texOffs(173, 58).addBox(-1.35F, 4.86F, -3.46F, 2.7F, 0.4F, 4.32F, new CubeDeformation(0.0F))
                    .texOffs(199, 76).addBox(-1.4F, 3.45F, -2.3F, 2.8F, 0.6F, 2.2F, new CubeDeformation(0.0F))
                    .texOffs(232, 58).addBox(-0.9F, -0.4F, -1.0F, 1.8F, 4.2F, 1.8F, new CubeDeformation(0.0F)),
                PartPose.offset(1.9F, -5.2F, -0.2F));

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offset(0.0F, -8.6F, 0.0F));

        PartDefinition torso = body.addOrReplaceChild("torso", CubeListBuilder.create()
                    .texOffs(211, 76).addBox(-2.4F, -4.1F, -3.18F, 4.8F, 3.3F, 0.36F, new CubeDeformation(0.0F))
                    .texOffs(176, 86).addBox(-2.4F, -4.8F, -3.1F, 0.9F, 0.9F, 0.7F, new CubeDeformation(0.0F))
                    .texOffs(182, 86).addBox(1.5F, -4.8F, -3.1F, 0.9F, 0.9F, 0.7F, new CubeDeformation(0.0F))
                    .texOffs(0, 58).addBox(-4.48F, -0.8F, -3.68F, 8.96F, 0.8F, 7.36F, new CubeDeformation(0.0F))
                    .texOffs(53, 93).addBox(-1.0F, -2.9F, -3.26F, 2.5F, 1.2F, 0.12F, new CubeDeformation(0.0F))
                    .texOffs(174, 93).addBox(-1.8F, -2.7F, -3.26F, 0.8F, 0.65F, 0.12F, new CubeDeformation(0.0F))
                    .texOffs(178, 93).addBox(0.62F, -2.68F, -3.29F, 0.38F, 0.33F, 0.13F, new CubeDeformation(0.0F))
                    .texOffs(182, 93).addBox(0.08F, -3.35F, -3.25F, 0.27F, 0.45F, 0.1F, new CubeDeformation(0.0F))
                    .texOffs(35, 58).addBox(-3.6F, -4.6F, -2.8F, 7.2F, 4.6F, 5.6F, new CubeDeformation(0.0F))
                    .texOffs(63, 58).addBox(-3.7F, -4.7F, -2.9F, 7.4F, 1.0F, 5.8F, new CubeDeformation(0.0F))
                    .texOffs(42, 76).addBox(-1.6F, -5.4F, -1.6F, 3.2F, 0.9F, 3.2F, new CubeDeformation(0.0F))
                    .texOffs(224, 76).addBox(-1.0F, -5.7F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(61, 93).addBox(-0.7F, -5.4F, -3.05F, 1.4F, 1.1F, 0.45F, new CubeDeformation(0.0F))
                    .texOffs(67, 93).addBox(-1.5F, -5.1F, -3.0F, 0.95F, 1.1F, 0.45F, new CubeDeformation(0.0F))
                    .texOffs(72, 93).addBox(0.55F, -5.1F, -3.0F, 0.95F, 1.1F, 0.45F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition skirt = body.addOrReplaceChild("skirt", CubeListBuilder.create()
                    .texOffs(181, 35).addBox(-4.4F, 0.0F, -3.6F, 8.8F, 2.4F, 7.2F, new CubeDeformation(0.0F))
                    .texOffs(189, 0).addBox(-5.6F, 2.2F, -4.4F, 11.2F, 3.1F, 8.8F, new CubeDeformation(0.0F))
                    .texOffs(0, 35).addBox(-5.95F, 5.05F, -4.75F, 11.9F, 1.05F, 9.5F, new CubeDeformation(0.0F))
                    .texOffs(119, 35).addBox(-5.8F, 4.7F, -4.6F, 11.6F, 0.5F, 9.2F, new CubeDeformation(0.0F))
                    .texOffs(75, 35).addBox(-5.85F, 4.0F, -4.62F, 11.7F, 0.6F, 9.24F, new CubeDeformation(0.0F))
                    .texOffs(215, 35).addBox(-4.48F, -0.1F, -3.68F, 8.96F, 0.7F, 7.36F, new CubeDeformation(0.0F))
                    .texOffs(71, 86).addBox(3.35F, 2.1F, -4.57F, 1.95F, 3.3F, 0.16F, new CubeDeformation(0.0F))
                    .texOffs(78, 86).addBox(3.35F, 2.1F, 4.41F, 1.95F, 3.3F, 0.16F, new CubeDeformation(0.0F))
                    .texOffs(85, 86).addBox(1.2F, 2.1F, -4.57F, 1.95F, 3.3F, 0.16F, new CubeDeformation(0.0F))
                    .texOffs(92, 86).addBox(1.2F, 2.1F, 4.41F, 1.95F, 3.3F, 0.16F, new CubeDeformation(0.0F))
                    .texOffs(99, 86).addBox(-0.95F, 2.1F, -4.57F, 1.95F, 3.3F, 0.16F, new CubeDeformation(0.0F))
                    .texOffs(106, 86).addBox(-0.95F, 2.1F, 4.41F, 1.95F, 3.3F, 0.16F, new CubeDeformation(0.0F))
                    .texOffs(113, 86).addBox(-3.1F, 2.1F, -4.57F, 1.95F, 3.3F, 0.16F, new CubeDeformation(0.0F))
                    .texOffs(120, 86).addBox(-3.1F, 2.1F, 4.41F, 1.95F, 3.3F, 0.16F, new CubeDeformation(0.0F))
                    .texOffs(127, 86).addBox(-5.25F, 2.1F, -4.57F, 1.95F, 3.3F, 0.16F, new CubeDeformation(0.0F))
                    .texOffs(134, 86).addBox(-5.25F, 2.1F, 4.41F, 1.95F, 3.3F, 0.16F, new CubeDeformation(0.0F))
                    .texOffs(242, 58).addBox(-5.77F, 2.1F, -4.1F, 0.16F, 3.3F, 1.95F, new CubeDeformation(0.0F))
                    .texOffs(249, 58).addBox(5.61F, 2.1F, -4.1F, 0.16F, 3.3F, 1.95F, new CubeDeformation(0.0F))
                    .texOffs(0, 76).addBox(-5.77F, 2.1F, -1.95F, 0.16F, 3.3F, 1.95F, new CubeDeformation(0.0F))
                    .texOffs(7, 76).addBox(5.61F, 2.1F, -1.95F, 0.16F, 3.3F, 1.95F, new CubeDeformation(0.0F))
                    .texOffs(14, 76).addBox(-5.77F, 2.1F, 0.2F, 0.16F, 3.3F, 1.95F, new CubeDeformation(0.0F))
                    .texOffs(21, 76).addBox(5.61F, 2.1F, 0.2F, 0.16F, 3.3F, 1.95F, new CubeDeformation(0.0F))
                    .texOffs(28, 76).addBox(-5.77F, 2.1F, 2.35F, 0.16F, 3.3F, 1.95F, new CubeDeformation(0.0F))
                    .texOffs(35, 76).addBox(5.61F, 2.1F, 2.35F, 0.16F, 3.3F, 1.95F, new CubeDeformation(0.0F))
                    .texOffs(158, 93).addBox(-4.35F, 2.7F, -4.48F, 0.6F, 0.6F, 0.12F, new CubeDeformation(0.0F))
                    .texOffs(162, 93).addBox(3.75F, 2.7F, -4.48F, 0.6F, 0.6F, 0.12F, new CubeDeformation(0.0F))
                    .texOffs(166, 93).addBox(-5.35F, 4.7F, -4.48F, 0.6F, 0.6F, 0.12F, new CubeDeformation(0.0F))
                    .texOffs(170, 93).addBox(4.75F, 4.7F, -4.48F, 0.6F, 0.6F, 0.12F, new CubeDeformation(0.0F))
                    .texOffs(141, 86).addBox(-2.9F, -1.0F, -3.82F, 5.8F, 3.4F, 0.26F, new CubeDeformation(0.0F))
                    .texOffs(188, 86).addBox(-3.5F, 2.3F, -4.62F, 7.0F, 1.7F, 0.26F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition arm_left = body.addOrReplaceChild("arm_left", CubeListBuilder.create()
                    .texOffs(57, 76).addBox(-1.0F, 0.0F, -1.05F, 2.0F, 2.8F, 2.1F, new CubeDeformation(0.0F))
                    .texOffs(109, 76).addBox(-1.05F, 2.55F, -1.1F, 2.1F, 0.65F, 2.2F, new CubeDeformation(0.0F))
                    .texOffs(234, 76).addBox(-0.8F, 3.0F, -0.8F, 1.6F, 1.6F, 1.6F, new CubeDeformation(0.0F)),
                PartPose.offset(-4.4F, -4.6F, -0.7F));

        PartDefinition arm_right = body.addOrReplaceChild("arm_right", CubeListBuilder.create()
                    .texOffs(68, 76).addBox(-1.0F, 0.0F, -1.05F, 2.0F, 2.8F, 2.1F, new CubeDeformation(0.0F))
                    .texOffs(120, 76).addBox(-1.05F, 2.55F, -1.1F, 2.1F, 0.65F, 2.2F, new CubeDeformation(0.0F))
                    .texOffs(243, 76).addBox(-0.8F, 3.0F, -0.8F, 1.6F, 1.6F, 1.6F, new CubeDeformation(0.0F)),
                PartPose.offset(4.4F, -4.6F, -0.7F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                    .texOffs(52, 0).addBox(-5.0F, -8.4F, -4.6F, 10.0F, 8.4F, 9.2F, new CubeDeformation(0.0F))
                    .texOffs(93, 0).addBox(-5.4F, -9.4F, -5.3F, 10.8F, 2.2F, 11.0F, new CubeDeformation(0.0F))
                    .texOffs(0, 0).addBox(-5.6F, -8.8F, -5.2F, 1.0F, 10.6F, 10.8F, new CubeDeformation(0.0F))
                    .texOffs(26, 0).addBox(4.6F, -8.8F, -5.2F, 1.0F, 10.6F, 10.8F, new CubeDeformation(0.0F))
                    .texOffs(163, 35).addBox(-6.2F, -6.2F, -5.1F, 1.0F, 13.0F, 2.5F, new CubeDeformation(0.0F))
                    .texOffs(172, 35).addBox(5.2F, -6.2F, -5.1F, 1.0F, 13.0F, 2.5F, new CubeDeformation(0.0F))
                    .texOffs(0, 86).addBox(3.6F, -8.6F, -5.3F, 1.65F, 2.9F, 0.8F, new CubeDeformation(0.0F))
                    .texOffs(7, 86).addBox(1.85F, -8.6F, -5.3F, 1.65F, 3.3F, 0.8F, new CubeDeformation(0.0F))
                    .texOffs(14, 86).addBox(0.1F, -8.6F, -5.3F, 1.65F, 3.0F, 0.8F, new CubeDeformation(0.0F))
                    .texOffs(21, 86).addBox(-1.65F, -8.6F, -5.3F, 1.65F, 3.0F, 0.8F, new CubeDeformation(0.0F))
                    .texOffs(28, 86).addBox(-3.4F, -8.6F, -5.3F, 1.65F, 3.3F, 0.8F, new CubeDeformation(0.0F))
                    .texOffs(35, 86).addBox(-5.15F, -8.6F, -5.3F, 1.65F, 2.9F, 0.8F, new CubeDeformation(0.0F))
                    .texOffs(156, 86).addBox(-0.6F, -10.1F, -0.4F, 1.2F, 1.3F, 1.3F, new CubeDeformation(0.0F))
                    .texOffs(163, 86).addBox(-0.5F, -10.9F, 0.5F, 1.0F, 1.0F, 1.3F, new CubeDeformation(0.0F))
                    .texOffs(170, 86).addBox(-0.4F, -11.5F, 1.4F, 0.8F, 0.8F, 1.2F, new CubeDeformation(0.0F))
                    .texOffs(92, 58).addBox(-7.9F, -6.8F, -2.4F, 2.6F, 3.6F, 4.2F, new CubeDeformation(0.0F))
                    .texOffs(108, 58).addBox(5.3F, -6.8F, -2.4F, 2.6F, 3.6F, 4.2F, new CubeDeformation(0.0F))
                    .texOffs(79, 76).addBox(-8.9F, -5.9F, -1.5F, 1.0F, 1.8F, 2.4F, new CubeDeformation(0.0F))
                    .texOffs(88, 76).addBox(7.9F, -5.9F, -1.5F, 1.0F, 1.8F, 2.4F, new CubeDeformation(0.0F))
                    .texOffs(190, 58).addBox(-7.8F, -5.3F, -2.5F, 2.4F, 0.4F, 4.4F, new CubeDeformation(0.0F))
                    .texOffs(206, 58).addBox(5.4F, -5.3F, -2.5F, 2.4F, 0.4F, 4.4F, new CubeDeformation(0.0F))
                    .texOffs(42, 86).addBox(-7.4F, -7.6F, -4.6F, 2.0F, 1.8F, 1.6F, new CubeDeformation(0.0F))
                    .texOffs(52, 86).addBox(5.4F, -7.6F, -4.6F, 2.0F, 1.8F, 1.6F, new CubeDeformation(0.0F))
                    .texOffs(205, 86).addBox(-5.65F, -7.1F, -4.3F, 0.6F, 0.8F, 1.1F, new CubeDeformation(0.0F))
                    .texOffs(211, 86).addBox(5.05F, -7.1F, -4.3F, 0.6F, 0.8F, 1.1F, new CubeDeformation(0.0F))
                    .texOffs(217, 86).addBox(-5.45F, -7.8F, -5.35F, 10.9F, 1.2F, 0.4F, new CubeDeformation(0.0F))
                    .texOffs(0, 93).addBox(-5.45F, -7.8F, 4.95F, 10.9F, 1.2F, 0.4F, new CubeDeformation(0.0F))
                    .texOffs(139, 0).addBox(-5.45F, -7.8F, -5.35F, 0.5F, 1.2F, 10.7F, new CubeDeformation(0.0F))
                    .texOffs(164, 0).addBox(4.95F, -7.8F, -5.35F, 0.5F, 1.2F, 10.7F, new CubeDeformation(0.0F))
                    .texOffs(77, 93).addBox(-5.5F, -7.45F, -5.45F, 11.0F, 0.5F, 0.45F, new CubeDeformation(0.0F))
                    .texOffs(102, 93).addBox(3.55F, -8.5F, -5.4F, 1.35F, 0.7F, 0.4F, new CubeDeformation(0.0F))
                    .texOffs(108, 93).addBox(1.9F, -8.5F, -5.4F, 1.35F, 0.7F, 0.4F, new CubeDeformation(0.0F))
                    .texOffs(114, 93).addBox(0.25F, -8.5F, -5.4F, 1.35F, 0.7F, 0.4F, new CubeDeformation(0.0F))
                    .texOffs(120, 93).addBox(-1.4F, -8.5F, -5.4F, 1.35F, 0.7F, 0.4F, new CubeDeformation(0.0F))
                    .texOffs(126, 93).addBox(-3.05F, -8.5F, -5.4F, 1.35F, 0.7F, 0.4F, new CubeDeformation(0.0F))
                    .texOffs(132, 93).addBox(-4.7F, -8.5F, -5.4F, 1.35F, 0.7F, 0.4F, new CubeDeformation(0.0F))
                    .texOffs(25, 93).addBox(-3.2F, -4.6F, -4.7F, 2.3F, 2.5F, 0.12F, new CubeDeformation(0.0F))
                    .texOffs(32, 93).addBox(0.9F, -4.6F, -4.7F, 2.3F, 2.5F, 0.12F, new CubeDeformation(0.0F))
                    .texOffs(39, 93).addBox(-3.0F, -4.4F, -4.74F, 1.9F, 2.1F, 0.1F, new CubeDeformation(0.0F))
                    .texOffs(46, 93).addBox(1.1F, -4.4F, -4.74F, 1.9F, 2.1F, 0.1F, new CubeDeformation(0.0F))
                    .texOffs(138, 93).addBox(-2.6F, -3.9F, -4.77F, 1.1F, 1.3F, 0.09F, new CubeDeformation(0.0F))
                    .texOffs(143, 93).addBox(1.5F, -3.9F, -4.77F, 1.1F, 1.3F, 0.09F, new CubeDeformation(0.0F))
                    .texOffs(185, 93).addBox(-1.9F, -4.1F, -4.79F, 0.6F, 0.6F, 0.07F, new CubeDeformation(0.0F))
                    .texOffs(189, 93).addBox(1.3F, -4.1F, -4.79F, 0.6F, 0.6F, 0.07F, new CubeDeformation(0.0F))
                    .texOffs(193, 93).addBox(-3.3F, -4.9F, -4.74F, 2.5F, 0.5F, 0.16F, new CubeDeformation(0.0F))
                    .texOffs(201, 93).addBox(0.8F, -4.9F, -4.74F, 2.5F, 0.5F, 0.16F, new CubeDeformation(0.0F))
                    .texOffs(209, 93).addBox(-0.55F, -1.5F, -4.68F, 1.1F, 0.6F, 0.1F, new CubeDeformation(0.0F))
                    .texOffs(148, 93).addBox(-4.8F, -2.1F, -4.66F, 1.2F, 1.0F, 0.08F, new CubeDeformation(0.0F))
                    .texOffs(153, 93).addBox(3.6F, -2.1F, -4.66F, 1.2F, 1.0F, 0.08F, new CubeDeformation(0.0F))
                    .texOffs(0, 112).addBox(-5.6F, -8.9F, 4.62F, 11.2F, 19.5F, 1.58F, new CubeDeformation(0.0F))
                    .texOffs(26, 112).addBox(3.81F, -8.8F, 2.4F, 1.59F, 17.55F, 2.38F, new CubeDeformation(0.0F))
                    .texOffs(34, 112).addBox(2.26F, -8.8F, 2.4F, 1.6F, 18.1F, 2.2F, new CubeDeformation(0.0F))
                    .texOffs(42, 112).addBox(0.72F, -8.8F, 2.4F, 1.59F, 18.65F, 2.38F, new CubeDeformation(0.0F))
                    .texOffs(50, 112).addBox(-0.82F, -8.8F, 2.4F, 1.59F, 19.2F, 2.2F, new CubeDeformation(0.0F))
                    .texOffs(58, 112).addBox(-2.36F, -8.8F, 2.4F, 1.59F, 18.65F, 2.38F, new CubeDeformation(0.0F))
                    .texOffs(66, 112).addBox(-3.91F, -8.8F, 2.4F, 1.6F, 18.1F, 2.2F, new CubeDeformation(0.0F))
                    .texOffs(74, 112).addBox(-5.45F, -8.8F, 2.4F, 1.59F, 17.55F, 2.38F, new CubeDeformation(0.0F))
                    .texOffs(82, 112).addBox(-5.38F, -6.6F, -3.6F, 0.68F, 17.2F, 2.6F, new CubeDeformation(0.0F))
                    .texOffs(89, 112).addBox(-6.0F, -5.8F, -2.2F, 0.68F, 15.9F, 2.6F, new CubeDeformation(0.0F))
                    .texOffs(96, 112).addBox(-6.62F, -5.0F, -0.8F, 0.68F, 14.6F, 2.6F, new CubeDeformation(0.0F))
                    .texOffs(82, 112).addBox(4.7F, -6.6F, -3.6F, 0.68F, 17.2F, 2.6F, new CubeDeformation(0.0F))
                    .texOffs(89, 112).addBox(5.32F, -5.8F, -2.2F, 0.68F, 15.9F, 2.6F, new CubeDeformation(0.0F))
                    .texOffs(96, 112).addBox(5.94F, -5.0F, -0.8F, 0.68F, 14.6F, 2.6F, new CubeDeformation(0.0F))
                    .texOffs(103, 112).addBox(-6.5F, -9.4F, -4.4F, 1.5F, 3.0F, 8.8F, new CubeDeformation(0.0F))
                    .texOffs(103, 112).addBox(5.0F, -9.4F, -4.4F, 1.5F, 3.0F, 8.8F, new CubeDeformation(0.0F))
                    .texOffs(124, 112).addBox(2.6F, 10.0F, 3.2F, 2.0F, 2.6F, 1.8F, new CubeDeformation(0.0F))
                    .texOffs(132, 112).addBox(0.2F, 10.0F, 3.2F, 2.2F, 2.25F, 1.8F, new CubeDeformation(0.0F))
                    .texOffs(140, 112).addBox(-2.2F, 10.0F, 3.2F, 2.2F, 1.9F, 1.8F, new CubeDeformation(0.0F))
                    .texOffs(149, 112).addBox(-4.6F, 10.0F, 3.2F, 2.2F, 1.55F, 1.8F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -5.2F, 0.0F));

        PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create()
                    .texOffs(157, 112).addBox(-1.3F, -1.8F, -1.1F, 2.6F, 2.2F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 4.0F, 4.5F));

        PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
                    .texOffs(167, 112).addBox(-1.1F, -4.0F, -1.2F, 2.2F, 2.4F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(176, 112).addBox(-1.0F, -5.2F, 0.2F, 2.0F, 2.4F, 1.8F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.6F, 1.9F));

        PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
                    .texOffs(184, 112).addBox(-0.9F, -7.2F, -1.0F, 1.8F, 2.4F, 1.8F, new CubeDeformation(0.0F))
                    .texOffs(192, 112).addBox(-5.2F, -8.4F, -0.4F, 4.3F, 1.8F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(192, 112).addBox(0.9F, -8.4F, -0.4F, 4.3F, 1.8F, 2.0F, new CubeDeformation(0.0F))
                    .texOffs(205, 112).addBox(-0.9F, -8.0F, 0.0F, 1.8F, 1.0F, 1.4F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.8F, 2.2F));

        return LayerDefinition.create(mesh, 256, 256);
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

    public DeepSeekModel(ModelPart root) {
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
        // EntityModel.young 默认 true，必须显式设置，否则模型永远按幼年体渲染。
        this.young = entity.isBaby();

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
