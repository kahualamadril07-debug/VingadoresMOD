package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelGrenade (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (8x8 fiel). */
public class ModelGrenade {
   public final ModelPart bb_main;

   public ModelGrenade(ModelPart root) {
      this.bb_main = root.getChild("bb_main");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var bb_main = meshRoot.addOrReplaceChild("bb_main", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         bb_main.addOrReplaceChild("bb_main$g0", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -3.0F, -0.5F, 1, 3, 1), PartPose.ZERO);
         bb_main.addOrReplaceChild("bb_main$g1", CubeListBuilder.create().texOffs(0, 4).addBox(-0.5039F, -1.8F, -0.5039F, 1, 2, 1, new CubeDeformation(0.1F)), PartPose.ZERO);
         var cube_r1 = bb_main.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(2, 1).addBox(-0.5F, 0.0F, 0.0F, 1, 0, 2), PartPose.offsetAndRotation(0.0F, -3.3834F, 0.6725F, -1.3963F, 0.0F, 0.0F));
         var cube_r2 = bb_main.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(2, 0).addBox(-0.5F, 0.0F, 0.0F, 1, 0, 1), PartPose.offsetAndRotation(0.0F, -3.0F, -0.25F, 0.3927F, 0.0F, 0.0F));
         var cube_r3 = bb_main.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(0, 4).addBox(-0.5F, -0.8F, -0.5F, 1, 2, 1, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, -3.1416F));
      return LayerDefinition.create(mesh, 8, 8);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.bb_main.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
