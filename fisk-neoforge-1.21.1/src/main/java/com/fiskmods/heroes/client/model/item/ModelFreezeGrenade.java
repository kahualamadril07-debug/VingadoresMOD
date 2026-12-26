package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelFreezeGrenade (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (64x32 fiel). */
public class ModelFreezeGrenade {
   public final ModelPart shape1;

   public ModelFreezeGrenade(ModelPart root) {
      this.shape1 = root.getChild("shape1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var shape1 = meshRoot.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, 0.0F, -1.5F, 3, 8, 3), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape2 = shape1.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(0, 11).addBox(-0.8F, -5.5F, -1.0F, 1, 12, 2), PartPose.offsetAndRotation(-1.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape3 = shape2.addOrReplaceChild("shape3", CubeListBuilder.create().texOffs(6, 11).addBox(-1.0F, -3.0F, -0.5F, 1, 6, 1), PartPose.offsetAndRotation(-0.5F, -0.5F, 0.0F, 0.0F, 0.0F, 0.0F));
               var shape5 = shape3.addOrReplaceChild("shape5", CubeListBuilder.create().texOffs(9, 0).addBox(0.0F, 0.0F, -1.0F, 1, 1, 2), PartPose.offsetAndRotation(-1.0F, 3.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 4)));
               var shape4 = shape3.addOrReplaceChild("shape4", CubeListBuilder.create().texOffs(9, 0).addBox(0.0F, -1.0F, -1.0F, 1, 1, 2), PartPose.offsetAndRotation(-1.0F, -3.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4)));
         var shape11 = shape1.addOrReplaceChild("shape11", CubeListBuilder.create().texOffs(0, 25).addBox(0.0F, 0.0F, -1.0F, 2, 3, 2), PartPose.offsetAndRotation(0.0F, -0.4F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape10 = shape1.addOrReplaceChild("shape10", CubeListBuilder.create().texOffs(6, 18).addBox(-1.0F, 0.0F, -2.0F, 2, 3, 4), PartPose.offsetAndRotation(0.0F, -0.4F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape6 = shape1.addOrReplaceChild("shape6", CubeListBuilder.create().texOffs(12, 4).addBox(-1.0F, -3.0F, -1.0F, 2, 3, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape7 = shape6.addOrReplaceChild("shape7", CubeListBuilder.create().texOffs(12, 0).addBox(-1.5F, -0.5F, -1.5F, 3, 1, 3), PartPose.offsetAndRotation(0.0F, -1.2F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape8 = shape6.addOrReplaceChild("shape8", CubeListBuilder.create().texOffs(10, 9).addBox(-1.5F, -3.0F, -1.5F, 3, 3, 3), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
               var shape9 = shape8.addOrReplaceChild("shape9", CubeListBuilder.create().texOffs(10, 15).addBox(-1.0F, -1.0F, -1.0F, 2, 1, 2), PartPose.offsetAndRotation(0.0F, -2.7F, 0.0F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 64, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.shape1.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
