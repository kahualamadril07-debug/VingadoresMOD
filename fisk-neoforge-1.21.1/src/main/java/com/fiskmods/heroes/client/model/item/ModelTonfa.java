package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelTonfa (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (32x16 fiel). */
public class ModelTonfa {
   public final ModelPart handle;

   public ModelTonfa(ModelPart root) {
      this.handle = root.getChild("handle");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var handle = meshRoot.addOrReplaceChild("handle", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -3.0F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var stick = handle.addOrReplaceChild("stick", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, 0.0F, -7.5F, 1, 1, 11), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 32, 16);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.handle.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
