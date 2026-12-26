package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelChokuto (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (32x32 fiel). */
public class ModelChokuto {
   public final ModelPart sword;

   public ModelChokuto(ModelPart root) {
      this.sword = root.getChild("sword");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var sword = meshRoot.addOrReplaceChild("sword", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 0, 0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var blade1 = sword.addOrReplaceChild("blade1", CubeListBuilder.create().texOffs(6, -1).addBox(0.0F, -29.0F, -1.0F, 0, 29, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.3F, 0.0F, 0.0F, 0.0F));
            var blade4 = blade1.addOrReplaceChild("blade4", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -1.0F, 0.0F, 0, 1, 1), PartPose.offsetAndRotation(0.01F, -29.0F, -1.0F, -0.65798914F, 0.0F, 0.0F));
               var blade5 = blade4.addOrReplaceChild("blade5", CubeListBuilder.create().texOffs(0, -1).addBox(0.0F, -1.0F, 0.0F, 0, 1, 1), PartPose.offsetAndRotation(0.0F, -0.5F, 0.0F, 0.0F, 0.0F, 0.0F));
                  var blade6 = blade5.addOrReplaceChild("blade6", CubeListBuilder.create().texOffs(4, -1).addBox(0.0F, 0.0F, 0.0F, 0, 2, 1), PartPose.offsetAndRotation(0.01F, -1.0F, 0.0F, 0.65798914F, 0.0F, 0.0F));
            var blade3 = blade1.addOrReplaceChild("blade3", CubeListBuilder.create().texOffs(8, 0).addBox(-0.25F, -29.5F, -0.08F, 1, 30, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var blade2 = blade1.addOrReplaceChild("blade2", CubeListBuilder.create().texOffs(8, 0).addBox(-0.25F, -29.5F, -0.42F, 1, 30, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, (float) Math.PI, 0.0F));
         var hilt = sword.addOrReplaceChild("hilt", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, 0.0F, -1.0F, 1, 13, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var guard = hilt.addOrReplaceChild("guard", CubeListBuilder.create().texOffs(6, 0).addBox(-2.5F, 0.0F, -3.0F, 5, 0, 6), PartPose.offsetAndRotation(0.0F, -0.01F, 0.0F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 32, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.sword.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
