package com.fiskmods.heroes.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Port fiel de ModelBulletCasing (1.7.10): cápsula de bala (caixa 1x1x2).
 * NOTA (1.21.1): ModelRenderer vira ModelPart via LayerDefinition (8x4 fiel);
 * o root é assado direto do LayerDefinition (uso só pela partícula de cápsula).
 */
public class ModelBulletCasing {
   private final ModelPart shape1;

   public ModelBulletCasing(ModelPart root) {
      this.shape1 = root.getChild("shape1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition part = mesh.getRoot()
         .addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -0.5F, -1.0F, 1, 1, 2), PartPose.ZERO);
      return LayerDefinition.create(mesh, 8, 4);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.shape1.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
