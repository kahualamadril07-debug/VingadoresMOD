package com.fiskmods.heroes.client.model.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelSuitFabricator (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (128x64 fiel). */
public class ModelSuitFabricator {
   private final ModelPart shape1;

   public ModelSuitFabricator(ModelPart root) {
      this.shape1 = root.getChild("shape1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      var shape1 = root.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(0, 0).addBox(-8.5F, -2.0F, -8.0F, 17, 2, 32), PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape14 = shape1.addOrReplaceChild("shape14", CubeListBuilder.create().texOffs(36, 44).addBox(-5.5F, -12.0F, 0.0F, 11, 12, 2), PartPose.offsetAndRotation(0.0F, -2.0F, 22.0F, 0.0F, 0.0F, 0.0F));
            var shape15 = shape14.addOrReplaceChild("shape15", CubeListBuilder.create().texOffs(12, 28).addBox(-4.0F, 0.0F, 0.0F, 4, 2, 2), PartPose.offsetAndRotation(-5.5F, -12.0F, -0.02F, 0.0F, 0.0F, -0.7330383F));
               var shape16 = shape15.addOrReplaceChild("shape16", CubeListBuilder.create().texOffs(62, 44).addBox(0.0F, 0.0F, 0.01F, 3, 10, 2), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7330383F));
            var shape17 = shape14.addOrReplaceChild("shape17", CubeListBuilder.create().mirror().texOffs(12, 28).addBox(0.0F, 0.0F, 0.0F, 4, 2, 2), PartPose.offsetAndRotation(5.5F, -12.0F, -0.02F, 0.0F, 0.0F, 0.7330383F));
               var shape18 = shape17.addOrReplaceChild("shape18", CubeListBuilder.create().mirror().texOffs(62, 44).addBox(-3.0F, 0.0F, 0.01F, 3, 10, 2), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7330383F));
         var shape9 = shape1.addOrReplaceChild("shape9", CubeListBuilder.create().texOffs(0, 44).addBox(-5.5F, -12.0F, 0.0F, 11, 12, 2), PartPose.offsetAndRotation(0.0F, -2.0F, -8.0F, 0.0F, 0.0F, 0.0F));
            var shape10 = shape9.addOrReplaceChild("shape10", CubeListBuilder.create().texOffs(0, 28).addBox(-4.0F, 0.0F, 0.0F, 4, 2, 2), PartPose.offsetAndRotation(-5.5F, -12.0F, 0.02F, 0.0F, 0.0F, -0.7330383F));
               var shape11 = shape10.addOrReplaceChild("shape11", CubeListBuilder.create().texOffs(26, 44).addBox(0.0F, 0.0F, -0.01F, 3, 10, 2), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7330383F));
            var shape12 = shape9.addOrReplaceChild("shape12", CubeListBuilder.create().mirror().texOffs(0, 28).addBox(0.0F, 0.0F, 0.0F, 4, 2, 2), PartPose.offsetAndRotation(5.5F, -12.0F, 0.02F, 0.0F, 0.0F, 0.7330383F));
               var shape13 = shape12.addOrReplaceChild("shape13", CubeListBuilder.create().mirror().texOffs(26, 44).addBox(-3.0F, 0.0F, -0.01F, 3, 10, 2), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7330383F));
         var shape2 = shape1.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(-28, 0).addBox(-4.5F, 0.0F, 0.0F, 9, 0, 28), PartPose.offsetAndRotation(0.0F, -13.38F, -6.0F, 0.0F, 0.0F, 0.0F));
            var shape3 = shape2.addOrReplaceChild("shape3", CubeListBuilder.create().texOffs(-10, 0).addBox(-4.0F, 0.0F, 0.0F, 4, 0, 28), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5857325F));
               var shape4 = shape3.addOrReplaceChild("shape4", CubeListBuilder.create().texOffs(0, 6).addBox(0.0F, 0.0F, 0.0F, 0, 10, 28), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5857325F));
               var shape5 = shape3.addOrReplaceChild("shape5", CubeListBuilder.create().texOffs(56, 6).addBox(0.0F, 0.0F, 0.0F, 0, 10, 28), PartPose.offsetAndRotation(-3.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5857325F));
            var shape6 = shape2.addOrReplaceChild("shape6", CubeListBuilder.create().mirror().texOffs(-10, 0).addBox(0.0F, 0.0F, 0.0F, 4, 0, 28), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5857325F));
               var shape7 = shape6.addOrReplaceChild("shape7", CubeListBuilder.create().mirror().texOffs(0, 6).addBox(0.0F, 0.0F, 0.0F, 0, 10, 28), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5857325F));
               var shape8 = shape6.addOrReplaceChild("shape8", CubeListBuilder.create().mirror().texOffs(56, 6).addBox(0.0F, 0.0F, 0.0F, 0, 10, 28), PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5857325F));
         var shape19 = shape1.addOrReplaceChild("shape19", CubeListBuilder.create().texOffs(38, 0).addBox(-7.0F, 0.0F, -6.0F, 14, 0, 28), PartPose.offsetAndRotation(0.0F, -4.7F, 0.0F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 128, 64);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.shape1.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
