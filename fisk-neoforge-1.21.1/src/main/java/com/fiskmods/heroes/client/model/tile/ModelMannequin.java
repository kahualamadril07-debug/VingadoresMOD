package com.fiskmods.heroes.client.model.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Port fiel de ModelMannequin (1.7.10): ModelBiped do manequim da vitrine.
 * NOTA (1.21.1): ModelBiped vira ModelPart plano via LayerDefinition; os
 * parametros do original (expand do headwear, mirror das pecas direitas e
 * altura da textura 32/64) viram parametros de createBodyLayer.
 */
public class ModelMannequin {
   private final ModelPart body;
   private final ModelPart body2;
   private final ModelPart head;
   private final ModelPart headwear;
   private final ModelPart rightArm;
   private final ModelPart leftArm;
   private final ModelPart rightLeg;
   private final ModelPart leftLeg;

   public ModelMannequin(ModelPart root) {
      this.body = root.getChild("body");
      this.body2 = root.getChild("body2");
      this.head = root.getChild("head");
      this.headwear = root.getChild("headwear");
      this.rightArm = root.getChild("rightArm");
      this.leftArm = root.getChild("leftArm");
      this.rightLeg = root.getChild("rightLeg");
      this.leftLeg = root.getChild("leftLeg");
   }

   public static LayerDefinition createBodyLayer(float headwearExpand, boolean mirror) {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, 0.0F, -1.0F, 10, 16, 1), PartPose.ZERO);
      root.addOrReplaceChild("body2", CubeListBuilder.create().texOffs(24, 0).addBox(-3.0F, -6.0F, -1.0F, 6, 6, 1), PartPose.ZERO);
      root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8), PartPose.ZERO);
      root.addOrReplaceChild("headwear", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(headwearExpand)), PartPose.ZERO);
      root.addOrReplaceChild("rightArm", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4), PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      if (mirror) {
         root.addOrReplaceChild("leftArm", CubeListBuilder.create().mirror().texOffs(40, 16).addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4), PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         root.addOrReplaceChild("leftLeg", CubeListBuilder.create().mirror().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4), PartPose.offsetAndRotation(1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      } else {
         root.addOrReplaceChild("leftArm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4), PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         root.addOrReplaceChild("leftLeg", CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4), PartPose.offsetAndRotation(1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      }

      root.addOrReplaceChild("rightLeg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4), PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 64, mirror ? 32 : 64);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.body.render(poseStack, consumer, packedLight, packedOverlay, color);
      this.body2.render(poseStack, consumer, packedLight, packedOverlay, color);
      this.head.render(poseStack, consumer, packedLight, packedOverlay, color);
      this.headwear.render(poseStack, consumer, packedLight, packedOverlay, color);
      this.rightArm.render(poseStack, consumer, packedLight, packedOverlay, color);
      this.leftArm.render(poseStack, consumer, packedLight, packedOverlay, color);
      this.rightLeg.render(poseStack, consumer, packedLight, packedOverlay, color);
      this.leftLeg.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
