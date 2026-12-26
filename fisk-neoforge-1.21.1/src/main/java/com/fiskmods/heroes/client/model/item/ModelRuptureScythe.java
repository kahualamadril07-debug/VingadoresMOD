package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelRuptureScythe (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (64x32 fiel). */
public class ModelRuptureScythe {
   public final ModelPart handle1;

   public ModelRuptureScythe(ModelPart root) {
      this.handle1 = root.getChild("handle1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var handle1 = meshRoot.addOrReplaceChild("handle1", CubeListBuilder.create().texOffs(28, 13).addBox(0.0F, 4.0F, 0.0F, 1, 7, 1), PartPose.offsetAndRotation(-0.5F, -19.0F, -1.5F, 0.0F, 0.0F, 0.0F));
         var handle3 = handle1.addOrReplaceChild("handle3", CubeListBuilder.create().texOffs(8, 23).addBox(0.0F, 0.0F, 0.0F, 1, 3, 3), PartPose.offsetAndRotation(-0.02F, 1.0F, -0.5F, 0.0F, 0.0F, 0.0F));
         var handle4 = handle1.addOrReplaceChild("handle4", CubeListBuilder.create().texOffs(25, 0).addBox(0.0F, 0.0F, 0.0F, 3, 3, 3), PartPose.offsetAndRotation(-1.0F, -2.8F, 1.0F, 0.0F, 0.0F, 0.0F));
            var handle5 = handle4.addOrReplaceChild("handle5", CubeListBuilder.create().texOffs(18, 13).addBox(0.0F, 0.0F, 0.0F, 2, 2, 2), PartPose.offsetAndRotation(0.5F, 0.8F, -1.9F, 0.0F, 0.0F, 0.0F));
         var handle13 = handle1.addOrReplaceChild("handle13", CubeListBuilder.create().texOffs(8, 12).addBox(0.0F, 0.0F, 0.0F, 1, 10, 1), PartPose.offsetAndRotation(0.2F, 41.0F, 0.7F, 0.0F, 0.0F, 0.0F));
            var handle14 = handle13.addOrReplaceChild("handle14", CubeListBuilder.create().texOffs(8, 12).addBox(0.0F, 0.0F, 0.0F, 1, 10, 1), PartPose.offsetAndRotation(-0.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
               var handle15 = handle14.addOrReplaceChild("handle15", CubeListBuilder.create().texOffs(8, 12).addBox(0.0F, 0.0F, 0.0F, 1, 10, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.5F, 0.0F, 0.0F, 0.0F));
            var handle16 = handle13.addOrReplaceChild("handle16", CubeListBuilder.create().texOffs(8, 12).addBox(0.0F, 0.0F, 0.0F, 1, 10, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.5F, 0.0F, 0.0F, 0.0F));
         var blade1 = handle1.addOrReplaceChild("blade1", CubeListBuilder.create().texOffs(14, 0).addBox(0.0F, 0.0F, -3.0F, 1, 4, 9), PartPose.offsetAndRotation(0.0F, -4.0F, -3.0F, 0.0F, 0.0F, 0.0F));
            var blade2 = blade1.addOrReplaceChild("blade2", CubeListBuilder.create().texOffs(12, 13).addBox(0.0F, 0.0F, 0.0F, 1, 4, 4), PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, -0.08726646F, 0.0F, 0.0F));
            var blade3 = blade1.addOrReplaceChild("blade3", CubeListBuilder.create().texOffs(14, 0).addBox(0.0F, 0.0F, 0.0F, 1, 4, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, 0.0F, 0.0F));
               var blade4 = blade3.addOrReplaceChild("blade4", CubeListBuilder.create().texOffs(14, 0).addBox(0.0F, 0.0F, -1.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.06981317F, 0.0F, 0.0F));
                  var blade5 = blade4.addOrReplaceChild("blade5", CubeListBuilder.create().texOffs(14, 0).addBox(0.0F, 0.0F, -1.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.08726646F, 0.0F, 0.0F));
                     var blade6 = blade5.addOrReplaceChild("blade6", CubeListBuilder.create().texOffs(14, 0).addBox(0.0F, 0.0F, -1.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.08726646F, 0.0F, 0.0F));
                        var blade7 = blade6.addOrReplaceChild("blade7", CubeListBuilder.create().texOffs(14, 0).addBox(0.0F, 0.0F, -1.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.08726646F, 0.0F, 0.0F));
                           var blade8 = blade7.addOrReplaceChild("blade8", CubeListBuilder.create().texOffs(14, 0).addBox(0.0F, 0.0F, -1.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.08726646F, 0.0F, 0.0F));
                              var blade9 = blade8.addOrReplaceChild("blade9", CubeListBuilder.create().texOffs(14, 0).addBox(0.0F, 0.0F, -1.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.08726646F, 0.0F, 0.0F));
                                 var blade10 = blade9.addOrReplaceChild("blade10", CubeListBuilder.create().texOffs(14, 0).addBox(0.0F, 0.0F, -1.0F, 1, 2, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.08726646F, 0.0F, 0.0F));
                                    var blade11 = blade10.addOrReplaceChild("blade11", CubeListBuilder.create().texOffs(14, 0).addBox(0.0F, 0.0F, -1.0F, 1, 2, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.08726646F, 0.0F, 0.0F));
                                       var blade12 = blade11.addOrReplaceChild("blade12", CubeListBuilder.create().texOffs(14, 6).addBox(0.0F, 0.0F, -2.0F, 1, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.08726646F, 0.0F, 0.0F));
                                          var blade13 = blade12.addOrReplaceChild("blade13", CubeListBuilder.create().texOffs(8, 21).addBox(0.0F, -1.0F, 0.0F, 1, 1, 8), PartPose.offsetAndRotation(-0.03F, 1.0F, -2.0F, -0.6457718F, 0.0F, 0.0F));
                                             var blade14 = blade13.addOrReplaceChild("blade14", CubeListBuilder.create().texOffs(18, 13).addBox(0.0F, 0.0F, 0.0F, 1, 1, 8), PartPose.offsetAndRotation(0.0F, -1.0F, 8.0F, -0.12217305F, 0.0F, 0.0F));
                                          var blade18 = blade12.addOrReplaceChild("blade18", CubeListBuilder.create().mirror().texOffs(18, 22).addBox(-0.99F, 0.0F, 0.0F, 1, 1, 4), PartPose.offsetAndRotation(1.0F, 0.3F, -1.0F, -0.4712389F, 0.0F, 0.0F));
                                          var blade15 = blade12.addOrReplaceChild("blade15", CubeListBuilder.create().mirror().texOffs(8, 21).addBox(-1.0F, -1.0F, 0.0F, 1, 1, 8), PartPose.offsetAndRotation(1.03F, 1.0F, -2.0F, -0.6457718F, 0.0F, 0.0F));
                                             var blade16 = blade15.addOrReplaceChild("blade16", CubeListBuilder.create().mirror().texOffs(18, 13).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 8), PartPose.offsetAndRotation(0.0F, -1.0F, 8.0F, -0.12217305F, 0.0F, 0.0F));
                                          var blade17 = blade12.addOrReplaceChild("blade17", CubeListBuilder.create().texOffs(18, 22).addBox(-0.01F, 0.0F, 0.0F, 1, 1, 4), PartPose.offsetAndRotation(0.0F, 0.3F, -1.0F, -0.4712389F, 0.0F, 0.0F));
               var blade19 = blade3.addOrReplaceChild("blade19", CubeListBuilder.create().texOffs(25, 6).addBox(0.0F, 0.0F, 0.0F, 1, 1, 2), PartPose.offsetAndRotation(0.0F, 3.0F, -2.0F, 0.0F, 0.0F, 0.0F));
         var handle6 = handle1.addOrReplaceChild("handle6", CubeListBuilder.create().texOffs(4, 0).addBox(0.0F, 0.0F, 0.0F, 1, 24, 1), PartPose.offsetAndRotation(0.2F, 11.0F, 0.7F, 0.0F, 0.0F, 0.0F));
            var handle9 = handle6.addOrReplaceChild("handle9", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 1, 31, 1), PartPose.offsetAndRotation(-0.02F, -7.0F, 0.5F, 0.0F, 0.0F, 0.0F));
            var handle7 = handle6.addOrReplaceChild("handle7", CubeListBuilder.create().texOffs(4, 0).addBox(0.0F, 0.0F, 0.0F, 1, 24, 1), PartPose.offsetAndRotation(-0.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
               var handle8 = handle7.addOrReplaceChild("handle8", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 1, 31, 1), PartPose.offsetAndRotation(0.02F, -7.0F, 0.5F, 0.0F, 0.0F, 0.0F));
         var handle18 = handle1.addOrReplaceChild("handle18", CubeListBuilder.create().texOffs(8, 23).addBox(0.0F, 0.0F, 0.0F, 1, 3, 3), PartPose.offsetAndRotation(0.03F, -1.0F, 1.0F, 0.0F, 0.0F, 0.0F));
         var handle10 = handle1.addOrReplaceChild("handle10", CubeListBuilder.create().texOffs(18, 0).addBox(0.0F, 0.0F, 0.0F, 1, 7, 1), PartPose.offsetAndRotation(0.0F, 5.0F, 3.0F, 0.0F, 0.0F, 0.0F));
            var handle12 = handle10.addOrReplaceChild("handle12", CubeListBuilder.create().texOffs(24, 22).addBox(0.0F, -1.0F, -3.0F, 1, 1, 3), PartPose.offsetAndRotation(0.0F, 7.0F, 1.0F, (float) (Math.PI / 6), 0.0F, 0.0F));
            var handle11 = handle10.addOrReplaceChild("handle11", CubeListBuilder.create().texOffs(24, 22).addBox(0.0F, 0.0F, -3.0F, 1, 1, 3), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, (float) (-Math.PI / 6), 0.0F, 0.0F));
         var handle17 = handle1.addOrReplaceChild("handle17", CubeListBuilder.create().texOffs(4, 25).addBox(0.0F, 0.0F, 0.0F, 1, 6, 1), PartPose.offsetAndRotation(0.0F, 35.0F, 0.95F, 0.0F, 0.0F, 0.0F));
         var handle2 = handle1.addOrReplaceChild("handle2", CubeListBuilder.create().texOffs(8, 0).addBox(0.0F, 0.0F, 0.0F, 2, 11, 1), PartPose.offsetAndRotation(-0.5F, 0.0F, 0.5F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 64, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.handle1.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
