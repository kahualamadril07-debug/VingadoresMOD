package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Port fiel de ModelSmokePellet (1.7.10): pelotas de fumaça da flecha smoke_bomb.
 * NOTA (1.21.1): ModelRenderer vira ModelPart via LayerDefinition (64x32 fiel);
 * o render() original fixava 0.0625F.
 */
public class ModelSmokePellet {
   private final ModelPart shape1;

   public ModelSmokePellet(ModelPart root) {
      this.shape1 = root.getChild("shape1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      var shape1 = root.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(0, 4).addBox(-2.0F, -2.0F, -2.0F, 4, 4, 4), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape4 = shape1.addOrReplaceChild("shape4", CubeListBuilder.create().texOffs(8, 0).addBox(-1.5F, -1.5F, -2.5F, 3, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 2), 0.0F));
         var shape3 = shape1.addOrReplaceChild("shape3", CubeListBuilder.create().texOffs(24, 0).addBox(-1.5F, -1.5F, -2.5F, 3, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 2), 0.0F));
         var shape7 = shape1.addOrReplaceChild("shape7", CubeListBuilder.create().texOffs(20, 4).addBox(-1.5F, -1.5F, -2.5F, 3, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, (float) (Math.PI / 2), 0.0F, 0.0F));
         var shape6 = shape1.addOrReplaceChild("shape6", CubeListBuilder.create().texOffs(12, 4).addBox(-1.5F, -1.5F, -2.5F, 3, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, (float) (-Math.PI / 2), 0.0F, 0.0F));
         var shape2 = shape1.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.5F, -2.5F, 3, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape5 = shape1.addOrReplaceChild("shape5", CubeListBuilder.create().texOffs(16, 0).addBox(-1.5F, -1.5F, -2.5F, 3, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, (float) Math.PI, 0.0F));
      return LayerDefinition.create(mesh, 64, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      poseStack.pushPose();
      poseStack.scale(0.0625F, 0.0625F, 0.0625F);
      this.shape1.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
   }
}
