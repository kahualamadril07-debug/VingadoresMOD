package com.fiskmods.heroes.client.model.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelBulletPress (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (128x128 fiel). */
public class ModelBulletPress {
   private final ModelPart top;
   private final ModelPart block;

   public ModelBulletPress(ModelPart root) {
      this.top = root.getChild("block").getChild("top");
      this.block = root.getChild("block");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      var block = root.addOrReplaceChild("block", CubeListBuilder.create().texOffs(36, 58), PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         block.addOrReplaceChild("block$g0", CubeListBuilder.create().texOffs(36, 58).addBox(-6.5F, -19.0F, 3.5F, 4, 7, 4), PartPose.ZERO);
         block.addOrReplaceChild("block$g1", CubeListBuilder.create().texOffs(0, 0).addBox(2.5F, -19.0F, 3.5F, 4, 7, 4).addBox(-8.0F, -12.0F, -8.0F, 16, 12, 16), PartPose.ZERO);
         var top = block.addOrReplaceChild("top", CubeListBuilder.create().texOffs(52, 62), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            top.addOrReplaceChild("top$g0", CubeListBuilder.create().texOffs(52, 62).addBox(2.5F, -30.0F, 3.5F, 4, 2, 4), PartPose.ZERO);
            top.addOrReplaceChild("top$g1", CubeListBuilder.create().texOffs(18, 61).addBox(-6.5F, -30.0F, 3.5F, 4, 2, 4), PartPose.ZERO);
            top.addOrReplaceChild("top$g2", CubeListBuilder.create().texOffs(0, 28).addBox(-7.0F, -35.0F, -7.0F, 14, 5, 15), PartPose.ZERO);
            top.addOrReplaceChild("top$g3", CubeListBuilder.create().texOffs(28, 49).addBox(-5.0F, -29.0F, -5.5F, 10, 2, 7), PartPose.ZERO);
            top.addOrReplaceChild("top$g4", CubeListBuilder.create().texOffs(48, 0).addBox(-6.5F, -30.0F, -6.0F, 13, 1, 8), PartPose.ZERO);
            top.addOrReplaceChild("top$g5", CubeListBuilder.create().texOffs(43, 33).addBox(-6.0F, -28.0F, 4.0F, 3, 6, 3), PartPose.ZERO);
            top.addOrReplaceChild("top$g6", CubeListBuilder.create().texOffs(0, 28).addBox(3.0F, -28.0F, 4.0F, 3, 6, 3), PartPose.ZERO);
            var topScrews = top.addOrReplaceChild("topScrews", CubeListBuilder.create().texOffs(8, 11), PartPose.offsetAndRotation(0.0F, -17.0F, -2.0F, 0.0F, 1.5708F, 0.0F));
               topScrews.addOrReplaceChild("topScrews$g0", CubeListBuilder.create().texOffs(8, 11).addBox(-3.75F, -12.75F, 5.25F, 1, 1, 1), PartPose.ZERO);
               topScrews.addOrReplaceChild("topScrews$g1", CubeListBuilder.create().texOffs(12, 0).addBox(2.75F, -12.75F, 5.25F, 1, 1, 1), PartPose.ZERO);
               topScrews.addOrReplaceChild("topScrews$g2", CubeListBuilder.create().texOffs(12, 2).addBox(2.75F, -12.75F, -6.25F, 1, 1, 1), PartPose.ZERO);
               topScrews.addOrReplaceChild("topScrews$g3", CubeListBuilder.create().texOffs(11, 12).addBox(-3.75F, -12.75F, -6.25F, 1, 1, 1), PartPose.ZERO);
         var bench = block.addOrReplaceChild("bench", CubeListBuilder.create().texOffs(4, 11), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, -1.5708F, 0.0F));
            bench.addOrReplaceChild("bench$g0", CubeListBuilder.create().texOffs(4, 11).addBox(2.75F, -13.25F, -7.25F, 1, 1, 1), PartPose.ZERO);
            bench.addOrReplaceChild("bench$g1", CubeListBuilder.create().texOffs(0, 11).addBox(2.75F, -13.25F, 6.25F, 1, 1, 1), PartPose.ZERO);
            bench.addOrReplaceChild("bench$g2", CubeListBuilder.create().texOffs(0, 2).addBox(-3.75F, -13.25F, 6.25F, 1, 1, 1), PartPose.ZERO);
            bench.addOrReplaceChild("bench$g3", CubeListBuilder.create().texOffs(0, 0).addBox(-3.75F, -13.25F, -7.25F, 1, 1, 1), PartPose.ZERO);
            bench.addOrReplaceChild("bench$g4", CubeListBuilder.create().texOffs(0, 61).addBox(-3.5F, -17.0F, 3.75F, 7, 4, 2), PartPose.ZERO);
            bench.addOrReplaceChild("bench$g5", CubeListBuilder.create().texOffs(48, 9).addBox(-3.5F, -17.0F, -5.75F, 7, 4, 2), PartPose.ZERO);
            bench.addOrReplaceChild("bench$g6", CubeListBuilder.create().texOffs(57, 53).addBox(-3.5F, -17.0F, -2.5F, 7, 4, 5), PartPose.ZERO);
            bench.addOrReplaceChild("bench$g7", CubeListBuilder.create().texOffs(0, 48).addBox(-4.0F, -18.0F, -6.0F, 8, 1, 12), PartPose.ZERO);
            bench.addOrReplaceChild("bench$g8", CubeListBuilder.create().texOffs(43, 33).addBox(-4.0F, -13.0F, -7.5F, 8, 1, 15), PartPose.ZERO);
            bench.addOrReplaceChild("bench$g9", CubeListBuilder.create().texOffs(43, 28).addBox(-2.5F, -20.0F, -1.5F, 5, 2, 3), PartPose.ZERO);
            bench.addOrReplaceChild("bench$g10", CubeListBuilder.create().texOffs(58, 22).addBox(-1.0F, -19.0F, -3.0F, 2, 2, 6), PartPose.ZERO);
      return LayerDefinition.create(mesh, 128, 128);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color, float t) {
      this.top.y = 3.0F + t * 4.5F;
      this.block.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
