package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelKatana (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (32x32 fiel). */
public class ModelKatana {
   public final ModelPart sword;

   public ModelKatana(ModelPart root) {
      this.sword = root.getChild("sword");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var sword = meshRoot.addOrReplaceChild("sword", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 0, 0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var hilt = sword.addOrReplaceChild("hilt", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, 0.0F, -1.0F, 1, 13, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var guard = hilt.addOrReplaceChild("guard", CubeListBuilder.create().texOffs(6, 0).addBox(-2.5F, 0.0F, -3.0F, 5, 0, 6), PartPose.offsetAndRotation(0.0F, -0.01F, 0.0F, 0.0F, 0.0F, 0.0F));
         var blade1 = sword.addOrReplaceChild("blade1", CubeListBuilder.create().texOffs(6, 23).addBox(0.0F, -7.0F, -1.0F, 0, 7, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.3F, 0.0F, 0.0F, 0.0F));
            var blade2 = blade1.addOrReplaceChild("blade2", CubeListBuilder.create().texOffs(0, 15).addBox(-0.25F, -7.0F, -0.42F, 1, 7, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, (float) Math.PI, 0.0F));
            var blade4 = blade1.addOrReplaceChild("blade4", CubeListBuilder.create().texOffs(6, 18).addBox(0.0F, -5.0F, 0.0F, 0, 5, 1), PartPose.offsetAndRotation(0.0F, -7.0F, -1.0F, (float) (-Math.PI / 180.0), 0.0F, 0.0F));
               var blade6 = blade4.addOrReplaceChild("blade6", CubeListBuilder.create().texOffs(8, 22).addBox(-0.25F, -5.0F, -0.08F, 1, 5, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F));
               var blade5 = blade4.addOrReplaceChild("blade5", CubeListBuilder.create().texOffs(8, 22).addBox(-0.25F, -5.0F, -0.42F, 1, 5, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, (float) Math.PI, 0.0F));
               var blade7 = blade4.addOrReplaceChild("blade7", CubeListBuilder.create().texOffs(6, 13).addBox(0.0F, -5.0F, 0.0F, 0, 5, 1), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, (float) (-Math.PI / 180.0), 0.0F, 0.0F));
                  var blade9 = blade7.addOrReplaceChild("blade9", CubeListBuilder.create().texOffs(8, 16).addBox(-0.25F, -5.0F, -0.08F, 1, 5, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F));
                  var blade8 = blade7.addOrReplaceChild("blade8", CubeListBuilder.create().texOffs(8, 16).addBox(-0.25F, -5.0F, -0.42F, 1, 5, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, (float) Math.PI, 0.0F));
                  var blade10 = blade7.addOrReplaceChild("blade10", CubeListBuilder.create().texOffs(6, 8).addBox(0.0F, -5.0F, 0.0F, 0, 5, 1), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, -0.034906585F, 0.0F, 0.0F));
                     var blade13 = blade10.addOrReplaceChild("blade13", CubeListBuilder.create().texOffs(6, 3).addBox(0.0F, -5.0F, 0.0F, 0, 5, 1), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, -0.05235988F, 0.0F, 0.0F));
                        var blade16 = blade13.addOrReplaceChild("blade16", CubeListBuilder.create().texOffs(6, 2).addBox(0.0F, -1.0F, 0.0F, 0, 1, 1), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, -0.05235988F, 0.0F, 0.0F));
                           var blade20 = blade16.addOrReplaceChild("blade20", CubeListBuilder.create().texOffs(8, 0).addBox(-0.25F, -3.0F, -0.42F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, (float) Math.PI, 0.0F));
                           var blade21 = blade16.addOrReplaceChild("blade21", CubeListBuilder.create().texOffs(8, 0).addBox(-0.25F, -3.0F, -0.08F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F));
                           var blade17 = blade16.addOrReplaceChild("blade17", CubeListBuilder.create().texOffs(6, 0).addBox(0.0F, -2.0F, 0.0F, 0, 2, 1), PartPose.offsetAndRotation(0.01F, -1.0F, 0.0F, (float) (-Math.PI / 18), 0.0F, 0.0F));
                              var blade18 = blade17.addOrReplaceChild("blade18", CubeListBuilder.create().texOffs(6, -1).addBox(0.0F, -1.0F, 0.0F, 0, 1, 1), PartPose.offsetAndRotation(0.01F, -2.0F, 0.0F, -0.43633232F, 0.0F, 0.0F));
                                 var blade19 = blade18.addOrReplaceChild("blade19", CubeListBuilder.create().texOffs(4, -1).addBox(0.0F, 0.0F, 0.0F, 0, 2, 1), PartPose.offsetAndRotation(0.01F, -1.0F, 0.0F, 0.61086524F, 0.0F, 0.0F));
                        var blade15 = blade13.addOrReplaceChild("blade15", CubeListBuilder.create().texOffs(8, 4).addBox(-0.25F, -5.0F, -0.08F, 1, 5, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F));
                        var blade14 = blade13.addOrReplaceChild("blade14", CubeListBuilder.create().texOffs(8, 4).addBox(-0.25F, -5.0F, -0.42F, 1, 5, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, (float) Math.PI, 0.0F));
                     var blade12 = blade10.addOrReplaceChild("blade12", CubeListBuilder.create().texOffs(8, 10).addBox(-0.25F, -5.0F, -0.08F, 1, 5, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F));
                     var blade11 = blade10.addOrReplaceChild("blade11", CubeListBuilder.create().texOffs(8, 10).addBox(-0.25F, -5.0F, -0.42F, 1, 5, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, (float) Math.PI, 0.0F));
            var blade3 = blade1.addOrReplaceChild("blade3", CubeListBuilder.create().texOffs(0, 15).addBox(-0.25F, -7.0F, -0.08F, 1, 7, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 32, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.sword.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
