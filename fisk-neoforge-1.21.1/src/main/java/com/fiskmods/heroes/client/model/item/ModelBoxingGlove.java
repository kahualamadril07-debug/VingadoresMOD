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
 * Port fiel de ModelBoxingGlove (1.7.10): luva de boxe da flecha boxing_glove.
 * NOTA (1.21.1): ModelRenderer vira ModelPart via LayerDefinition (64x32 fiel,
 * hierarquia de partes preservada); o render() original fixava 0.0625F.
 */
public class ModelBoxingGlove {
   private final ModelPart shape1;

   public ModelBoxingGlove(ModelPart root) {
      this.shape1 = root.getChild("shape1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      var shape1 = root.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(50, 9).addBox(-1.5F, -3.0F, -2.0F, 3, 3, 4), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape2 = shape1.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(46, 0).addBox(-2.0F, -4.0F, -2.5F, 4, 4, 5), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape6 = shape2.addOrReplaceChild("shape6", CubeListBuilder.create().texOffs(46, 9).addBox(-1.0F, -2.0F, -1.0F, 2, 2, 2), PartPose.offsetAndRotation(-1.0F, 0.0F, -1.5F, (float) (Math.PI * 2.0 / 9.0), (float) (Math.PI / 9), (float) (-Math.PI / 9)));
               var shape7 = shape6.addOrReplaceChild("shape7", CubeListBuilder.create().texOffs(43, 0).addBox(-1.0F, -3.0F, 0.0F, 2, 3, 2), PartPose.offsetAndRotation(0.0F, -2.0F, -1.0F, (float) (-Math.PI / 4), 0.0F, 0.0F));
            var shape3 = shape2.addOrReplaceChild("shape3", CubeListBuilder.create().texOffs(50, 16).addBox(-2.0F, -2.0F, -2.5F, 2, 2, 5), PartPose.offsetAndRotation(2.0F, -4.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI * 2.0 / 9.0)));
               var shape4 = shape3.addOrReplaceChild("shape4", CubeListBuilder.create().texOffs(43, 13).addBox(-1.0F, -2.0F, -2.5F, 1, 2, 5), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 4)));
                  var shape5 = shape4.addOrReplaceChild("shape5", CubeListBuilder.create().texOffs(50, 23).addBox(-2.0F, -2.0F, -2.5F, 2, 2, 5), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, -0.80285144F));
      return LayerDefinition.create(mesh, 64, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      poseStack.pushPose();
      poseStack.scale(0.0625F, 0.0625F, 0.0625F);
      this.shape1.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
   }
}
