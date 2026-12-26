package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelBoStaff (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (16x16 fiel). */
public class ModelBoStaff {
   public final ModelPart shape1;
   public final ModelPart shape2;
   public final ModelPart shape3;

   public ModelBoStaff(ModelPart root) {
      this.shape1 = root.getChild("shape1");
      this.shape2 = root.getChild("shape2");
      this.shape3 = root.getChild("shape3");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var shape1 = meshRoot.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, 0.0F, -0.5F, 1, 8, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      var shape2 = meshRoot.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(4, 0).addBox(-0.5F, 0.0F, -0.5F, 1, 8, 1), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      var shape3 = meshRoot.addOrReplaceChild("shape3", CubeListBuilder.create().texOffs(8, 0).addBox(-0.5F, 0.0F, -0.5F, 1, 8, 1), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 16, 16);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color, float f) {
      this.shape2.y = com.fiskmods.heroes.util.FiskMath.lerp(0.5F, 8.0F, f);
      this.shape3.y = com.fiskmods.heroes.util.FiskMath.lerp(1.0F, 16.0F, f);
      poseStack.pushPose();
      poseStack.translate(this.shape2.x / 16.0F, this.shape2.y / 16.0F, this.shape2.z / 16.0F);
      poseStack.scale(0.85F, 1.0F, 0.85F);
      poseStack.translate(-this.shape2.x / 16.0F, -this.shape2.y / 16.0F, -this.shape2.z / 16.0F);
      this.shape2.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
      poseStack.pushPose();
      poseStack.translate(this.shape3.x / 16.0F, this.shape3.y / 16.0F, this.shape3.z / 16.0F);
      poseStack.scale(0.7F, 1.0F, 0.7F);
      poseStack.translate(-this.shape3.x / 16.0F, -this.shape3.y / 16.0F, -this.shape3.z / 16.0F);
      this.shape3.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
      this.shape1.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
