package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelSwordSheath (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (64x64 fiel). */
public class ModelSwordSheath {
   public final ModelPart leftSheath1;
   public final ModelPart rightSheath1;
   public final ModelPart main;

   public ModelSwordSheath(ModelPart root) {
      this.leftSheath1 = root.getChild("leftSheath1");
      this.rightSheath1 = root.getChild("rightSheath1");
      this.main = root.getChild("main");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var leftSheath1 = meshRoot.addOrReplaceChild("leftSheath1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -11.0F, -0.5F, 2, 36, 1), PartPose.offsetAndRotation(1.0F, 4.0F, 2.5F, 0.0F, 0.0F, (float) (Math.PI / 6)));
         var leftSheath2 = leftSheath1.addOrReplaceChild("leftSheath2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.1F, -11.0F, -0.5F, 2, 36, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      var rightSheath1 = meshRoot.addOrReplaceChild("rightSheath1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -11.0F, -0.5F, 2, 36, 1), PartPose.offsetAndRotation(-1.0F, 4.0F, 2.5F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
         var rightSheath2 = rightSheath1.addOrReplaceChild("rightSheath2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.1F, -11.0F, -0.5F, 2, 36, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      var main = meshRoot.addOrReplaceChild("main", CubeListBuilder.create().texOffs(6, 0).addBox(-1.5F, -2.0F, 0.0F, 3, 4, 1), PartPose.offsetAndRotation(0.0F, 4.0F, 2.0F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 64, 64);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.main.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.pushPose();
      poseStack.translate(this.rightSheath1.x / 16.0F, this.rightSheath1.y / 16.0F, this.rightSheath1.z / 16.0F);
      poseStack.scale(0.6F, 0.6F, 0.6F);
      poseStack.translate(-this.rightSheath1.x / 16.0F, -this.rightSheath1.y / 16.0F, -this.rightSheath1.z / 16.0F);
      this.rightSheath1.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
      poseStack.pushPose();
      poseStack.translate(this.leftSheath1.x / 16.0F, this.leftSheath1.y / 16.0F, this.leftSheath1.z / 16.0F);
      poseStack.scale(0.6F, 0.6F, 0.6F);
      poseStack.translate(-this.leftSheath1.x / 16.0F, -this.leftSheath1.y / 16.0F, -this.leftSheath1.z / 16.0F);
      this.leftSheath1.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
   }
}
