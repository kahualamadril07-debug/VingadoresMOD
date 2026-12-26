package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelDesertEagle (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (32x32 fiel). */
public class ModelDesertEagle {
   public final ModelPart root;
   public final ModelPart chamber;
   public final ModelPart hammer;

   public ModelDesertEagle(ModelPart root) {
      this.root = root.getChild("root");
      this.chamber = root.getChild("root").getChild("shape12").getChild("shape12_7").getChild("chamber");
      this.hammer = root.getChild("root").getChild("shape12").getChild("shape12_5").getChild("hammer");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var root = meshRoot.addOrReplaceChild("root", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -0.7F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape27 = root.addOrReplaceChild("shape27", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -0.25F, 2.0F, -0.7854F, 0.0F, 0.0F));
            var shape27_1 = shape27.addOrReplaceChild("shape27_1", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape12 = root.addOrReplaceChild("shape12", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(1.0F, -2.05F, -2.3F, 0.0F, 0.0F, 0.0F));
            var shape12_1 = shape12.addOrReplaceChild("shape12_1", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.5F, -0.1F, -5.5F, 0.0F, 0.0F, 0.0F));
               var shape14 = shape12_1.addOrReplaceChild("shape14", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.5236F, 0.0F, 0.0F));
               var shape12_2 = shape12_1.addOrReplaceChild("shape12_2", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.4F, 0.2F, 1.5F, 0.0F, 0.0F, 0.0F));
               var shape12_3 = shape12_1.addOrReplaceChild("shape12_3", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.6F, 0.2F, 1.5F, 0.0F, 0.0F, 0.0F));
               var shape12_4 = shape12_1.addOrReplaceChild("shape12_4", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 1.4F, 1.0F, 0.0F, 0.0F, 0.0F));
            var shape12_5 = shape12.addOrReplaceChild("shape12_5", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F));
               var hammer = shape12_5.addOrReplaceChild("hammer", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-1.0F, 1.45F, 3.0F, -0.5236F, 0.0F, 0.0F));
               var shape29_1 = shape12_5.addOrReplaceChild("shape29_1", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-1.0F, -0.4F, -4.97F, 0.0F, 0.0F, -0.7854F));
               var shape12_6 = shape12_5.addOrReplaceChild("shape12_6", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-2.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var shape12_7 = shape12.addOrReplaceChild("shape12_7", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 1.0F, -4.0F, 0.0F, 0.0F, 0.0F));
               var chamber = shape12_7.addOrReplaceChild("chamber", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-1.0F, 24.8F, -0.7F, 0.0F, 0.0F, 0.0F));
                  var shape29 = chamber.addOrReplaceChild("shape29", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.5F, -26.1F, 7.2F, 0.1745F, 0.0F, 0.0F));
         var shape18 = root.addOrReplaceChild("shape18", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(1.0F, -2.05F, -0.8F, -0.4363F, 0.0F, 0.0F));
            var shape9 = shape18.addOrReplaceChild("shape9", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.5F, 1.0F, 0.5F, 0.4189F, 0.0F, 0.0F));
            var shape9_1 = shape18.addOrReplaceChild("shape9_1", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.5F, 2.0F, 0.0F, 0.1745F, 0.0F, 0.0F));
            var shape19 = shape18.addOrReplaceChild("shape19", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-2.02F, 1.7F, 0.3F, 0.6109F, 0.0F, 0.0F));
               var shape19_1 = shape19.addOrReplaceChild("shape19_1", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.02F, 1.5F, 2.0F, 0.1745F, 0.0F, 0.0F));
                  var shape19_2 = shape19_1.addOrReplaceChild("shape19_2", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.03F, 2.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
                     var shape19_3 = shape19_2.addOrReplaceChild("shape19_3", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.01F, 0.0F, -2.4F, 0.0F, 0.0F, 0.0F));
            var shape19_4 = shape18.addOrReplaceChild("shape19_4", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.02F, 1.7F, 0.3F, 0.6109F, 0.0F, 0.0F));
               var shape19_5 = shape19_4.addOrReplaceChild("shape19_5", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.02F, 1.5F, 2.0F, 0.1745F, 0.0F, 0.0F));
                  var shape19_6 = shape19_5.addOrReplaceChild("shape19_6", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.03F, 2.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
                     var shape19_7 = shape19_6.addOrReplaceChild("shape19_7", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.01F, 0.0F, -2.4F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 32, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color, float flash) {
      float x = (float) Math.sin(Math.PI * flash * flash);
      this.chamber.z = -0.7F + x * 2.0F;
      this.hammer.xRot = -0.5236F - x * 2.0F;
      this.root.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
