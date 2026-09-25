package com.playymcmc007.uselessthings.client.model;

import com.playymcmc007.uselessthings.UselessThings;
import com.playymcmc007.uselessthings.entity.DeepSeekEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class DeepSeekModel extends HierarchicalModel<DeepSeekEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(UselessThings.MODID, "deepseek"), "main");

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition arm_left = root.addOrReplaceChild("arm_left",
                CubeListBuilder.create().texOffs(48, 68).addBox(0F, -4.2F, 0F, 2F, 4.2F, 2F),
                PartPose.offset(4F, 15.4F, -1.5F));

            PartDefinition cuff_left = arm_left.addOrReplaceChild("cuff_left",
                    CubeListBuilder.create().texOffs(66, 76).addBox(0F, -1.3F, 0F, 2.4F, 1.3F, 2.4F),
                    PartPose.offset(-0.2F, 1.2F, -0.2F));

            PartDefinition hand_left = arm_left.addOrReplaceChild("hand_left",
                    CubeListBuilder.create().texOffs(0, 85).addBox(0F, -1.4F, 0F, 1.7F, 1.4F, 1.7F),
                    PartPose.offset(0.1F, 2.4F, 0.2F));

            PartDefinition sleeve_left = arm_left.addOrReplaceChild("sleeve_left",
                    CubeListBuilder.create().texOffs(12, 58).addBox(0F, -3F, 0F, 2.6F, 3F, 3F),
                    PartPose.offset(-0.2F, -3.8F, -0.5F));

        PartDefinition arm_right = root.addOrReplaceChild("arm_right",
                CubeListBuilder.create().texOffs(60, 68).addBox(0F, -4.2F, 0F, 2F, 4.2F, 2F),
                PartPose.offset(-6F, 15.4F, -1.5F));

            PartDefinition cuff_right = arm_right.addOrReplaceChild("cuff_right",
                    CubeListBuilder.create().texOffs(80, 76).addBox(0F, -1.3F, 0F, 2.4F, 1.3F, 2.4F),
                    PartPose.offset(-0.2F, 1.2F, -0.2F));

            PartDefinition hand_right = arm_right.addOrReplaceChild("hand_right",
                    CubeListBuilder.create().texOffs(11, 85).addBox(0F, -1.4F, 0F, 1.7F, 1.4F, 1.7F),
                    PartPose.offset(0.2F, 2.4F, 0.2F));

            PartDefinition sleeve_right = arm_right.addOrReplaceChild("sleeve_right",
                    CubeListBuilder.create().texOffs(28, 58).addBox(0F, -3F, 0F, 2.6F, 3F, 3F),
                    PartPose.offset(-0.4F, -3.8F, -0.5F));

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(57, 1).addBox(0F, -9.4F, 0F, 10.4F, 9.4F, 9.4F),
                PartPose.offset(-5.2F, 9.6F, -5.2F));

            PartDefinition ahoge1 = head.addOrReplaceChild("ahoge1",
                    CubeListBuilder.create().texOffs(113, 75).addBox(0F, -2.4F, 0F, 1.6F, 2.4F, 1.6F),
                    PartPose.offsetAndRotation(4.4F, -10.2F, 4.4F, 0.2443F, 0F, 0F));

            PartDefinition ahoge2 = head.addOrReplaceChild("ahoge2",
                    CubeListBuilder.create().texOffs(211, 90).addBox(0F, -2F, 0F, 1.2F, 2F, 1.2F),
                    PartPose.offsetAndRotation(4.6F, -12F, 4.8F, 0.4538F, 0F, 0F));

            PartDefinition band = head.addOrReplaceChild("band",
                    CubeListBuilder.create().texOffs(194, 20).addBox(0F, -1.2F, 0F, 11.2F, 1.2F, 11.6F),
                    PartPose.offset(-0.4F, -8F, -1.2F));

            PartDefinition band_front = head.addOrReplaceChild("band_front",
                    CubeListBuilder.create().texOffs(100, 68).addBox(0F, -1.4F, 0F, 10F, 1.4F, 1F),
                    PartPose.offset(0.2F, -7.8F, -1.5F));

            PartDefinition bang_0 = head.addOrReplaceChild("bang_0",
                    CubeListBuilder.create().texOffs(43, 86).addBox(0F, -1.8F, 0F, 1.5F, 1.8F, 1.3F),
                    PartPose.offset(-0.35F, -8.3F, -0.9F));

            PartDefinition bang_1 = head.addOrReplaceChild("bang_1",
                    CubeListBuilder.create().texOffs(122, 81).addBox(0F, -2.1F, 0F, 1.6F, 2.1F, 1.3F),
                    PartPose.offset(1.12F, -8F, -0.9F));

            PartDefinition bang_2 = head.addOrReplaceChild("bang_2",
                    CubeListBuilder.create().texOffs(194, 76).addBox(0F, -2.4F, 0F, 1.7F, 2.4F, 1.3F),
                    PartPose.offset(2.68F, -7.7F, -0.9F));

            PartDefinition bang_3 = head.addOrReplaceChild("bang_3",
                    CubeListBuilder.create().texOffs(124, 76).addBox(0F, -2.7F, 0F, 1.7F, 2.7F, 1.3F),
                    PartPose.offset(4.35F, -7.4F, -0.9F));

            PartDefinition bang_4 = head.addOrReplaceChild("bang_4",
                    CubeListBuilder.create().texOffs(204, 76).addBox(0F, -2.4F, 0F, 1.7F, 2.4F, 1.3F),
                    PartPose.offset(6.02F, -7.7F, -0.9F));

            PartDefinition bang_5 = head.addOrReplaceChild("bang_5",
                    CubeListBuilder.create().texOffs(132, 81).addBox(0F, -2.1F, 0F, 1.6F, 2.1F, 1.3F),
                    PartPose.offset(7.68F, -8F, -0.9F));

            PartDefinition bang_6 = head.addOrReplaceChild("bang_6",
                    CubeListBuilder.create().texOffs(53, 86).addBox(0F, -1.8F, 0F, 1.5F, 1.8F, 1.3F),
                    PartPose.offset(9.25F, -8.3F, -0.9F));

            PartDefinition blush_left = head.addOrReplaceChild("blush_left",
                    CubeListBuilder.create().texOffs(236, 95).addBox(0F, -1F, 0F, 1.4F, 1F, 1F),
                    PartPose.offset(9.1F, -1.8F, -0.3F));

            PartDefinition blush_right = head.addOrReplaceChild("blush_right",
                    CubeListBuilder.create().texOffs(244, 95).addBox(0F, -1F, 0F, 1.4F, 1F, 1F),
                    PartPose.offset(-0.1F, -1.8F, -0.3F));

            PartDefinition bow_knot_left = head.addOrReplaceChild("bow_knot_left",
                    CubeListBuilder.create().texOffs(222, 95).addBox(0F, -1.2F, 0F, 1F, 1.2F, 1.2F),
                    PartPose.offset(11.6F, -5.8F, 4.8F));

            PartDefinition bow_knot_right = head.addOrReplaceChild("bow_knot_right",
                    CubeListBuilder.create().texOffs(229, 95).addBox(0F, -1.2F, 0F, 1F, 1.2F, 1.2F),
                    PartPose.offset(-2.2F, -5.8F, 4.8F));

            PartDefinition bow_side_left = head.addOrReplaceChild("bow_side_left",
                    CubeListBuilder.create().texOffs(134, 68).addBox(0F, -2.6F, 0F, 1.6F, 2.6F, 3F),
                    PartPose.offset(11.1F, -5F, 3.8F));

            PartDefinition bow_side_right = head.addOrReplaceChild("bow_side_right",
                    CubeListBuilder.create().texOffs(147, 68).addBox(0F, -2.6F, 0F, 1.6F, 2.6F, 3F),
                    PartPose.offset(-2.3F, -5F, 3.8F));

            PartDefinition eye_hl2_left = head.addOrReplaceChild("eye_hl2_left",
                    CubeListBuilder.create().texOffs(106, 100).addBox(0F, -1F, 0F, 1F, 1F, 1F),
                    PartPose.offset(8.1F, -3.2F, -0.6F));

            PartDefinition eye_hl2_right = head.addOrReplaceChild("eye_hl2_right",
                    CubeListBuilder.create().texOffs(113, 100).addBox(0F, -1F, 0F, 1F, 1F, 1F),
                    PartPose.offset(1.5F, -3.2F, -0.6F));

            PartDefinition eye_hl_left = head.addOrReplaceChild("eye_hl_left",
                    CubeListBuilder.create().texOffs(36, 100).addBox(0F, -1F, 0F, 1.2F, 1F, 1F),
                    PartPose.offset(6.5F, -4.8F, -0.6F));

            PartDefinition eye_hl_right = head.addOrReplaceChild("eye_hl_right",
                    CubeListBuilder.create().texOffs(43, 100).addBox(0F, -1F, 0F, 1.2F, 1F, 1F),
                    PartPose.offset(2.7F, -4.8F, -0.6F));

            PartDefinition eye_lash_left = head.addOrReplaceChild("eye_lash_left",
                    CubeListBuilder.create().texOffs(63, 86).addBox(0F, -1F, 0F, 3.4F, 1F, 1F),
                    PartPose.offset(6F, -5.8F, -0.4F));

            PartDefinition eye_lash_right = head.addOrReplaceChild("eye_lash_right",
                    CubeListBuilder.create().texOffs(77, 86).addBox(0F, -1F, 0F, 3.4F, 1F, 1F),
                    PartPose.offset(1F, -5.8F, -0.4F));

            PartDefinition eye_left = head.addOrReplaceChild("eye_left",
                    CubeListBuilder.create().texOffs(198, 68).addBox(0F, -3.4F, 0F, 3F, 3.4F, 1F),
                    PartPose.offset(6.2F, -2.6F, -0.3F));

            PartDefinition eye_pupil_left = head.addOrReplaceChild("eye_pupil_left",
                    CubeListBuilder.create().texOffs(23, 86).addBox(0F, -2.2F, 0F, 1.8F, 2.2F, 1F),
                    PartPose.offset(6.8F, -2.9F, -0.5F));

            PartDefinition eye_pupil_right = head.addOrReplaceChild("eye_pupil_right",
                    CubeListBuilder.create().texOffs(33, 86).addBox(0F, -2.2F, 0F, 1.8F, 2.2F, 1F),
                    PartPose.offset(1.8F, -2.9F, -0.5F));

            PartDefinition eye_right = head.addOrReplaceChild("eye_right",
                    CubeListBuilder.create().texOffs(211, 68).addBox(0F, -3.4F, 0F, 3F, 3.4F, 1F),
                    PartPose.offset(1.2F, -2.6F, -0.3F));

            PartDefinition fin_a_left = head.addOrReplaceChild("fin_a_left",
                    CubeListBuilder.create().texOffs(1, 48).addBox(0F, -2.6F, 0F, 3.6F, 2.6F, 6.2F),
                    PartPose.offset(10.8F, -3.2F, 2.2F));

            PartDefinition fin_a_right = head.addOrReplaceChild("fin_a_right",
                    CubeListBuilder.create().texOffs(27, 48).addBox(0F, -2.6F, 0F, 3.6F, 2.6F, 6.2F),
                    PartPose.offset(-4F, -3.2F, 2.2F));

            PartDefinition fin_b_left = head.addOrReplaceChild("fin_b_left",
                    CubeListBuilder.create().texOffs(203, 57).addBox(0F, -1.6F, 0F, 2.6F, 1.6F, 4.6F),
                    PartPose.offset(11.4F, -4.6F, 2.8F));

            PartDefinition fin_b_right = head.addOrReplaceChild("fin_b_right",
                    CubeListBuilder.create().texOffs(222, 57).addBox(0F, -1.6F, 0F, 2.6F, 1.6F, 4.6F),
                    PartPose.offset(-3.6F, -4.6F, 2.8F));

            PartDefinition frill_back_0 = head.addOrReplaceChild("frill_back_0",
                    CubeListBuilder.create().texOffs(133, 75).addBox(0F, -1.6F, 0F, 2.2F, 1.6F, 1.6F),
                    PartPose.offset(-0.3F, -7.4F, 9.4F));

            PartDefinition frill_back_1 = head.addOrReplaceChild("frill_back_1",
                    CubeListBuilder.create().texOffs(145, 75).addBox(0F, -1.6F, 0F, 2.2F, 1.6F, 1.6F),
                    PartPose.offset(1.9F, -7.6F, 9.65F));

            PartDefinition frill_back_2 = head.addOrReplaceChild("frill_back_2",
                    CubeListBuilder.create().texOffs(157, 75).addBox(0F, -1.6F, 0F, 2.2F, 1.6F, 1.6F),
                    PartPose.offset(4.1F, -7.8F, 9.9F));

            PartDefinition frill_back_3 = head.addOrReplaceChild("frill_back_3",
                    CubeListBuilder.create().texOffs(169, 75).addBox(0F, -1.6F, 0F, 2.2F, 1.6F, 1.6F),
                    PartPose.offset(6.3F, -7.6F, 9.65F));

            PartDefinition frill_back_4 = head.addOrReplaceChild("frill_back_4",
                    CubeListBuilder.create().texOffs(181, 75).addBox(0F, -1.6F, 0F, 2.2F, 1.6F, 1.6F),
                    PartPose.offset(8.5F, -7.4F, 9.4F));

            PartDefinition frill_front_0 = head.addOrReplaceChild("frill_front_0",
                    CubeListBuilder.create().texOffs(141, 80).addBox(0F, -1.5F, 0F, 1.7F, 1.5F, 1.7F),
                    PartPose.offset(0.1F, -7F, -1.8F));

            PartDefinition frill_front_1 = head.addOrReplaceChild("frill_front_1",
                    CubeListBuilder.create().texOffs(152, 80).addBox(0F, -1.5F, 0F, 1.7F, 1.5F, 1.7F),
                    PartPose.offset(1.52F, -6.6F, -1.3F));

            PartDefinition frill_front_2 = head.addOrReplaceChild("frill_front_2",
                    CubeListBuilder.create().texOffs(163, 80).addBox(0F, -1.5F, 0F, 1.7F, 1.5F, 1.7F),
                    PartPose.offset(2.93F, -7F, -1.8F));

            PartDefinition frill_front_3 = head.addOrReplaceChild("frill_front_3",
                    CubeListBuilder.create().texOffs(174, 80).addBox(0F, -1.5F, 0F, 1.7F, 1.5F, 1.7F),
                    PartPose.offset(4.35F, -6.6F, -1.3F));

            PartDefinition frill_front_4 = head.addOrReplaceChild("frill_front_4",
                    CubeListBuilder.create().texOffs(185, 80).addBox(0F, -1.5F, 0F, 1.7F, 1.5F, 1.7F),
                    PartPose.offset(5.77F, -7F, -1.8F));

            PartDefinition frill_front_5 = head.addOrReplaceChild("frill_front_5",
                    CubeListBuilder.create().texOffs(196, 80).addBox(0F, -1.5F, 0F, 1.7F, 1.5F, 1.7F),
                    PartPose.offset(7.18F, -6.6F, -1.3F));

            PartDefinition frill_front_6 = head.addOrReplaceChild("frill_front_6",
                    CubeListBuilder.create().texOffs(207, 80).addBox(0F, -1.5F, 0F, 1.7F, 1.5F, 1.7F),
                    PartPose.offset(8.6F, -7F, -1.8F));

            PartDefinition frill_side_l_0 = head.addOrReplaceChild("frill_side_l_0",
                    CubeListBuilder.create().texOffs(214, 76).addBox(0F, -1.6F, 0F, 1.6F, 1.6F, 2F),
                    PartPose.offset(11.2F, -7F, 0.4F));

            PartDefinition frill_side_l_1 = head.addOrReplaceChild("frill_side_l_1",
                    CubeListBuilder.create().texOffs(236, 76).addBox(0F, -1.6F, 0F, 1.6F, 1.6F, 2F),
                    PartPose.offset(11.8F, -6.6F, 2F));

            PartDefinition frill_side_l_2 = head.addOrReplaceChild("frill_side_l_2",
                    CubeListBuilder.create().texOffs(12, 81).addBox(0F, -1.6F, 0F, 1.6F, 1.6F, 2F),
                    PartPose.offset(12.1F, -6.3F, 3.6F));

            PartDefinition frill_side_l_3 = head.addOrReplaceChild("frill_side_l_3",
                    CubeListBuilder.create().texOffs(34, 81).addBox(0F, -1.6F, 0F, 1.6F, 1.6F, 2F),
                    PartPose.offset(12.1F, -6.2F, 5.2F));

            PartDefinition frill_side_l_4 = head.addOrReplaceChild("frill_side_l_4",
                    CubeListBuilder.create().texOffs(56, 81).addBox(0F, -1.6F, 0F, 1.6F, 1.6F, 2F),
                    PartPose.offset(12.1F, -6.3F, 6.8F));

            PartDefinition frill_side_l_5 = head.addOrReplaceChild("frill_side_l_5",
                    CubeListBuilder.create().texOffs(78, 81).addBox(0F, -1.6F, 0F, 1.6F, 1.6F, 2F),
                    PartPose.offset(11.8F, -6.6F, 8.4F));

            PartDefinition frill_side_l_6 = head.addOrReplaceChild("frill_side_l_6",
                    CubeListBuilder.create().texOffs(100, 81).addBox(0F, -1.6F, 0F, 1.6F, 1.6F, 2F),
                    PartPose.offset(11.2F, -7F, 9.8F));

            PartDefinition frill_side_r_0 = head.addOrReplaceChild("frill_side_r_0",
                    CubeListBuilder.create().texOffs(225, 76).addBox(0F, -1.6F, 0F, 1.6F, 1.6F, 2F),
                    PartPose.offset(-2.4F, -7F, 0.4F));

            PartDefinition frill_side_r_1 = head.addOrReplaceChild("frill_side_r_1",
                    CubeListBuilder.create().texOffs(1, 81).addBox(0F, -1.6F, 0F, 1.6F, 1.6F, 2F),
                    PartPose.offset(-3F, -6.6F, 2F));

            PartDefinition frill_side_r_2 = head.addOrReplaceChild("frill_side_r_2",
                    CubeListBuilder.create().texOffs(23, 81).addBox(0F, -1.6F, 0F, 1.6F, 1.6F, 2F),
                    PartPose.offset(-3.3F, -6.3F, 3.6F));

            PartDefinition frill_side_r_3 = head.addOrReplaceChild("frill_side_r_3",
                    CubeListBuilder.create().texOffs(45, 81).addBox(0F, -1.6F, 0F, 1.6F, 1.6F, 2F),
                    PartPose.offset(-3.3F, -6.2F, 5.2F));

            PartDefinition frill_side_r_4 = head.addOrReplaceChild("frill_side_r_4",
                    CubeListBuilder.create().texOffs(67, 81).addBox(0F, -1.6F, 0F, 1.6F, 1.6F, 2F),
                    PartPose.offset(-3.3F, -6.3F, 6.8F));

            PartDefinition frill_side_r_5 = head.addOrReplaceChild("frill_side_r_5",
                    CubeListBuilder.create().texOffs(89, 81).addBox(0F, -1.6F, 0F, 1.6F, 1.6F, 2F),
                    PartPose.offset(-3F, -6.6F, 8.4F));

            PartDefinition frill_side_r_6 = head.addOrReplaceChild("frill_side_r_6",
                    CubeListBuilder.create().texOffs(111, 81).addBox(0F, -1.6F, 0F, 1.6F, 1.6F, 2F),
                    PartPose.offset(-2.4F, -7F, 9.8F));

            PartDefinition frill_top_0 = head.addOrReplaceChild("frill_top_0",
                    CubeListBuilder.create().texOffs(1, 76).addBox(0F, -1.8F, 0F, 2.2F, 1.8F, 2.2F),
                    PartPose.offset(-0.3F, -9.1F, -1F));

            PartDefinition frill_top_1 = head.addOrReplaceChild("frill_top_1",
                    CubeListBuilder.create().texOffs(14, 76).addBox(0F, -1.8F, 0F, 2.2F, 1.8F, 2.2F),
                    PartPose.offset(1.9F, -8.6F, -1F));

            PartDefinition frill_top_2 = head.addOrReplaceChild("frill_top_2",
                    CubeListBuilder.create().texOffs(27, 76).addBox(0F, -1.8F, 0F, 2.2F, 1.8F, 2.2F),
                    PartPose.offset(4.1F, -9.1F, -1F));

            PartDefinition frill_top_3 = head.addOrReplaceChild("frill_top_3",
                    CubeListBuilder.create().texOffs(40, 76).addBox(0F, -1.8F, 0F, 2.2F, 1.8F, 2.2F),
                    PartPose.offset(6.3F, -8.6F, -1F));

            PartDefinition frill_top_4 = head.addOrReplaceChild("frill_top_4",
                    CubeListBuilder.create().texOffs(53, 76).addBox(0F, -1.8F, 0F, 2.2F, 1.8F, 2.2F),
                    PartPose.offset(8.5F, -9.1F, -1F));

            PartDefinition hair_back = head.addOrReplaceChild("hair_back",
                    CubeListBuilder.create().texOffs(0, 0).addBox(0F, -9.6F, 0F, 12.8F, 9.6F, 7.8F),
                    PartPose.offset(-1.2F, 1F, 2.6F));

            PartDefinition hair_back2 = head.addOrReplaceChild("hair_back2",
                    CubeListBuilder.create().texOffs(156, 1).addBox(0F, -5.2F, 0F, 12F, 5.2F, 7.4F),
                    PartPose.offset(-0.8F, 6F, 2.8F));

            PartDefinition hair_back3 = head.addOrReplaceChild("hair_back3",
                    CubeListBuilder.create().texOffs(0, 20).addBox(0F, -4F, 0F, 10.8F, 4F, 6.6F),
                    PartPose.offset(-0.2F, 9.8F, 3.2F));

            PartDefinition hair_top = head.addOrReplaceChild("hair_top",
                    CubeListBuilder.create().texOffs(48, 20).addBox(0F, -1.8F, 0F, 11.6F, 1.8F, 10.6F),
                    PartPose.offset(-0.6F, -9F, -0.6F));

            PartDefinition hair_top2 = head.addOrReplaceChild("hair_top2",
                    CubeListBuilder.create().texOffs(1, 35).addBox(0F, -1.4F, 0F, 10.8F, 1.4F, 10.2F),
                    PartPose.offset(-0.2F, -7.8F, -0.4F));

            PartDefinition hair_wave_0 = head.addOrReplaceChild("hair_wave_0",
                    CubeListBuilder.create().texOffs(76, 47).addBox(0F, -3.6F, 0F, 1.7F, 3.6F, 5.8F),
                    PartPose.offset(-0.4F, 13.6F, 3.2F));

            PartDefinition hair_wave_1 = head.addOrReplaceChild("hair_wave_1",
                    CubeListBuilder.create().texOffs(95, 47).addBox(0F, -3.6F, 0F, 1.7F, 3.6F, 5.8F),
                    PartPose.offset(1.5F, 12.8F, 3.2F));

            PartDefinition hair_wave_2 = head.addOrReplaceChild("hair_wave_2",
                    CubeListBuilder.create().texOffs(114, 47).addBox(0F, -3.6F, 0F, 1.7F, 3.6F, 5.8F),
                    PartPose.offset(3.4F, 13.6F, 3.2F));

            PartDefinition hair_wave_3 = head.addOrReplaceChild("hair_wave_3",
                    CubeListBuilder.create().texOffs(133, 47).addBox(0F, -3.6F, 0F, 1.7F, 3.6F, 5.8F),
                    PartPose.offset(5.3F, 12.8F, 3.2F));

            PartDefinition hair_wave_4 = head.addOrReplaceChild("hair_wave_4",
                    CubeListBuilder.create().texOffs(152, 47).addBox(0F, -3.6F, 0F, 1.7F, 3.6F, 5.8F),
                    PartPose.offset(7.2F, 13.6F, 3.2F));

            PartDefinition hair_wave_5 = head.addOrReplaceChild("hair_wave_5",
                    CubeListBuilder.create().texOffs(171, 47).addBox(0F, -3.6F, 0F, 1.7F, 3.6F, 5.8F),
                    PartPose.offset(9.1F, 12.8F, 3.2F));

            PartDefinition head_core = head.addOrReplaceChild("head_core",
                    CubeListBuilder.create().texOffs(108, 0).addBox(0F, -8.6F, 0F, 9.2F, 8.6F, 8.6F),
                    PartPose.offset(0.6F, 1.4F, 0.6F));

            PartDefinition mouth = head.addOrReplaceChild("mouth",
                    CubeListBuilder.create().texOffs(120, 100).addBox(0F, -1F, 0F, 1F, 1F, 0.4F),
                    PartPose.offset(4.7F, -1F, -0.5F));

            PartDefinition neck = head.addOrReplaceChild("neck",
                    CubeListBuilder.create().texOffs(52, 47).addBox(0F, -2.2F, 0F, 4.4F, 2.2F, 4.6F),
                    PartPose.offset(3F, 3F, 2.6F));

            PartDefinition neck_bow = head.addOrReplaceChild("neck_bow",
                    CubeListBuilder.create().texOffs(91, 86).addBox(0F, -1.4F, 0F, 2.4F, 1.4F, 1F),
                    PartPose.offset(4F, 0F, 1.2F));

            PartDefinition sidelock_left = head.addOrReplaceChild("sidelock_left",
                    CubeListBuilder.create().texOffs(235, 47).addBox(0F, -6.6F, 0F, 1.4F, 6.6F, 2.6F),
                    PartPose.offset(9.8F, -0.2F, -0.4F));

            PartDefinition sidelock_right = head.addOrReplaceChild("sidelock_right",
                    CubeListBuilder.create().texOffs(0, 57).addBox(0F, -6.6F, 0F, 1.4F, 6.6F, 2.6F),
                    PartPose.offset(-0.8F, -0.2F, -0.4F));

            PartDefinition sidelock_tip_left = head.addOrReplaceChild("sidelock_tip_left",
                    CubeListBuilder.create().texOffs(224, 68).addBox(0F, -2.8F, 0F, 1.6F, 2.8F, 2.2F),
                    PartPose.offset(9.6F, 2.4F, -0.2F));

            PartDefinition sidelock_tip_right = head.addOrReplaceChild("sidelock_tip_right",
                    CubeListBuilder.create().texOffs(236, 68).addBox(0F, -2.8F, 0F, 1.6F, 2.8F, 2.2F),
                    PartPose.offset(-0.8F, 2.4F, -0.2F));

        PartDefinition leg_left = root.addOrReplaceChild("leg_left",
                CubeListBuilder.create().texOffs(210, 48).addBox(0F, -6F, 0F, 2.2F, 6F, 2.2F),
                PartPose.offset(0.9F, 24F, -1.4F));

            PartDefinition shoe_left = leg_left.addOrReplaceChild("shoe_left",
                    CubeListBuilder.create().texOffs(112, 58).addBox(0F, -1.7F, 0F, 2.8F, 1.7F, 4.3F),
                    PartPose.offset(-0.3F, 0F, -1.2F));

            PartDefinition shoe_strap_left = leg_left.addOrReplaceChild("shoe_strap_left",
                    CubeListBuilder.create().texOffs(218, 80).addBox(0F, -1F, 0F, 2.6F, 1F, 1.6F),
                    PartPose.offset(-0.2F, -1.5F, 0.2F));

        PartDefinition leg_right = root.addOrReplaceChild("leg_right",
                CubeListBuilder.create().texOffs(223, 48).addBox(0F, -6F, 0F, 2.2F, 6F, 2.2F),
                PartPose.offset(-3.1F, 24F, -1.4F));

            PartDefinition shoe_right = leg_right.addOrReplaceChild("shoe_right",
                    CubeListBuilder.create().texOffs(131, 58).addBox(0F, -1.7F, 0F, 2.8F, 1.7F, 4.3F),
                    PartPose.offset(-0.3F, 0F, -1.2F));

            PartDefinition shoe_strap_right = leg_right.addOrReplaceChild("shoe_strap_right",
                    CubeListBuilder.create().texOffs(231, 80).addBox(0F, -1F, 0F, 2.6F, 1F, 1.6F),
                    PartPose.offset(-0.2F, -1.5F, 0.2F));

        PartDefinition torso = root.addOrReplaceChild("torso",
                CubeListBuilder.create().texOffs(209, 1).addBox(0F, -5.4F, 0F, 8.4F, 5.4F, 6.4F),
                PartPose.offset(-4.2F, 14.2F, -3.2F));

            PartDefinition apron_bib = torso.addOrReplaceChild("apron_bib",
                    CubeListBuilder.create().texOffs(29, 68).addBox(0F, -3.6F, 0F, 4.8F, 3.6F, 1F),
                    PartPose.offset(1.8F, -1.6F, -1.3F));

            PartDefinition apron_frill_b_0 = torso.addOrReplaceChild("apron_frill_b_0",
                    CubeListBuilder.create().texOffs(1, 100).addBox(0F, -1F, 0F, 1.2F, 1F, 1F),
                    PartPose.offset(1F, 2F, -1.7F));

            PartDefinition apron_frill_b_1 = torso.addOrReplaceChild("apron_frill_b_1",
                    CubeListBuilder.create().texOffs(8, 100).addBox(0F, -1F, 0F, 1.2F, 1F, 1F),
                    PartPose.offset(2.3F, 2F, -1.7F));

            PartDefinition apron_frill_b_2 = torso.addOrReplaceChild("apron_frill_b_2",
                    CubeListBuilder.create().texOffs(15, 100).addBox(0F, -1F, 0F, 1.2F, 1F, 1F),
                    PartPose.offset(3.6F, 2F, -1.7F));

            PartDefinition apron_frill_b_3 = torso.addOrReplaceChild("apron_frill_b_3",
                    CubeListBuilder.create().texOffs(22, 100).addBox(0F, -1F, 0F, 1.2F, 1F, 1F),
                    PartPose.offset(4.9F, 2F, -1.7F));

            PartDefinition apron_frill_b_4 = torso.addOrReplaceChild("apron_frill_b_4",
                    CubeListBuilder.create().texOffs(29, 100).addBox(0F, -1F, 0F, 1.2F, 1F, 1F),
                    PartPose.offset(6.2F, 2F, -1.7F));

            PartDefinition apron_frill_l_0 = torso.addOrReplaceChild("apron_frill_l_0",
                    CubeListBuilder.create().texOffs(50, 100).addBox(0F, -1F, 0F, 1F, 1F, 1F),
                    PartPose.offset(0.8F, 1.8F, -1.7F));

            PartDefinition apron_frill_l_1 = torso.addOrReplaceChild("apron_frill_l_1",
                    CubeListBuilder.create().texOffs(64, 100).addBox(0F, -1F, 0F, 1F, 1F, 1F),
                    PartPose.offset(0.8F, 0.9F, -1.7F));

            PartDefinition apron_frill_l_2 = torso.addOrReplaceChild("apron_frill_l_2",
                    CubeListBuilder.create().texOffs(78, 100).addBox(0F, -1F, 0F, 1F, 1F, 1F),
                    PartPose.offset(0.8F, 0F, -1.7F));

            PartDefinition apron_frill_l_3 = torso.addOrReplaceChild("apron_frill_l_3",
                    CubeListBuilder.create().texOffs(92, 100).addBox(0F, -1F, 0F, 1F, 1F, 1F),
                    PartPose.offset(0.8F, -0.9F, -1.7F));

            PartDefinition apron_frill_r_0 = torso.addOrReplaceChild("apron_frill_r_0",
                    CubeListBuilder.create().texOffs(57, 100).addBox(0F, -1F, 0F, 1F, 1F, 1F),
                    PartPose.offset(7F, 1.8F, -1.7F));

            PartDefinition apron_frill_r_1 = torso.addOrReplaceChild("apron_frill_r_1",
                    CubeListBuilder.create().texOffs(71, 100).addBox(0F, -1F, 0F, 1F, 1F, 1F),
                    PartPose.offset(7F, 0.9F, -1.7F));

            PartDefinition apron_frill_r_2 = torso.addOrReplaceChild("apron_frill_r_2",
                    CubeListBuilder.create().texOffs(85, 100).addBox(0F, -1F, 0F, 1F, 1F, 1F),
                    PartPose.offset(7F, 0F, -1.7F));

            PartDefinition apron_frill_r_3 = torso.addOrReplaceChild("apron_frill_r_3",
                    CubeListBuilder.create().texOffs(99, 100).addBox(0F, -1F, 0F, 1F, 1F, 1F),
                    PartPose.offset(7F, -0.9F, -1.7F));

            PartDefinition apron_skirt = torso.addOrReplaceChild("apron_skirt",
                    CubeListBuilder.create().texOffs(150, 58).addBox(0F, -3.4F, 0F, 6F, 3.4F, 1F),
                    PartPose.offset(1.2F, 1.6F, -1.6F));

            PartDefinition apron_strap_left = torso.addOrReplaceChild("apron_strap_left",
                    CubeListBuilder.create().texOffs(206, 95).addBox(0F, -1F, 0F, 1.4F, 1F, 1.2F),
                    PartPose.offset(5.1F, -4.8F, -0.8F));

            PartDefinition apron_strap_right = torso.addOrReplaceChild("apron_strap_right",
                    CubeListBuilder.create().texOffs(214, 95).addBox(0F, -1F, 0F, 1.4F, 1F, 1.2F),
                    PartPose.offset(1.9F, -4.8F, -0.8F));

            PartDefinition collar = torso.addOrReplaceChild("collar",
                    CubeListBuilder.create().texOffs(94, 76).addBox(0F, -1F, 0F, 5.2F, 1F, 1.4F),
                    PartPose.offset(1.6F, -5.1F, -0.4F));

            PartDefinition skirt1_left = torso.addOrReplaceChild("skirt1_left",
                    CubeListBuilder.create().texOffs(134, 35).addBox(0F, -1.6F, 0F, 5.4F, 1.6F, 8.2F),
                    PartPose.offset(-1.2F, 1.4F, -1F));

            PartDefinition skirt1_pleat_b_0 = torso.addOrReplaceChild("skirt1_pleat_b_0",
                    CubeListBuilder.create().texOffs(129, 95).addBox(0F, -1F, 0F, 2.5F, 1F, 1F),
                    PartPose.offset(-1.1F, 1.6F, 7.2F));

            PartDefinition skirt1_pleat_b_1 = torso.addOrReplaceChild("skirt1_pleat_b_1",
                    CubeListBuilder.create().texOffs(151, 95).addBox(0F, -1F, 0F, 2.5F, 1F, 1F),
                    PartPose.offset(1.7F, 1.6F, 7.2F));

            PartDefinition skirt1_pleat_b_2 = torso.addOrReplaceChild("skirt1_pleat_b_2",
                    CubeListBuilder.create().texOffs(173, 95).addBox(0F, -1F, 0F, 2.5F, 1F, 1F),
                    PartPose.offset(4.5F, 1.6F, 7.2F));

            PartDefinition skirt1_pleat_b_3 = torso.addOrReplaceChild("skirt1_pleat_b_3",
                    CubeListBuilder.create().texOffs(195, 95).addBox(0F, -1F, 0F, 2.5F, 1F, 1F),
                    PartPose.offset(7.3F, 1.6F, 7.2F));

            PartDefinition skirt1_pleat_f_0 = torso.addOrReplaceChild("skirt1_pleat_f_0",
                    CubeListBuilder.create().texOffs(118, 95).addBox(0F, -1F, 0F, 2.5F, 1F, 1F),
                    PartPose.offset(-1.1F, 1.6F, -1.2F));

            PartDefinition skirt1_pleat_f_1 = torso.addOrReplaceChild("skirt1_pleat_f_1",
                    CubeListBuilder.create().texOffs(140, 95).addBox(0F, -1F, 0F, 2.5F, 1F, 1F),
                    PartPose.offset(1.7F, 1.6F, -1.2F));

            PartDefinition skirt1_pleat_f_2 = torso.addOrReplaceChild("skirt1_pleat_f_2",
                    CubeListBuilder.create().texOffs(162, 95).addBox(0F, -1F, 0F, 2.5F, 1F, 1F),
                    PartPose.offset(4.5F, 1.6F, -1.2F));

            PartDefinition skirt1_pleat_f_3 = torso.addOrReplaceChild("skirt1_pleat_f_3",
                    CubeListBuilder.create().texOffs(184, 95).addBox(0F, -1F, 0F, 2.5F, 1F, 1F),
                    PartPose.offset(7.3F, 1.6F, -1.2F));

            PartDefinition skirt1_right = torso.addOrReplaceChild("skirt1_right",
                    CubeListBuilder.create().texOffs(168, 35).addBox(0F, -1.6F, 0F, 5.4F, 1.6F, 8.2F),
                    PartPose.offset(4.2F, 1.4F, -1F));

            PartDefinition skirt2_left = torso.addOrReplaceChild("skirt2_left",
                    CubeListBuilder.create().texOffs(56, 34).addBox(0F, -2.2F, 0F, 6.2F, 2.2F, 9.5F),
                    PartPose.offset(-2F, 3.4F, -1.6F));

            PartDefinition skirt2_pleat_b_0 = torso.addOrReplaceChild("skirt2_pleat_b_0",
                    CubeListBuilder.create().texOffs(112, 90).addBox(0F, -1.2F, 0F, 2.4F, 1.2F, 1F),
                    PartPose.offset(-2.1F, 3.6F, 7.9F));

            PartDefinition skirt2_pleat_b_1 = torso.addOrReplaceChild("skirt2_pleat_b_1",
                    CubeListBuilder.create().texOffs(134, 90).addBox(0F, -1.2F, 0F, 2.4F, 1.2F, 1F),
                    PartPose.offset(0.5F, 3.6F, 7.9F));

            PartDefinition skirt2_pleat_b_2 = torso.addOrReplaceChild("skirt2_pleat_b_2",
                    CubeListBuilder.create().texOffs(156, 90).addBox(0F, -1.2F, 0F, 2.4F, 1.2F, 1F),
                    PartPose.offset(3.1F, 3.6F, 7.9F));

            PartDefinition skirt2_pleat_b_3 = torso.addOrReplaceChild("skirt2_pleat_b_3",
                    CubeListBuilder.create().texOffs(178, 90).addBox(0F, -1.2F, 0F, 2.4F, 1.2F, 1F),
                    PartPose.offset(5.7F, 3.6F, 7.9F));

            PartDefinition skirt2_pleat_b_4 = torso.addOrReplaceChild("skirt2_pleat_b_4",
                    CubeListBuilder.create().texOffs(200, 90).addBox(0F, -1.2F, 0F, 2.4F, 1.2F, 1F),
                    PartPose.offset(8.3F, 3.6F, 7.9F));

            PartDefinition skirt2_pleat_f_0 = torso.addOrReplaceChild("skirt2_pleat_f_0",
                    CubeListBuilder.create().texOffs(101, 90).addBox(0F, -1.2F, 0F, 2.4F, 1.2F, 1F),
                    PartPose.offset(-2.1F, 3.6F, -1.9F));

            PartDefinition skirt2_pleat_f_1 = torso.addOrReplaceChild("skirt2_pleat_f_1",
                    CubeListBuilder.create().texOffs(123, 90).addBox(0F, -1.2F, 0F, 2.4F, 1.2F, 1F),
                    PartPose.offset(0.5F, 3.6F, -1.9F));

            PartDefinition skirt2_pleat_f_2 = torso.addOrReplaceChild("skirt2_pleat_f_2",
                    CubeListBuilder.create().texOffs(145, 90).addBox(0F, -1.2F, 0F, 2.4F, 1.2F, 1F),
                    PartPose.offset(3.1F, 3.6F, -1.9F));

            PartDefinition skirt2_pleat_f_3 = torso.addOrReplaceChild("skirt2_pleat_f_3",
                    CubeListBuilder.create().texOffs(167, 90).addBox(0F, -1.2F, 0F, 2.4F, 1.2F, 1F),
                    PartPose.offset(5.7F, 3.6F, -1.9F));

            PartDefinition skirt2_pleat_f_4 = torso.addOrReplaceChild("skirt2_pleat_f_4",
                    CubeListBuilder.create().texOffs(189, 90).addBox(0F, -1.2F, 0F, 2.4F, 1.2F, 1F),
                    PartPose.offset(8.3F, 3.6F, -1.9F));

            PartDefinition skirt2_right = torso.addOrReplaceChild("skirt2_right",
                    CubeListBuilder.create().texOffs(94, 34).addBox(0F, -2.2F, 0F, 6.2F, 2.2F, 9.5F),
                    PartPose.offset(4.2F, 3.4F, -1.6F));

            PartDefinition skirt3_frill_b_0 = torso.addOrReplaceChild("skirt3_frill_b_0",
                    CubeListBuilder.create().texOffs(113, 86).addBox(0F, -1.3F, 0F, 2.4F, 1.3F, 1F),
                    PartPose.offset(-3.3F, 6.9F, 8.3F));

            PartDefinition skirt3_frill_b_1 = torso.addOrReplaceChild("skirt3_frill_b_1",
                    CubeListBuilder.create().texOffs(135, 86).addBox(0F, -1.3F, 0F, 2.4F, 1.3F, 1F),
                    PartPose.offset(-0.7F, 6.9F, 8.3F));

            PartDefinition skirt3_frill_b_2 = torso.addOrReplaceChild("skirt3_frill_b_2",
                    CubeListBuilder.create().texOffs(157, 86).addBox(0F, -1.3F, 0F, 2.4F, 1.3F, 1F),
                    PartPose.offset(1.9F, 6.9F, 8.3F));

            PartDefinition skirt3_frill_b_3 = torso.addOrReplaceChild("skirt3_frill_b_3",
                    CubeListBuilder.create().texOffs(179, 86).addBox(0F, -1.3F, 0F, 2.4F, 1.3F, 1F),
                    PartPose.offset(4.5F, 6.9F, 8.3F));

            PartDefinition skirt3_frill_b_4 = torso.addOrReplaceChild("skirt3_frill_b_4",
                    CubeListBuilder.create().texOffs(201, 86).addBox(0F, -1.3F, 0F, 2.4F, 1.3F, 1F),
                    PartPose.offset(7.1F, 6.9F, 8.3F));

            PartDefinition skirt3_frill_b_5 = torso.addOrReplaceChild("skirt3_frill_b_5",
                    CubeListBuilder.create().texOffs(223, 86).addBox(0F, -1.3F, 0F, 2.4F, 1.3F, 1F),
                    PartPose.offset(9.7F, 6.9F, 8.3F));

            PartDefinition skirt3_frill_f_0 = torso.addOrReplaceChild("skirt3_frill_f_0",
                    CubeListBuilder.create().texOffs(102, 86).addBox(0F, -1.3F, 0F, 2.4F, 1.3F, 1F),
                    PartPose.offset(-3.3F, 6.9F, -2.7F));

            PartDefinition skirt3_frill_f_1 = torso.addOrReplaceChild("skirt3_frill_f_1",
                    CubeListBuilder.create().texOffs(124, 86).addBox(0F, -1.3F, 0F, 2.4F, 1.3F, 1F),
                    PartPose.offset(-0.7F, 6.9F, -2.7F));

            PartDefinition skirt3_frill_f_2 = torso.addOrReplaceChild("skirt3_frill_f_2",
                    CubeListBuilder.create().texOffs(146, 86).addBox(0F, -1.3F, 0F, 2.4F, 1.3F, 1F),
                    PartPose.offset(1.9F, 6.9F, -2.7F));

            PartDefinition skirt3_frill_f_3 = torso.addOrReplaceChild("skirt3_frill_f_3",
                    CubeListBuilder.create().texOffs(168, 86).addBox(0F, -1.3F, 0F, 2.4F, 1.3F, 1F),
                    PartPose.offset(4.5F, 6.9F, -2.7F));

            PartDefinition skirt3_frill_f_4 = torso.addOrReplaceChild("skirt3_frill_f_4",
                    CubeListBuilder.create().texOffs(190, 86).addBox(0F, -1.3F, 0F, 2.4F, 1.3F, 1F),
                    PartPose.offset(7.1F, 6.9F, -2.7F));

            PartDefinition skirt3_frill_f_5 = torso.addOrReplaceChild("skirt3_frill_f_5",
                    CubeListBuilder.create().texOffs(212, 86).addBox(0F, -1.3F, 0F, 2.4F, 1.3F, 1F),
                    PartPose.offset(9.7F, 6.9F, -2.7F));

            PartDefinition skirt3_frill_l_0 = torso.addOrReplaceChild("skirt3_frill_l_0",
                    CubeListBuilder.create().texOffs(219, 90).addBox(0F, -1.3F, 0F, 1F, 1.3F, 2.2F),
                    PartPose.offset(-3.5F, 6.9F, -1.6F));

            PartDefinition skirt3_frill_l_1 = torso.addOrReplaceChild("skirt3_frill_l_1",
                    CubeListBuilder.create().texOffs(237, 90).addBox(0F, -1.3F, 0F, 1F, 1.3F, 2.2F),
                    PartPose.offset(-3.5F, 6.9F, 1F));

            PartDefinition skirt3_frill_l_2 = torso.addOrReplaceChild("skirt3_frill_l_2",
                    CubeListBuilder.create().texOffs(10, 95).addBox(0F, -1.3F, 0F, 1F, 1.3F, 2.2F),
                    PartPose.offset(-3.5F, 6.9F, 3.6F));

            PartDefinition skirt3_frill_l_3 = torso.addOrReplaceChild("skirt3_frill_l_3",
                    CubeListBuilder.create().texOffs(28, 95).addBox(0F, -1.3F, 0F, 1F, 1.3F, 2.2F),
                    PartPose.offset(-3.5F, 6.9F, 6.2F));

            PartDefinition skirt3_frill_r_0 = torso.addOrReplaceChild("skirt3_frill_r_0",
                    CubeListBuilder.create().texOffs(228, 90).addBox(0F, -1.3F, 0F, 1F, 1.3F, 2.2F),
                    PartPose.offset(11.1F, 6.9F, -1.6F));

            PartDefinition skirt3_frill_r_1 = torso.addOrReplaceChild("skirt3_frill_r_1",
                    CubeListBuilder.create().texOffs(1, 95).addBox(0F, -1.3F, 0F, 1F, 1.3F, 2.2F),
                    PartPose.offset(11.1F, 6.9F, 1F));

            PartDefinition skirt3_frill_r_2 = torso.addOrReplaceChild("skirt3_frill_r_2",
                    CubeListBuilder.create().texOffs(19, 95).addBox(0F, -1.3F, 0F, 1F, 1.3F, 2.2F),
                    PartPose.offset(11.1F, 6.9F, 3.6F));

            PartDefinition skirt3_frill_r_3 = torso.addOrReplaceChild("skirt3_frill_r_3",
                    CubeListBuilder.create().texOffs(37, 95).addBox(0F, -1.3F, 0F, 1F, 1.3F, 2.2F),
                    PartPose.offset(11.1F, 6.9F, 6.2F));

            PartDefinition skirt3_left = torso.addOrReplaceChild("skirt3_left",
                    CubeListBuilder.create().texOffs(106, 20).addBox(0F, -2.6F, 0F, 7F, 2.6F, 10.5F),
                    PartPose.offset(-2.8F, 5.6F, -2.2F));

            PartDefinition skirt3_pleat_0 = torso.addOrReplaceChild("skirt3_pleat_0",
                    CubeListBuilder.create().texOffs(234, 86).addBox(0F, -1.4F, 0F, 2.2F, 1.4F, 1F),
                    PartPose.offset(-3F, 5.8F, -2.5F));

            PartDefinition skirt3_pleat_1 = torso.addOrReplaceChild("skirt3_pleat_1",
                    CubeListBuilder.create().texOffs(1, 90).addBox(0F, -1.4F, 0F, 2.2F, 1.4F, 1F),
                    PartPose.offset(-0.6F, 5.8F, -2.5F));

            PartDefinition skirt3_pleat_2 = torso.addOrReplaceChild("skirt3_pleat_2",
                    CubeListBuilder.create().texOffs(21, 90).addBox(0F, -1.4F, 0F, 2.2F, 1.4F, 1F),
                    PartPose.offset(1.8F, 5.8F, -2.5F));

            PartDefinition skirt3_pleat_3 = torso.addOrReplaceChild("skirt3_pleat_3",
                    CubeListBuilder.create().texOffs(41, 90).addBox(0F, -1.4F, 0F, 2.2F, 1.4F, 1F),
                    PartPose.offset(4.2F, 5.8F, -2.5F));

            PartDefinition skirt3_pleat_4 = torso.addOrReplaceChild("skirt3_pleat_4",
                    CubeListBuilder.create().texOffs(61, 90).addBox(0F, -1.4F, 0F, 2.2F, 1.4F, 1F),
                    PartPose.offset(6.6F, 5.8F, -2.5F));

            PartDefinition skirt3_pleat_5 = torso.addOrReplaceChild("skirt3_pleat_5",
                    CubeListBuilder.create().texOffs(81, 90).addBox(0F, -1.4F, 0F, 2.2F, 1.4F, 1F),
                    PartPose.offset(9F, 5.8F, -2.5F));

            PartDefinition skirt3_pleat_b_0 = torso.addOrReplaceChild("skirt3_pleat_b_0",
                    CubeListBuilder.create().texOffs(244, 86).addBox(0F, -1.4F, 0F, 2.2F, 1.4F, 1F),
                    PartPose.offset(-3F, 5.8F, 8.3F));

            PartDefinition skirt3_pleat_b_1 = torso.addOrReplaceChild("skirt3_pleat_b_1",
                    CubeListBuilder.create().texOffs(11, 90).addBox(0F, -1.4F, 0F, 2.2F, 1.4F, 1F),
                    PartPose.offset(-0.6F, 5.8F, 8.3F));

            PartDefinition skirt3_pleat_b_2 = torso.addOrReplaceChild("skirt3_pleat_b_2",
                    CubeListBuilder.create().texOffs(31, 90).addBox(0F, -1.4F, 0F, 2.2F, 1.4F, 1F),
                    PartPose.offset(1.8F, 5.8F, 8.3F));

            PartDefinition skirt3_pleat_b_3 = torso.addOrReplaceChild("skirt3_pleat_b_3",
                    CubeListBuilder.create().texOffs(51, 90).addBox(0F, -1.4F, 0F, 2.2F, 1.4F, 1F),
                    PartPose.offset(4.2F, 5.8F, 8.3F));

            PartDefinition skirt3_pleat_b_4 = torso.addOrReplaceChild("skirt3_pleat_b_4",
                    CubeListBuilder.create().texOffs(71, 90).addBox(0F, -1.4F, 0F, 2.2F, 1.4F, 1F),
                    PartPose.offset(6.6F, 5.8F, 8.3F));

            PartDefinition skirt3_pleat_b_5 = torso.addOrReplaceChild("skirt3_pleat_b_5",
                    CubeListBuilder.create().texOffs(91, 90).addBox(0F, -1.4F, 0F, 2.2F, 1.4F, 1F),
                    PartPose.offset(9F, 5.8F, 8.3F));

            PartDefinition skirt3_pleat_l_0 = torso.addOrReplaceChild("skirt3_pleat_l_0",
                    CubeListBuilder.create().texOffs(46, 95).addBox(0F, -1.4F, 0F, 1F, 1.4F, 2F),
                    PartPose.offset(-3.2F, 5.8F, -1.8F));

            PartDefinition skirt3_pleat_l_1 = torso.addOrReplaceChild("skirt3_pleat_l_1",
                    CubeListBuilder.create().texOffs(64, 95).addBox(0F, -1.4F, 0F, 1F, 1.4F, 2F),
                    PartPose.offset(-3.2F, 5.8F, 0.8F));

            PartDefinition skirt3_pleat_l_2 = torso.addOrReplaceChild("skirt3_pleat_l_2",
                    CubeListBuilder.create().texOffs(82, 95).addBox(0F, -1.4F, 0F, 1F, 1.4F, 2F),
                    PartPose.offset(-3.2F, 5.8F, 3.4F));

            PartDefinition skirt3_pleat_l_3 = torso.addOrReplaceChild("skirt3_pleat_l_3",
                    CubeListBuilder.create().texOffs(100, 95).addBox(0F, -1.4F, 0F, 1F, 1.4F, 2F),
                    PartPose.offset(-3.2F, 5.8F, 6F));

            PartDefinition skirt3_pleat_r_0 = torso.addOrReplaceChild("skirt3_pleat_r_0",
                    CubeListBuilder.create().texOffs(55, 95).addBox(0F, -1.4F, 0F, 1F, 1.4F, 2F),
                    PartPose.offset(11F, 5.8F, -1.8F));

            PartDefinition skirt3_pleat_r_1 = torso.addOrReplaceChild("skirt3_pleat_r_1",
                    CubeListBuilder.create().texOffs(73, 95).addBox(0F, -1.4F, 0F, 1F, 1.4F, 2F),
                    PartPose.offset(11F, 5.8F, 0.8F));

            PartDefinition skirt3_pleat_r_2 = torso.addOrReplaceChild("skirt3_pleat_r_2",
                    CubeListBuilder.create().texOffs(91, 95).addBox(0F, -1.4F, 0F, 1F, 1.4F, 2F),
                    PartPose.offset(11F, 5.8F, 3.4F));

            PartDefinition skirt3_pleat_r_3 = torso.addOrReplaceChild("skirt3_pleat_r_3",
                    CubeListBuilder.create().texOffs(109, 95).addBox(0F, -1.4F, 0F, 1F, 1.4F, 2F),
                    PartPose.offset(11F, 5.8F, 6F));

            PartDefinition skirt3_right = torso.addOrReplaceChild("skirt3_right",
                    CubeListBuilder.create().texOffs(150, 20).addBox(0F, -2.6F, 0F, 7F, 2.6F, 10.5F),
                    PartPose.offset(4.2F, 5.6F, -2.2F));

            PartDefinition tail0_left = torso.addOrReplaceChild("tail0_left",
                    CubeListBuilder.create().texOffs(160, 68).addBox(0F, -1F, 0F, 2.6F, 1F, 4.4F),
                    PartPose.offset(9.2F, -1.8F, 6.2F));

            PartDefinition tail0_right = torso.addOrReplaceChild("tail0_right",
                    CubeListBuilder.create().texOffs(179, 68).addBox(0F, -1F, 0F, 2.6F, 1F, 4.4F),
                    PartPose.offset(-3.4F, -1.8F, 6.2F));

            PartDefinition tail1_left = torso.addOrReplaceChild("tail1_left",
                    CubeListBuilder.create().texOffs(172, 58).addBox(0F, -2.4F, 0F, 2.4F, 2.4F, 3.4F),
                    PartPose.offset(9F, 1.4F, 5.8F));

            PartDefinition tail1_right = torso.addOrReplaceChild("tail1_right",
                    CubeListBuilder.create().texOffs(188, 58).addBox(0F, -2.4F, 0F, 2.4F, 2.4F, 3.4F),
                    PartPose.offset(-3F, 1.4F, 5.8F));

            PartDefinition tail2_left = torso.addOrReplaceChild("tail2_left",
                    CubeListBuilder.create().texOffs(44, 58).addBox(0F, -3F, 0F, 2.2F, 3F, 3.2F),
                    PartPose.offset(8.6F, 4.4F, 5.4F));

            PartDefinition tail2_right = torso.addOrReplaceChild("tail2_right",
                    CubeListBuilder.create().texOffs(59, 58).addBox(0F, -3F, 0F, 2.2F, 3F, 3.2F),
                    PartPose.offset(-2.4F, 4.4F, 5.4F));

            PartDefinition tail3_left = torso.addOrReplaceChild("tail3_left",
                    CubeListBuilder.create().texOffs(71, 67).addBox(0F, -3F, 0F, 2F, 3F, 2.8F),
                    PartPose.offset(8.2F, 7.2F, 5F));

            PartDefinition tail3_right = torso.addOrReplaceChild("tail3_right",
                    CubeListBuilder.create().texOffs(85, 67).addBox(0F, -3F, 0F, 2F, 3F, 2.8F),
                    PartPose.offset(-1.8F, 7.2F, 5F));

            PartDefinition tail_tip_left = torso.addOrReplaceChild("tail_tip_left",
                    CubeListBuilder.create().texOffs(74, 58).addBox(0F, -1.8F, 0F, 3.4F, 1.8F, 3.4F),
                    PartPose.offset(7.6F, 8.4F, 6.2F));

            PartDefinition tail_tip_right = torso.addOrReplaceChild("tail_tip_right",
                    CubeListBuilder.create().texOffs(93, 58).addBox(0F, -1.8F, 0F, 3.4F, 1.8F, 3.4F),
                    PartPose.offset(-2.6F, 8.4F, 6.2F));

            PartDefinition whale_fluke = torso.addOrReplaceChild("whale_fluke",
                    CubeListBuilder.create().texOffs(201, 34).addBox(0F, -1.6F, 0F, 8.8F, 1.6F, 4.6F),
                    PartPose.offset(-0.2F, 4.8F, 14.8F));

            PartDefinition whale_root = torso.addOrReplaceChild("whale_root",
                    CubeListBuilder.create().texOffs(191, 48).addBox(0F, -2.6F, 0F, 2.4F, 2.6F, 5.2F),
                    PartPose.offset(3F, 5.2F, 7.6F));

            PartDefinition whale_tail_left = torso.addOrReplaceChild("whale_tail_left",
                    CubeListBuilder.create().texOffs(1, 68).addBox(0F, -3.2F, 0F, 1.4F, 3.2F, 4.2F),
                    PartPose.offset(4.7F, 4.4F, 11.6F));

            PartDefinition whale_tail_right = torso.addOrReplaceChild("whale_tail_right",
                    CubeListBuilder.create().texOffs(15, 68).addBox(0F, -3.2F, 0F, 1.4F, 3.2F, 4.2F),
                    PartPose.offset(2.3F, 4.4F, 11.6F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart arm_left;
    private final ModelPart arm_right;
    private final ModelPart leg_left;
    private final ModelPart leg_right;
    private final ModelPart shoe_left;
    private final ModelPart shoe_right;

    public DeepSeekModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.arm_left = root.getChild("arm_left");
        this.arm_right = root.getChild("arm_right");
        this.leg_left = root.getChild("leg_left");
        this.leg_right = root.getChild("leg_right");
        this.shoe_left = this.leg_left.getChild("shoe_left");
        this.shoe_right = this.leg_right.getChild("shoe_right");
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

        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;

        float swing = Mth.cos(limbSwing * 0.6662F) * 0.8F * limbSwingAmount;

        this.leg_left.xRot = swing;
        this.leg_right.xRot = -swing;
        this.shoe_left.xRot = swing;
        this.shoe_right.xRot = -swing;

        this.arm_left.xRot = -swing * 0.7F;
        this.arm_right.xRot = swing * 0.7F;
    }
}
